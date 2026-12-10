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

import com.techsenger.shellfx.material.slot.GroupSlot;
import com.techsenger.shellfx.material.slot.ToolBarSlot;
import com.techsenger.shellfx.storage.ui.chooser.AbstractChooserDialogView;
import javafx.scene.control.Control;

/**
 * The slots of the chooser dialogs: the tool bars on both sides of the location bar and their groups.
 *
 * @author Pavel Castornii
 */
public final class ChooserDialogSlots {

    /**
     * The tool bar on the left of the location bar, with the buttons that move through the directories.
     */
    public static final class LeadingToolBar {

        public static final ToolBarSlot<AbstractChooserDialogView<?>> TOOL_BAR =
                new ToolBarSlot<>(AbstractChooserDialogView.class, "Leading");

        /**
         * The only group of the tool bar; a control is put among the others by its position.
         */
        public static final GroupSlot<AbstractChooserDialogView<?>, Control> DEFAULT_GROUP =
                new GroupSlot<>(AbstractChooserDialogView.class, "Default");

        private LeadingToolBar() {
            // empty
        }
    }

    /**
     * The tool bar on the right of the location bar, with the actions on the current directory and the modes of the
     * files.
     */
    public static final class TrailingToolBar {

        public static final ToolBarSlot<AbstractChooserDialogView<?>> TOOL_BAR =
                new ToolBarSlot<>(AbstractChooserDialogView.class, "Trailing");

        /**
         * The only group of the tool bar; a control is put among the others by its position.
         */
        public static final GroupSlot<AbstractChooserDialogView<?>, Control> DEFAULT_GROUP =
                new GroupSlot<>(AbstractChooserDialogView.class, "Default");

        private TrailingToolBar() {
            // empty
        }
    }

    private ChooserDialogSlots() {
        // empty
    }
}
