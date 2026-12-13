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

package com.techsenger.shellfx.demo.dialogs;

import com.techsenger.shellfx.base.i18n.TextKey;
import com.techsenger.shellfx.demo.i18n.DemoBundle;

/**
 *
 * @author Pavel Castornii
 */
enum DialogType {

    ADD_BOOKMARK(DemoBundle.Dialogs.TYPE_ADD_BOOKMARK),

    BOOKMARKS(DemoBundle.Dialogs.TYPE_BOOKMARKS),

    COLOR_CHOOSER(DemoBundle.Dialogs.TYPE_COLOR_CHOOSER),

    COLOR_EYEDROPPER(DemoBundle.Dialogs.TYPE_COLOR_EYEDROPPER),

    CONFIRMATION(DemoBundle.Dialogs.TYPE_CONFIRMATION),

    DEMO(DemoBundle.Dialogs.TYPE_DEMO),

    EDIT_BOOKMARK(DemoBundle.Dialogs.TYPE_EDIT_BOOKMARK),

    ERROR(DemoBundle.Dialogs.TYPE_ERROR),

    INFO(DemoBundle.Dialogs.TYPE_INFO),

    INFO_LONG(DemoBundle.Dialogs.TYPE_INFO_LONG),

    LONG_TEXT(DemoBundle.Dialogs.TYPE_LONG_TEXT),

    NAME_VALUE(DemoBundle.Dialogs.TYPE_NAME_VALUE),

    OPEN_FILE(DemoBundle.Dialogs.TYPE_OPEN_FILE),

    PAGE(DemoBundle.Dialogs.TYPE_PAGE),

    PROGRESS(DemoBundle.Dialogs.TYPE_PROGRESS),

    SAVE_FILE(DemoBundle.Dialogs.TYPE_SAVE_FILE),

    SAVE_FILE_SLOW(DemoBundle.Dialogs.TYPE_SAVE_FILE_SLOW),

    SELECT_FOLDER(DemoBundle.Dialogs.TYPE_SELECT_FOLDER),

    TEXT(DemoBundle.Dialogs.TYPE_TEXT),

    TEXTS(DemoBundle.Dialogs.TYPE_TEXTS),

    TEXT_CHOICE(DemoBundle.Dialogs.TYPE_TEXT_CHOICE),

    TREE_PAGE(DemoBundle.Dialogs.TYPE_TREE_PAGE),

    WARNING(DemoBundle.Dialogs.TYPE_WARNING);

    private final TextKey textKey;

    DialogType(TextKey textKey) {
        this.textKey = textKey;
    }

    TextKey getTextKey() {
        return textKey;
    }
}
