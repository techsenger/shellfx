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

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.storage.ui.StorageShellContextAccess;
import java.util.Objects;

/**
 * The parameters of the file chooser dialog.
 *
 * @author Pavel Castornii
 */
public class FileChooserDialogParams extends ChooserDialogParams {

    private final FileChooserType chooserType;

    private @Nullable String fileName;

    /**
     * Creates the parameters.
     *
     * @param config the config of the dialog
     * @param contextAccess the access to the context of the shell, whose registry holds the storages the user can
     *     choose files from and that the places list
     * @param windowType the type of the window
     * @param chooserType the type of the chooser
     */
    public FileChooserDialogParams(ChooserDialogConfig config, StorageShellContextAccess contextAccess,
            WindowType windowType, FileChooserType chooserType) {
        super(config, contextAccess, windowType);
        this.chooserType = chooserType;
    }

    public FileChooserType getChooserType() {
        return chooserType;
    }

    public @Nullable String getFileName() {
        return fileName;
    }

    public void setFileName(@Nullable String fileName) {
        checkNotValidated();
        this.fileName = fileName;
    }

    @Override
    public void validate() {
        super.validate();
        Objects.requireNonNull(chooserType);
    }
}
