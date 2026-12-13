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

package com.techsenger.shellfx.storage.base;

import java.io.IOException;
import java.net.URI;
import java.nio.file.NoSuchFileException;

/**
 * A storage whose entries have an order of their own that the user can change, as the bookmarks have. Its listings
 * return the entries in this order.
 *
 * @author Pavel Castornii
 */
public interface ReorderableStorage {

    /**
     * Puts an entry at a new position among the entries of its directory; the other entries keep their relative
     * order. Reported as {@link FileOperations#UPDATE} for the entry.
     *
     * @param uri the URI of the entry
     * @param index the zero-based position the entry has after the change
     * @param operationType whether this call is a directly user-initiated action or a step of bulk/internal
     *     machinery.
     * @throws NoSuchFileException if no entry exists at {@code uri}
     * @throws IOException if an I/O error occurs
     * @throws IllegalArgumentException if the index is out of the range of the entries of the directory
     */
    void reorder(URI uri, int index, OperationType operationType) throws NoSuchFileException, IOException;
}
