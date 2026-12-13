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

import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.dialog.DialogParams;
import com.techsenger.shellfx.core.settings.ShellSettings;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.storage.base.BookmarkStorage;
import com.techsenger.shellfx.storage.base.StorageFile;
import java.util.Objects;

/**
 * The params of the dialogs that add a bookmark of a directory and edit the bookmarks it has.
 *
 * @author Pavel Castornii
 */
public class BookmarkDialogParams extends DialogParams {

    private final BundleRegistry bundleRegistry;

    private final BookmarkStorage storage;

    private final StorageFile directory;

    /**
     * Creates params.
     *
     * @param config the config of the dialog
     * @param windowType the type of the window of the dialog
     * @param settings the settings of the shell
     * @param storage the storage of the bookmarks
     * @param directory the directory whose bookmark is added or whose bookmarks are edited; to edit them, it must have
     *     at least one
     */
    public BookmarkDialogParams(BookmarkDialogConfig config, WindowType windowType, ShellSettings settings,
            BundleRegistry bundleRegistry, BookmarkStorage storage, StorageFile directory) {
        super(config, windowType, settings);
        this.bundleRegistry = bundleRegistry;
        this.storage = storage;
        this.directory = directory;
    }

    public BundleRegistry getBundleRegistry() {
        return bundleRegistry;
    }

    @Override
    public BookmarkDialogConfig getConfig() {
        return (BookmarkDialogConfig) super.getConfig();
    }

    public BookmarkStorage getStorage() {
        return storage;
    }

    public StorageFile getDirectory() {
        return directory;
    }

    @Override
    public void validate() {
        super.validate();
        Objects.requireNonNull(bundleRegistry);
        Objects.requireNonNull(getConfig());
        Objects.requireNonNull(storage);
        Objects.requireNonNull(directory);
    }
}
