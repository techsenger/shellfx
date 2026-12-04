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

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * A group of places an application adds to a places area, such as its bookmarks, and fills and changes itself; the
 * area shows the changes of its places.
 *
 * @author Pavel Castornii
 */
public final class CustomPlaceGroup extends PlaceGroup {

    private final ObservableList<Place> places = FXCollections.observableArrayList();

    /**
     * Creates an empty group.
     *
     * @param name the name shown as the header of the group
     */
    public CustomPlaceGroup(String name) {
        super(name);
    }

    @Override
    public ObservableList<Place> getPlaces() {
        return places;
    }
}
