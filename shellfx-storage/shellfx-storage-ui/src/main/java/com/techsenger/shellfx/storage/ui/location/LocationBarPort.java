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
import com.techsenger.annotations.Unmodifiable;
import com.techsenger.shellfx.core.area.AreaPort;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.ui.view.ActionFileOwnerPort;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.collections.ObservableList;

/**
 * Provides full access to the component's client API.
 *
 * @author Pavel Castornii
 */
public interface LocationBarPort extends AreaPort, ActionFileOwnerPort {

    @Unmodifiable ObservableList<StorageFile> getPathFiles();

    boolean isShowStorageIcon();

    /**
     * Shows or hides the icon on the root (storage) breadcrumb segment. Applies to the current breadcrumbs
     * immediately and to any popup opened afterward; a popup already open when this changes keeps showing
     * whatever it showed when it was opened.
     *
     * @param visible {@code true} to show the storage icon, {@code false} to hide it
     */
    void setShowStorageIcon(boolean visible);

    BooleanProperty showStorageIconProperty();

    boolean isEditMode();

    ReadOnlyBooleanProperty editModeProperty();

    @Nullable StorageFile getDirectory();

    void setDirectory(StorageFile directory);

    ObjectProperty<@Nullable StorageFile> directoryProperty();

    /**
     * Tells whether the directory has no directories in it, so that nothing is shown after its segment. It is
     * {@code true} until the owner finds out otherwise, and becomes {@code true} again whenever the directory changes.
     *
     * @return {@code true} if the arrow after the last segment is hidden
     */
    boolean isLeafDirectory();

    void setLeafDirectory(boolean leafDirectory);

    BooleanProperty leafDirectoryProperty();
}
