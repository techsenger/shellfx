/*
 * Copyright 2024-2026 Pavel Castornii.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.techsenger.shellfx.storage.base.async;

import com.techsenger.shellfx.storage.base.DefaultStorageFile;
import com.techsenger.shellfx.storage.base.FileStorage;
import com.techsenger.shellfx.storage.base.FileStorageType;
import com.techsenger.shellfx.storage.base.FileStorageUtils;
import com.techsenger.shellfx.storage.base.FileType;
import com.techsenger.shellfx.storage.base.FileTypeResolver;
import com.techsenger.shellfx.storage.base.OperationType;
import com.techsenger.shellfx.storage.base.RecentStorage;
import com.techsenger.shellfx.storage.base.StorageCategory;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.base.StorageProvider;
import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The default refiner: gives the regular files whose name is not enough their type by the start of the content, and
 * finds the targets of the links of a network storage, which are not resolved in the first phase. It also checks the
 * entries of the recent storage against the storages that hold their files: an entry whose file exists is replaced
 * with the real file, one whose file is gone is removed from the recent storage and from the list, and one whose
 * storage can't be reached is left as it is, which is shown as unavailable. A subclass refines
 * more by overriding {@link #isRefinable} and {@link #refine}. It does not change a file in the background: what it
 * finds out is written by the refinement, on the UI thread.
 *
 * @author Pavel Castornii
 */
public class DefaultFileRefiner implements FileRefiner {

    private static final Logger logger = LoggerFactory.getLogger(DefaultFileRefiner.class);

    private static final int WORKERS_PER_STORAGE = 4;

    private static final int HEADER_SIZE = 2048;

    private final StorageProvider storageProvider;

    /**
     * Creates a refiner.
     *
     * @param storageProvider tells the storages the targets of the links may lie in; it is asked each time they are
     *     needed
     */
    public DefaultFileRefiner(StorageProvider storageProvider) {
        this.storageProvider = storageProvider;
    }

    /**
     * {@inheritDoc}
     *
     * <p>The default accepts a regular file whose type is not known yet, a link of a network storage whose target
     * is not known yet and an entry of the recent storage. A subclass that refines more overrides this together with
     * {@link #refine} and keeps the answer of the superclass.
     */
    @Override
    public boolean isRefinable(StorageFile file) {
        return needsHeader(file) || LinkUtils.isDeferred(file) || isRecentEntry(file);
    }

    @Override
    public AsyncTask refineFilesAsync(List<StorageFile> files, Consumer<FileRefinement> onRefined,
            Consumer<AsyncResult> onFinished) {
        var task = new DefaultAsyncTask();
        Thread.startVirtualThread(() -> {
            if (task.isCancelled()) {
                task.finish(onFinished, AsyncResult.CANCELLED);
                return;
            }
            if (files.isEmpty()) {
                task.finish(onFinished, AsyncResult.SUCCESS);
                return;
            }
            Map<FileStorage, Queue<StorageFile>> queuesByStorage = new HashMap<>();
            for (var file : files) {
                queuesByStorage.computeIfAbsent(file.getStorage(), s -> new ConcurrentLinkedQueue<>()).add(file);
            }
            var remaining = new AtomicInteger(files.size());
            for (var queue : queuesByStorage.values()) {
                var workers = Math.min(WORKERS_PER_STORAGE, queue.size());
                for (var i = 0; i < workers; i++) {
                    Thread.startVirtualThread(() -> refineQueue(queue, task, remaining, onRefined, onFinished));
                }
            }
        });
        return task;
    }

    /**
     * Refines the file that {@link #isRefinable} accepted, on a background thread; it may be slow. It must not change
     * the file, which is already shown: what it finds out is written by the action it returns, which is called on the
     * UI thread. The default reads the type of a regular file from the start of its content and gets the target of a
     * link.
     *
     * @param file the file to refine
     * @return the action that writes the found values to the file
     * @throws IOException if the file can't be refined, which makes the file failed
     */
    protected Runnable refine(StorageFile file) throws IOException {
        var actions = new ArrayList<Runnable>();
        if (isRecentEntry(file)) {
            actions.add(refineRecentEntry(file));
        }
        if (needsHeader(file)) {
            var resolution = readType(file);
            actions.add(() -> FileTypeResolver.apply(file, resolution));
        }
        if (LinkUtils.isUnresolved(file)) {
            var target = LinkUtils.findTarget(storageProvider.getStorages(), file);
            actions.add(() -> LinkUtils.setTarget(file, target));
        }
        return () -> actions.forEach(Runnable::run);
    }

