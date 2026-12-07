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
import com.techsenger.shellfx.storage.base.DefaultEntryLink;
import com.techsenger.shellfx.storage.base.FileStorage;
import com.techsenger.shellfx.storage.base.FileStorageUtils;
import com.techsenger.shellfx.storage.base.NoSuchStorageException;
import com.techsenger.shellfx.storage.base.OperationType;
import com.techsenger.shellfx.storage.base.StorageFile;
import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.util.List;

/**
 * Finds the targets of the links, which may lie in another storage than the link itself.
 *
 * @author Pavel Castornii
 */
public final class LinkUtils {

    /**
     * Tells whether the file is a link whose target is not known yet but whose resolved URI is.
     *
     * @param file the file
     * @return {@code true} if the target of the link is to be found
     */
    public static boolean isUnresolved(StorageFile file) {
        var link = file.getLink();
        return link != null && link.getTarget() == null && link.getResolvedUri() != null;
    }

    /**
     * Gets the target of a link from the storage that holds its resolved URI. If the target can't be got, the exception
     * tells why, which is what a failed link records.
     *
     * @param storages the storages the target may lie in
     * @param file the file that is a link
     * @return the target, never {@code null}
     * @throws NoSuchFileException if nothing exists at the end of the chain of links
     * @throws NoSuchStorageException if no storage holds the end of the chain
     * @throws IOException if the storage can't be read
     */
    public static StorageFile getTarget(List<? extends FileStorage> storages, StorageFile file) throws IOException {
        var link = file.getLink();
        var resolvedUri = link == null ? null : link.getResolvedUri();
        if (resolvedUri == null) {
            throw new NoSuchFileException(file.getUri().toString());
        }
        var storage = FileStorageUtils.findByUri(storages, resolvedUri)
                .orElseThrow(() -> new NoSuchStorageException(resolvedUri.toString()));
        var target = storage.getFile(resolvedUri, OperationType.SECONDARY);
        if (!target.isLink()) {
            return target;
        }
        // the target is never a link itself, so a link at the end is replaced with what it leads to
        var targetLink = target.getLink();
        var end = targetLink == null ? null : targetLink.getTarget();
        if (end == null) {
            throw new NoSuchFileException(resolvedUri.toString());
        }
        return end;
    }

    /**
     * Sets the target of a link, which must be done on a thread that owns the file, as it is not observable.
     *
     * @param file the file that is a link
     * @param target the target, or {@code null} to leave the link as it is
     */
    public static void setTarget(StorageFile file, @Nullable StorageFile target) {
        if (target != null && file.getLink() instanceof DefaultEntryLink defaultLink) {
            defaultLink.setTarget(target);
        }
    }

    private LinkUtils() {
        // empty
    }
}
