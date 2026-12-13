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

package com.techsenger.shellfx.dialogs.i18n;

import com.techsenger.shellfx.base.i18n.TextBundle;
import com.techsenger.shellfx.base.i18n.TextKey;

/**
 * The bundle of the texts of the module: the keys of its texts. The texts of a package are grouped in the
 * class named after it, the texts of no single package are the constants of this class.
 *
 * @author Pavel Castornii
 */
public final class DialogsBundle implements TextBundle {

    /**
     * The texts of the {@code alert} package.
     */
    public static final class Alert {

        public static final TextKey YES = new TextKey(DialogsBundle.class, "alert.yes");

        public static final TextKey NO = new TextKey(DialogsBundle.class, "alert.no");

        public static final TextKey INFO_TITLE = new TextKey(DialogsBundle.class, "alert.infoTitle");

        public static final TextKey ERROR_TITLE = new TextKey(DialogsBundle.class, "alert.errorTitle");

        public static final TextKey WARNING_TITLE = new TextKey(DialogsBundle.class, "alert.warningTitle");

        public static final TextKey CONFIRM_TITLE = new TextKey(DialogsBundle.class, "alert.confirmTitle");

        private Alert() {
            // empty
        }
    }

    /**
     * The texts of the {@code color} package.
     */
    public static final class Color {

        public static final TextKey CHOOSE_TITLE = new TextKey(DialogsBundle.class, "color.chooseTitle");

        public static final TextKey PICK_TITLE = new TextKey(DialogsBundle.class, "color.pickTitle");

        public static final TextKey NEW = new TextKey(DialogsBundle.class, "color.new");

        public static final TextKey OLD = new TextKey(DialogsBundle.class, "color.old");

        public static final TextKey MODEL = new TextKey(DialogsBundle.class, "color.model");

        public static final TextKey HEX = new TextKey(DialogsBundle.class, "color.hex");

        public static final TextKey VALUE = new TextKey(DialogsBundle.class, "color.value");

        public static final TextKey ALPHA = new TextKey(DialogsBundle.class, "color.alpha");

        public static final TextKey MORE = new TextKey(DialogsBundle.class, "color.more");

        public static final TextKey EDIT = new TextKey(DialogsBundle.class, "color.edit");

        public static final TextKey REMOVE = new TextKey(DialogsBundle.class, "color.remove");

        public static final TextKey SCREEN = new TextKey(DialogsBundle.class, "color.screen");

        public static final TextKey ZOOM = new TextKey(DialogsBundle.class, "color.zoom");

        public static final TextKey MAGNIFIER = new TextKey(DialogsBundle.class, "color.magnifier");

        public static final TextKey COLOR = new TextKey(DialogsBundle.class, "color.color");

        private Color() {
            // empty
        }
    }

    /**
     * The texts of the {@code namevalue} package.
     */
    public static final class NameValue {

        public static final TextKey NAME = new TextKey(DialogsBundle.class, "nameValue.name");

        public static final TextKey VALUE = new TextKey(DialogsBundle.class, "nameValue.value");

        private NameValue() {
            // empty
        }
    }

    /**
     * The texts of the {@code progress} package.
     */
    public static final class Progress {

        public static final TextKey TITLE = new TextKey(DialogsBundle.class, "progress.title");

        private Progress() {
            // empty
        }
    }

    /**
     * The texts of the {@code text} package.
     */
    public static final class Text {

        public static final TextKey TITLE = new TextKey(DialogsBundle.class, "text.title");

        public static final TextKey LONG_TITLE = new TextKey(DialogsBundle.class, "text.longTitle");

        public static final TextKey LIST_TITLE = new TextKey(DialogsBundle.class, "text.listTitle");

        public static final TextKey CHOICE_TITLE = new TextKey(DialogsBundle.class, "text.choiceTitle");

        public static final TextKey LABEL = new TextKey(DialogsBundle.class, "text.label");

        private Text() {
            // empty
        }
    }

    public static final TextKey OK = new TextKey(DialogsBundle.class, "ok");

    public static final TextKey CANCEL = new TextKey(DialogsBundle.class, "cancel");

    private DialogsBundle() {
        // empty
    }
}
