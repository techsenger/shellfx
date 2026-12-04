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

import com.techsenger.annotations.Unmodifiable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * A group every places area has and fills itself, such as the personal directories of the user or the storages, so
 * its places can't be changed from outside.
 *
 * @author Pavel Castornii
 */
public final class DefaultPlaceGroup extends PlaceGroup {

    private final ObservableList<Place> modifiablePlaces = FXCollections.observableArrayList();

    private final ObservableList<Place> places = FXCollections.unmodifiableObservableList(modifiablePlaces);

    DefaultPlaceGroup(String name) {
        super(name);
    }

    @Override
    public @Unmodifiable ObservableList<Place> getPlaces() {
        return places;
    }

    ObservableList<Place> getModifiablePlaces() {
        return modifiablePlaces;
    }
}
