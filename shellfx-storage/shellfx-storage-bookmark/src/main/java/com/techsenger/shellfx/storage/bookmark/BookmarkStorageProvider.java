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

package com.techsenger.shellfx.storage.bookmark;

import com.techsenger.annotations.Unmodifiable;
import com.techsenger.shellfx.storage.base.FileStorage;
import com.techsenger.shellfx.storage.base.spi.StorageService;
import java.util.List;

/**
 * Contributes the single {@link DefaultBookmarkStorage} instance to the file storage registry. The instance is static,
 * not per provider instance (the service loader creates a new one at every load), so every load gives the same
 * storage. The static state is per class loader, which is what a module layer is.
 *
 * @author Pavel Castornii
 */
public final class BookmarkStorageProvider implements StorageService {

    private static final DefaultBookmarkStorage INSTANCE = new DefaultBookmarkStorage();

    @Override
    public @Unmodifiable List<FileStorage> getStorages() {
        return List.of(INSTANCE);
    }
}
