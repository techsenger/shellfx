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

package com.techsenger.shellfx.storage.ui.chooser;

import com.techsenger.shellfx.material.button.DefaultResultButtonName;
import com.techsenger.shellfx.material.button.ResultButtonName;

/**
 * The names of the result buttons of the file chooser dialog: its main buttons, of which the dialog has the one that
 * matches its type, along with the buttons all the chooser dialogs have.
 *
 * @author Pavel Castornii
 */
public interface FileChooserDialogButtons extends ChooserDialogButtons {

    ResultButtonName OPEN = new DefaultResultButtonName();

    ResultButtonName SAVE = new DefaultResultButtonName();
}
