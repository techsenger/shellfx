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

package com.techsenger.shellfx.storage.ui.registrars;

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarkSupport;
import java.util.function.Supplier;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/**
 * Opens the editing of the bookmarks from the context menu of the places area.
 *
 * @author Pavel Castornii
 */
final class EditBookmarksItemHandler implements EventHandler<ActionEvent> {

    private final Supplier<BookmarkSupport> supportSupplier;

    private final Supplier<@Nullable StorageFile> groupSupplier;

    /**
     * Creates the handler.
     *
     * @param supportSupplier gives the support that opens the dialog
     * @param groupSupplier gives the directory of the bookmark group the dialog shows first, or {@code null} for none
     *     in particular
     */
    EditBookmarksItemHandler(Supplier<BookmarkSupport> supportSupplier,
            Supplier<@Nullable StorageFile> groupSupplier) {
        this.supportSupplier = supportSupplier;
        this.groupSupplier = groupSupplier;
    }

    @Override
    public void handle(ActionEvent event) {
        supportSupplier.get().showBookmarksDialog(groupSupplier.get(), () -> { });
    }
}
