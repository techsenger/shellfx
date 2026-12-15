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

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.storage.base.DefaultStorageFile;
import com.techsenger.shellfx.storage.base.FileState;
import com.techsenger.shellfx.storage.base.FileStorage;
import com.techsenger.shellfx.storage.base.FileStorageUtils;
import com.techsenger.shellfx.storage.base.FileType;
import com.techsenger.shellfx.storage.base.FileTypeResolver;
import com.techsenger.shellfx.storage.base.NoSuchStorageException;
import com.techsenger.shellfx.storage.base.OperationType;
import com.techsenger.shellfx.storage.base.RecentStorage;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.base.registries.FileStorageRegistry;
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
 * The default refiner: completes the pending files and makes each of them ready or failed. A regular file whose name
 * is not enough gets its type by the start of the content, and a link gets its target from the storage that holds it,
 * also when its storage could only give something that stands for the target. An entry of the recent storage is
 * checked against the storage that holds its file: an entry whose file exists becomes the real file, one whose file is
 * gone is removed from the recent storage and fails, as does one whose storage can't be found. A subclass refines more
 * by overriding {@link #refine}. It does not change a file in the background: what it finds out is written by the
 * refinement, on the UI thread.
 *
 * @author Pavel Castornii
 */
public class DefaultFileRefiner implements FileRefiner {

    private static final Logger logger = LoggerFactory.getLogger(DefaultFileRefiner.class);

    private static final int WORKERS_PER_STORAGE = 4;

    private static final int HEADER_SIZE = 2048;

    private final FileStorageRegistry storageRegistry;

    /**
     * Creates a refiner.
     *
     * @param storageRegistry tells the storages the targets of the links may lie in; it is asked each time they are
     *     needed
     */
    public DefaultFileRefiner(FileStorageRegistry storageRegistry) {
        this.storageRegistry = storageRegistry;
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
     * Completes a pending file, on a background thread; it may be slow. It must not change the file, which is already
     * shown: what it finds out is written by the action it returns, which is called on the UI thread. A file the
     * action leaves pending is made ready after it. The default reads the type of a regular file from the start of its
     * content, gets the target of a link and makes an entry of the recent storage the real file.
     *
     * @param file the pending file
     * @return the action that writes the found values to the file; it is called on the UI thread and must only write
     *     values, never read a storage
     * @throws IOException if the file can't be completed, which makes the file failed with the class of the exception
     */
    protected Runnable refine(StorageFile file) throws IOException {
        if (file.getStorage() instanceof RecentStorage recent && !file.isRoot()) {
            return refineRecentEntry(recent, file);
        }
        var actions = new ArrayList<Runnable>();
        if (file.isFile() && file.getType() == null) {
            var resolution = readType(file);
            actions.add(() -> FileTypeResolver.apply(file, resolution));
        }
        if (file.isLink()) {
            var target = LinkUtils.getTarget(storageRegistry.getAllStorages(), file);
            actions.add(() -> LinkUtils.setTarget(file, target));
        }
        return () -> actions.forEach(Runnable::run);
    }

    /**
     * Returns the registry of the storages the refiner works with.
     *
     * @return the storage registry, never {@code null}
     */
    protected FileStorageRegistry getStorageRegistry() {
        return storageRegistry;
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

    private FileRefinement refineFile(StorageFile file) {
        var defaultFile = DefaultStorageFile.cast(file);
        try {
            var action = refine(file);
            return new FileRefinement(file, () -> {
                action.run();
                if (file.getState() == FileState.PENDING) {
                    defaultFile.setState(FileState.READY);
                }
            });
        } catch (IOException ex) {
            if (!(ex instanceof NoSuchFileException) && !(ex instanceof NoSuchStorageException)) {
                logger.warn("Couldn't refine the file {}", file.getUri(), ex);
            }
            var failure = ex.getClass();
            return new FileRefinement(file, () -> defaultFile.setFailed(failure));
        } catch (RuntimeException ex) {
            logger.error("Couldn't refine the file {}", file.getUri(), ex);
            return new FileRefinement(file, () -> defaultFile.setFailed(IOException.class));
        }
    }

    /**
     * Gets the real file of an entry of the recent storage and returns the action that makes the entry that file. An
     * entry whose file no longer exists is also forgotten by the recent storage.
     *
     * @throws NoSuchStorageException if no storage holds the file of the entry, which may come back
     * @throws NoSuchFileException if the file of the entry no longer exists
     */
    private Runnable refineRecentEntry(RecentStorage recent, StorageFile entry) throws IOException {
        var uri = entry.getUri();
        var storage = FileStorageUtils.findByUri(storageRegistry.getAllStorages(), uri)
                .filter(found -> found != recent)
                .orElseThrow(() -> new NoSuchStorageException(uri.toString()));
        StorageFile real;
        try {
            real = storage.getFile(uri, OperationType.SECONDARY);
        } catch (NoSuchFileException ex) {
            recent.remove(uri, OperationType.SECONDARY);
            throw ex;
        }
        @Nullable StorageFile target = null;
        @Nullable Class<? extends IOException> linkFailure = null;
        if (LinkUtils.isUnresolved(real)) {
            try {
                target = LinkUtils.getTarget(storageRegistry.getAllStorages(), real);
            } catch (IOException ex) {
                linkFailure = ex.getClass();
            }
        }
        var found = target;
        var failure = linkFailure != null ? linkFailure : real.getFailure();
        return () -> {
            var defaultEntry = DefaultStorageFile.cast(entry);
            copyValues(real, defaultEntry);
            if (found != null) {
                LinkUtils.setTarget(defaultEntry, found);
            }
            if (failure != null) {
                defaultEntry.setFailed(failure);
            }
        };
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
