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

package com.techsenger.shellfx.storage.ui.chooser;

import com.techsenger.shellfx.core.config.ConfigManager;
import com.techsenger.shellfx.core.settings.ShellSettings;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.storage.base.registries.FileStorageRegistry;

/**
 * The parameters of the directory chooser dialog.
 *
 * @author Pavel Castornii
 */
public class DirectoryChooserDialogParams extends ChooserDialogParams {

    /**
     * Creates the parameters.
     *
     * @param config the config of the dialog
     * @param windowType the type of the window
     * @param settings the settings
     * @param storageRegistry the registry of the storages the user can choose directories from and that the places
     *     list
     * @param configManager the manager that gives the configs of the dialogs the dialog opens
     */
    public DirectoryChooserDialogParams(ChooserDialogConfig config, WindowType windowType,
            ShellSettings settings, FileStorageRegistry storageRegistry, ConfigManager configManager) {
        super(config, windowType, settings, storageRegistry, configManager);
    }
}
