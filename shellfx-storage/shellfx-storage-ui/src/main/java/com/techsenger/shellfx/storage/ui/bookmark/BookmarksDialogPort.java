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
import com.techsenger.shellfx.core.dialog.DialogPort;
import com.techsenger.shellfx.material.RequestSetter;
import com.techsenger.shellfx.storage.base.StorageFile;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyObjectProperty;

/**
 * The port of the dialog that manages bookmarks and their groups.
 *
 * @author Pavel Castornii
 */
public interface BookmarksDialogPort extends DialogPort {

    @Nullable StorageFile getGroup();

    @RequestSetter
    void setGroup(@Nullable StorageFile group);

    ReadOnlyObjectProperty<@Nullable StorageFile> groupProperty();

    @Nullable StorageFile getBookmark();

    @RequestSetter
    void setBookmark(@Nullable StorageFile bookmark);

    ReadOnlyObjectProperty<@Nullable StorageFile> bookmarkProperty();

    double getDividerPosition();

    @RequestSetter
    void setDividerPosition(double position);

    ReadOnlyDoubleProperty dividerPositionProperty();
}