    /**
     * Returns the provider of the storages the refiner works with.
     *
     * @return the storage provider, never {@code null}
     */
    protected StorageProvider getStorageProvider() {
        return storageProvider;
    }

    /**
     * Tells whether the type of the file is still unknown, as its name is not enough and the start of its content
     * must be read. A virtual file has no content to read.
     */
    private boolean needsHeader(StorageFile file) {
        return file.isFile() && !file.isVirtual() && file.getType() == null;
    }

    private FileTypeResolver.Resolution readType(StorageFile file) {
        try {
            var header = file.getStorage().readFileHeader(file.getUri(), HEADER_SIZE, OperationType.SECONDARY);
            return FileTypeResolver.resolveByHeader(file.getName(), header);
        } catch (IOException ex) {
            // the content can't be read, so the file is an ordinary one, not a failed one
            logger.error("Error reading the header of {}", file.getUri(), ex);
            return new FileTypeResolver.Resolution(FileType.APPLICATION, FileTypeResolver.OCTET_STREAM);
        }
    }

    private boolean isRecentEntry(StorageFile file) {
        return file.getStorage().getCategory() == StorageCategory.RECENT && !file.isRoot();
    }

    private FileRefinement refineFile(StorageFile file) {
        try {
            return new FileRefinement(file, refine(file));
        } catch (IOException | RuntimeException ex) {
            logger.error("Couldn't refine the file {}", file.getUri(), ex);
            return new FileRefinement(file, () -> { });
        }
    }

    /**
     * Checks an entry of the recent storage against the storage that holds its file, and returns the action that
     * makes the entry that file. The action changes nothing for an entry whose storage is not found or can't be read,
     * as the storage may be back, and for one whose file no longer exists, which is also forgotten by the recent
     * storage; such an entry stays a file of the recent storage, which is shown as unavailable.
     */
    private Runnable refineRecentEntry(StorageFile entry) throws IOException {
        if (!(entry.getStorage() instanceof RecentStorage recent)) {
            throw new IllegalStateException("The storage of the recent entry is not a recent storage: " + entry);
        }
        var uri = entry.getUri();
        var storage = FileStorageUtils.findByUri(storageProvider.getStorages(), uri);
        if (storage.isEmpty() || storage.get() == recent) {
            return () -> { };
        }
        try {
            var real = storage.get().getFile(uri, OperationType.SECONDARY);
            if (storage.get().getType() != FileStorageType.NETWORK && LinkUtils.isUnresolved(real)) {
                LinkUtils.resolve(storageProvider.getStorages(), real);
            }
            return () -> copyValues(real, DefaultStorageFile.cast(entry));
        } catch (NoSuchFileException ex) {
            recent.remove(uri, OperationType.SECONDARY);
            return () -> { };
        }
    }

    private void copyValues(StorageFile source, DefaultStorageFile target) {
        target.setStorage(source.getStorage());
        target.setEntryType(source.getEntryType());
        target.setSize(source.getSize());
        target.setModifiedTime(source.getModifiedTime());
        target.setCreatedTime(source.getCreatedTime());
        target.setHidden(source.isHidden());
        target.setVirtual(source.isVirtual());
        target.setLink(source.getLink());
        target.setExecutable(source.isExecutable());
    }

    private void refineQueue(Queue<StorageFile> queue, DefaultAsyncTask task, AtomicInteger remaining,
            Consumer<FileRefinement> onRefined, Consumer<AsyncResult> onFinished) {
        while (true) {
            if (task.isCancelled()) {
                task.finish(onFinished, AsyncResult.CANCELLED);
                return;
            }
            var file = queue.poll();
            if (file == null) {
                return;
            }
            var refinement = refineFile(file);
            if (task.isCancelled()) {
                task.finish(onFinished, AsyncResult.CANCELLED);
                return;
            }
            onRefined.accept(refinement);
            if (remaining.decrementAndGet() == 0) {
                task.finish(onFinished, AsyncResult.SUCCESS);
            }
        }
    }
}
