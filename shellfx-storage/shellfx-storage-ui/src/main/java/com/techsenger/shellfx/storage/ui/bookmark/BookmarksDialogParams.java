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

package com.techsenger.shellfx.storage.ui.bookmark;

import com.techsenger.shellfx.core.dialog.DialogParams;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.storage.ui.StorageShellContextAccess;
import java.util.Objects;

/**
 * The params of the dialog that manages the order of the bookmarks and their groups and removes them.
 *
 * @author Pavel Castornii
 */
public class BookmarksDialogParams extends DialogParams {

    /**
     * Creates params.
     *
     * @param config the config of the dialog
     * @param contextAccess the access to the context of the shell, whose registry has the bookmark storage the dialog
     *     manages, changing it right away, and the storages in which the files to import from and export to are
     *     chosen; the registry must have a bookmark storage
     * @param type the type of the window of the dialog
     */
    public BookmarksDialogParams(BookmarksDialogConfig config, StorageShellContextAccess contextAccess,
            WindowType type) {
        super(config, contextAccess, type);
    }

    @Override
    public StorageShellContextAccess getContextAccess() {
        return (StorageShellContextAccess) super.getContextAccess();
    }

    @Override
    public BookmarksDialogConfig getConfig() {
        return (BookmarksDialogConfig) super.getConfig();
    }

    @Override
    public void validate() {
        super.validate();
        Objects.requireNonNull(getConfig());
        if (getContextAccess().getFileStorageRegistry().getBookmarkStorage().isEmpty()) {
            throw new IllegalArgumentException("The registry has no bookmark storage");
        }
    }
}
