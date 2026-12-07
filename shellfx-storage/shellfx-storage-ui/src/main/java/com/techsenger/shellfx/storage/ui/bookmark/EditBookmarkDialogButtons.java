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

package com.techsenger.shellfx.storage.ui.bookmark;

import com.techsenger.shellfx.material.button.DefaultResultButtonName;
import com.techsenger.shellfx.material.button.ResultButtonName;

/**
 * The buttons of the dialog that edits the bookmarks of a directory.
 *
 * @author Pavel Castornii
 */
public interface EditBookmarkDialogButtons {

    /**
     * Removes the edited bookmark. The dialog reports it as its result only when no bookmark of the directory is left;
     * until then it shows the next one.
     */
    ResultButtonName REMOVE = new DefaultResultButtonName();

    ResultButtonName CLOSE = new DefaultResultButtonName();
}
