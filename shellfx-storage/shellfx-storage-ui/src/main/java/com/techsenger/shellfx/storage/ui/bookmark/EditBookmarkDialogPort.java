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

import com.techsenger.annotations.Nullable;
import com.techsenger.annotations.Unmodifiable;
import com.techsenger.shellfx.material.RequestSetter;
import com.techsenger.shellfx.storage.base.StorageFile;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.collections.ObservableList;

/**
 * The port of the dialog that edits the bookmarks of a directory, one at a time. Every change of the group or the
 * name of the edited bookmark is made in the storage at once.
 *
 * @author Pavel Castornii
 */
public interface EditBookmarkDialogPort extends BookmarkDialogPort {

    /**
     * Returns the bookmarks of the directory, in the order of the groups.
     *
     * @return the bookmarks in their order
     */
    @Unmodifiable ObservableList<StorageFile> getBookmarks();

    @Nullable StorageFile getBookmark();

    @RequestSetter
    void setBookmark(@Nullable StorageFile bookmark);

    ReadOnlyObjectProperty<@Nullable StorageFile> bookmarkProperty();
}
