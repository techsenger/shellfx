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

package com.techsenger.shellfx.storage.ui.location;

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.core.ShellContextAccess;
import com.techsenger.shellfx.core.popup.PopupParams;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.storage.base.StorageFile;
import java.util.List;

/**
 * The parameters of the popup that lists folders.
 *
 * @author Pavel Castornii
 */
public class FolderPopupParams extends PopupParams {

    private final List<StorageFile> files;

    private final @Nullable StorageFile file;

    private final boolean showStorageIcon;

    /**
     * Creates the parameters.
     *
     * @param contextAccess the access to the context of the shell
     * @param files the files to list
     * @param file the file selected when the popup opens, or {@code null} for none
     * @param showStorageIcon whether a storage root is listed with its icon
     */
    public FolderPopupParams(ShellContextAccess contextAccess, List<StorageFile> files, @Nullable StorageFile file,
            boolean showStorageIcon) {
        super(null, contextAccess, WindowType.TOP_LEVEL);
        this.files = List.copyOf(files);
        this.file = file;
        this.showStorageIcon = showStorageIcon;
    }

    public List<StorageFile> getFiles() {
        return files;
    }

    public @Nullable StorageFile getFile() {
        return file;
    }

    public boolean isShowStorageIcon() {
        return showStorageIcon;
    }
}
