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

package com.techsenger.shellfx.storage.ui.place;

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.core.area.AreaPort;
import com.techsenger.shellfx.storage.base.StorageFile;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.collections.ObservableList;

/**
 *
 * @author Pavel Castornii
 */
public interface PlacesAreaPort extends AreaPort {

    /**
     * Returns this area's current directory, even when it isn't the directory of any place below it.
     */
    @Nullable StorageFile getDirectory();

    /**
     * Sets this area's current directory, highlighting the place it matches below, if any.
     *
     * @param directory the directory to highlight.
     */
    void setDirectory(StorageFile directory);

    ObjectProperty<@Nullable StorageFile> directoryProperty();

    /**
     * Returns the group of the place that the current directory matches, or {@code null} if it matches none. It is
     * updated before the place, so a listener of the place reads the group of the new place.
     */
    @Nullable PlaceGroup getGroup();

    ReadOnlyObjectProperty<@Nullable PlaceGroup> groupProperty();

    /**
     * Returns the general group, the personal directories of the user, which this area fills itself.
     */
    DefaultPlaceGroup getGeneralGroup();

    /**
     * Returns the group of the storages of the registry, which this area fills itself.
     */
    DefaultPlaceGroup getStorageGroup();

    /**
     * Returns the group of the bookmark groups of the user, which this area fills itself; it is shown only when the
     * registry has a bookmark storage.
     */
    DefaultPlaceGroup getBookmarkGroup();

    /**
     * Returns the groups of the application, shown after the storages in the order of the list. A group must be in the
     * list once; adding it twice is not supported.
     */
    ObservableList<CustomPlaceGroup> getCustomGroups();

    /**
     * Returns the place that the current directory matches, or {@code null} if it matches none. When several places
     * match, the one of the group shown first is returned.
     */
    @Nullable Place getPlace();

    ReadOnlyObjectProperty<@Nullable Place> placeProperty();

    /**
     * Returns the group whose header the context menu was requested on, or {@code null} if it was requested on a
     * place, so that the items of the menu know what to act on.
     */
    @Nullable PlaceGroup getActionGroup();

    ReadOnlyObjectProperty<@Nullable PlaceGroup> actionGroupProperty();

    /**
     * Returns the place the context menu was requested on, or {@code null} if it was requested on the header of a
     * group, so that the items of the menu know what to act on.
     */
    @Nullable Place getActionPlace();

    ReadOnlyObjectProperty<@Nullable Place> actionPlaceProperty();
}
