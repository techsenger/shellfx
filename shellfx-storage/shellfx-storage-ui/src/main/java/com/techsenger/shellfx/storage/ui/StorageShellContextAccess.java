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

package com.techsenger.shellfx.storage.ui;

import com.techsenger.shellfx.core.ShellContextAccess;
import com.techsenger.shellfx.storage.base.registries.FileStorageRegistry;

/**
 * The part of the context of a shell with storages that is available to view models and ports: what the shell offers
 * plus the registry of the storages. The storages are optional for a shell, so only the components of this module,
 * which work with files, ask for it.
 *
 * @author Pavel Castornii
 */
public interface StorageShellContextAccess extends ShellContextAccess {

    /**
     * Returns the registry of the storages.
     *
     * @return the registry, never {@code null}
     */
    FileStorageRegistry getFileStorageRegistry();
}
