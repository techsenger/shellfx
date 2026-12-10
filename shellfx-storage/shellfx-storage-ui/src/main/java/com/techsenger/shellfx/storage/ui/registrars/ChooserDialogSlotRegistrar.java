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
import com.techsenger.shellfx.storage.ui.slots.ChooserDialogSlots.LeadingToolBar;
import com.techsenger.shellfx.storage.ui.slots.ChooserDialogSlots.TrailingToolBar;

/**
 * Puts the groups into the tool bars of the chooser dialogs. The application registers it before
 * {@link ChooserDialogControlRegistrar}.
 *
 * @author Pavel Castornii
 */
public class ChooserDialogSlotRegistrar extends AbstractSlotRegistrar {

    public ChooserDialogSlotRegistrar(SlotRegistry registry) {
        super(registry);
    }

    @Override
    public void register() {
        register(LeadingToolBar.TOOL_BAR, 100, LeadingToolBar.DEFAULT_GROUP);
        register(TrailingToolBar.TOOL_BAR, 100, TrailingToolBar.DEFAULT_GROUP);
    }
}
