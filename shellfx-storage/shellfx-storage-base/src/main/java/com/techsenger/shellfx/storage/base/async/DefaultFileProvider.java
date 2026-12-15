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
import com.techsenger.shellfx.storage.base.FileState;
import com.techsenger.shellfx.storage.base.FileStorage;
import com.techsenger.shellfx.storage.base.FileStorageType;
import com.techsenger.shellfx.storage.base.FileTypeResolver;
import com.techsenger.shellfx.storage.base.OperationType;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.base.registries.FileStorageRegistry;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The default provider: lists the files and completes what is quick to find out. A regular file gets its type by
 * the name, and a file whose name is not enough is made pending, for the refiner. The links of a storage that is not
 * a network one are resolved here, which may lead to another storage, and a link whose target can't be got is made
 * failed; the links of a network storage are made pending. A file the storage itself made pending or failed is left as
 * it is. A subclass completes more by overriding {@link #prepare}, and loads in its own way with
 * {@link #provideAsync}. A file that can't be completed is logged and given as it is.
 *
 * @author Pavel Castornii
 */
public class DefaultFileProvider implements FileProvider {

    /**
     * Loads the data of an operation, on a background thread.
     *
     * @param <R> the type of the data
     */
    @FunctionalInterface
    protected interface Loader<R> {

        /**
         * Loads the data.
         *
         * @return the data to give to the client
         * @throws IOException if the data can't be loaded, which makes the whole operation failed
         */
        R load() throws IOException;
    }

    private static final Logger logger = LoggerFactory.getLogger(DefaultFileProvider.class);

    private final FileStorageRegistry storageRegistry;

    /**
     * Creates a provider that finds the targets of the links that end in another storage.
     *
     * @param storageRegistry tells the storages a link may end in; it is asked each time they are needed
     */
    public DefaultFileProvider(FileStorageRegistry storageRegistry) {
        this.storageRegistry = storageRegistry;
    }

    @Override
    public FileStorageRegistry getStorageRegistry() {
        return storageRegistry;
    }

    @Override
    public AsyncTask provideFilesAsync(FileStorage storage, URI uri, OperationType operationType,
            Consumer<List<StorageFile>> onProvided, Consumer<AsyncResult> onFinished) {
        return provideAsync("files at " + uri, () -> {
            var files = storage.getFiles(uri, operationType);
            files.forEach(file -> assemble(storage, file));
            return files;
        }, onProvided, onFinished);
    }

    @Override
    public AsyncTask provideFileAsync(FileStorage storage, URI uri, OperationType operationType,
            Consumer<StorageFile> onProvided, Consumer<AsyncResult> onFinished) {
        return provideAsync("file at " + uri, () -> {
            var file = storage.getFile(uri, operationType);
            assemble(storage, file);
            return file;
        }, onProvided, onFinished);
    }

    @Override
    public AsyncTask provideHierarchyAsync(FileStorage storage, URI uri, OperationType operationType,
            Consumer<List<StorageFile>> onProvided, Consumer<AsyncResult> onFinished) {
        return provideAsync("hierarchy at " + uri, () -> {
            var files = storage.getHierarchy(uri, operationType);
            files.forEach(file -> assemble(storage, file));
            return files;
        }, onProvided, onFinished);
    }

    @Override
    public AsyncTask provideRootAsync(FileStorage storage, Consumer<StorageFile> onProvided,
            Consumer<AsyncResult> onFinished) {
        return provideAsync("root of " + storage.getUri(), () -> {
            var root = storage.getRoot();
            assemble(storage, root);
            return root;
        }, onProvided, onFinished);
    }

    @Override
    public AsyncTask provideRootsAsync(Consumer<List<StorageFile>> onProvided, Consumer<AsyncResult> onFinished) {
        return provideAsync("roots", () -> {
            List<StorageFile> roots = new ArrayList<>();
            for (FileStorage storage : storageRegistry.getAllStorages()) {
                var root = storage.getRoot();
                assemble(storage, root);
                roots.add(root);
            }
            return roots;
        }, onProvided, onFinished);
    }

    /**
     * Completes a file listed by a storage, on the calling thread, before it is given to the client, and makes pending
     * what is left to the second phase. The default gives a regular file its type by the name and finds the target of
     * a link of a storage that is not a network one. A subclass completes whatever else it can tell at once in the
     * same way, and keeps what the superclass does.
     *
     * @param storage the storage that holds the file
     * @param file the file listed by the storage
     * @throws IOException if the file can't be completed, which is logged
     */
    protected void prepare(FileStorage storage, StorageFile file) throws IOException {
        if (file.getState() != FileState.READY) {
            // the storage has already told that the file is to be completed later, or that it can't be
            return;
        }
        var defaultFile = DefaultStorageFile.cast(file);
        if (file.isFile()) {
            var resolution = FileTypeResolver.resolveByName(file.getName());
            FileTypeResolver.apply(file, resolution);
            if (resolution == null && !file.isVirtual()) {
                // the name is not enough, so the type is read from the start of the content in the second phase
                defaultFile.setState(FileState.PENDING);
            }
        }
        if (LinkUtils.isUnresolved(file)) {
            if (storage.getType() == FileStorageType.NETWORK) {
                // finding the target may be slow, so it is left to the second phase
                defaultFile.setState(FileState.PENDING);
            } else {
                try {
                    LinkUtils.setTarget(file, LinkUtils.getTarget(storageRegistry.getAllStorages(), file));
                } catch (IOException ex) {
                    defaultFile.setFailed(ex.getClass());
                }
            }
        }
    }

    /**
     * Completes a file with {@link #prepare}, on the calling thread. A file that can't be completed is logged and left
     * as it is.
     *
     * @param storage the storage that holds the file
     * @param file the file to complete
     */
    protected void assemble(FileStorage storage, StorageFile file) {
        try {
            prepare(storage, file);
        } catch (IOException | RuntimeException ex) {
            logger.error("Couldn't prepare the file {}", file.getUri(), ex);
        }
    }

    /**
     * Loads on a background thread and gives the result, unless the task has been cancelled by then. It is what every
     * method of this provider is made of, and a subclass that loads in its own way uses it to get the same
     * cancellation and the same end.
     *
     * @param what describes the operation in the log
     * @param loader loads the data
     * @param onProvided called with the data
     * @param onFinished called once with the result of the operation
     * @param <R> the type of the data
     * @return the task of the operation
     */
    protected <R> AsyncTask provideAsync(String what, Loader<R> loader, Consumer<R> onProvided,
            Consumer<AsyncResult> onFinished) {
        var task = new DefaultAsyncTask();
        Thread.startVirtualThread(() -> {
            if (task.isCancelled()) {
                task.finish(onFinished, AsyncResult.CANCELLED);
                return;
            }
            R result;
            try {
                result = loader.load();
            } catch (IOException | RuntimeException ex) {
                logger.error("Error getting {}", what, ex);
                task.finish(onFinished, AsyncResult.failed(ex));
                return;
            }
            if (task.isCancelled()) {
                task.finish(onFinished, AsyncResult.CANCELLED);
                return;
            }
            onProvided.accept(result);
            task.finish(onFinished, AsyncResult.SUCCESS);
        });
        return task;
    }
}
