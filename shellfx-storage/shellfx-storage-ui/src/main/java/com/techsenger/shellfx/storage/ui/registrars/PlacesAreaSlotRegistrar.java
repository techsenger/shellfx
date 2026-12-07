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

import com.techsenger.shellfx.core.registrars.AbstractSlotRegistrar;
import com.techsenger.shellfx.core.registries.SlotRegistry;
import com.techsenger.shellfx.storage.ui.slots.PlacesAreaSlots.GroupMenu;
import com.techsenger.shellfx.storage.ui.slots.PlacesAreaSlots.PlaceMenu;

/**
 * Puts the groups of the context menus of the places area into place. The application registers it before
 * {@link PlacesAreaControlRegistrar}.
 *
 * @author Pavel Castornii
 */
public class PlacesAreaSlotRegistrar extends AbstractSlotRegistrar {

    public PlacesAreaSlotRegistrar(SlotRegistry registry) {
        super(registry);
    }

    @Override
    public void register() {
        register(GroupMenu.MENU, 100, GroupMenu.DEFAULT_GROUP);
        register(PlaceMenu.MENU, 100, PlaceMenu.DEFAULT_GROUP);
    }
}
