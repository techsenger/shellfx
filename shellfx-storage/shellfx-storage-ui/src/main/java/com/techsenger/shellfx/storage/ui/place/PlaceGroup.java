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

import java.util.Objects;
import javafx.collections.ObservableList;

/**
 * A group of places, shown as a section of the places area with its name as the header. Groups are compared by
 * identity, so one group can be told from another even when their names and places are the same.
 *
 * @author Pavel Castornii
 */
public abstract sealed class PlaceGroup permits DefaultPlaceGroup, CustomPlaceGroup {

    private final String name;

    PlaceGroup(String name) {
        this.name = Objects.requireNonNull(name, "Name can't be null");
    }

    public String getName() {
        return name;
    }

    /**
     * Returns the places of the group in the order they are shown.
     */
    public abstract ObservableList<Place> getPlaces();
}
