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

package com.techsenger.shellfx.storage.ui.slots;

import com.techsenger.shellfx.material.slot.ContextMenuSlot;
import com.techsenger.shellfx.material.slot.GroupSlot;
import com.techsenger.shellfx.storage.ui.place.PlacesAreaView;
import javafx.scene.control.MenuItem;

/**
 * The slots - the context menus of the places area and their groups; plugins register their own groups and controls
 * into them. The menu of a group acts on the group the header stands for, and the menu of a place on the place.
 *
 * @author Pavel Castornii
 */
public final class PlacesAreaSlots {

    public static final class GroupMenu {

        public static final ContextMenuSlot<PlacesAreaView> MENU =
                new ContextMenuSlot<>(PlacesAreaView.class, "Group");

        public static final GroupSlot<PlacesAreaView, MenuItem> DEFAULT_GROUP =
                new GroupSlot<>(PlacesAreaView.class, "Default");

        private GroupMenu() {
            // empty
        }
    }

    public static final class PlaceMenu {

        public static final ContextMenuSlot<PlacesAreaView> MENU =
                new ContextMenuSlot<>(PlacesAreaView.class, "Place");

        public static final GroupSlot<PlacesAreaView, MenuItem> DEFAULT_GROUP =
                new GroupSlot<>(PlacesAreaView.class, "Default");

        private PlaceMenu() {
            // empty
        }
    }

    private PlacesAreaSlots() {
        // empty
    }
}
