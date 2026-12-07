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

package com.techsenger.shellfx.storage.base.spi;

import com.techsenger.annotations.Unmodifiable;
import com.techsenger.shellfx.storage.base.FileStorage;
import java.util.List;

/**
 * SPI for contributing storages to the file storage registry, which tells the role of a storage by its category. The
 * storages of the system category are asked for again whenever the drives change, the others are taken once.
 *
 * @author Pavel Castornii
 */
public interface StorageService {

    /**
     * Returns the latest storages of this provider.
     *
     * <p>A storage that is equal to one given before must be that very instance, as the registry follows storages
     * by their listeners; a new instance is given only if something of the storage has changed. The identifiers
     * of the storages given together must differ.
     *
     * @return the storages, never {@code null}, may be empty
     */
    @Unmodifiable List<FileStorage> getStorages();
}
