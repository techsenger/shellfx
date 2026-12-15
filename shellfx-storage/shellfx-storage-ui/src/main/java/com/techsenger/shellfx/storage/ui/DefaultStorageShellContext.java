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

import com.techsenger.shellfx.core.DefaultShellContext;
import com.techsenger.shellfx.core.config.ConfigManager;
import com.techsenger.shellfx.core.settings.ShellSettings;
import com.techsenger.shellfx.storage.base.registries.FileStorageRegistry;
import javafx.application.HostServices;

/**
 * The context of a shell that creates the registries of the shell itself and keeps the registry of the storages it was
 * given.
 *
 * @author Pavel Castornii
 */
public class DefaultStorageShellContext extends DefaultShellContext implements StorageShellContext {

    private final FileStorageRegistry fileStorageRegistry;

    /**
     * Creates the context.
     *
     * @param settings the settings of the shell
     * @param configManager the config manager
     * @param hostServices the host services of the application
     * @param fileStorageRegistry the registry of the storages
     */
    public DefaultStorageShellContext(ShellSettings settings, ConfigManager configManager,
            HostServices hostServices, FileStorageRegistry fileStorageRegistry) {
        super(settings, configManager, hostServices);
        this.fileStorageRegistry = fileStorageRegistry;
    }

    @Override
    public FileStorageRegistry getFileStorageRegistry() {
        return fileStorageRegistry;
    }
}
