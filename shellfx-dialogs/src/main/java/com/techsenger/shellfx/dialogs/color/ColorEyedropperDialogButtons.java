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

package com.techsenger.shellfx.dialogs.color;

import com.techsenger.shellfx.material.button.DefaultResultButtonName;
import com.techsenger.shellfx.material.button.ResultButtonName;

/**
 * The results of the color eyedropper dialog: {@code OK} when the user has picked a color by clicking the snapshot,
 * {@code CANCEL} when the user has given up.
 *
 * @author Pavel Castornii
 */
public interface ColorEyedropperDialogButtons {

    ResultButtonName OK = new DefaultResultButtonName();

    ResultButtonName CANCEL = new DefaultResultButtonName();
}
