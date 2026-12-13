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

import com.techsenger.shellfx.core.window.WindowComposer;

/**
 * The composer of the color chooser dialog.
 *
 * @author Pavel Castornii
 */
public interface ColorChooserDialogComposer extends WindowComposer {

    /**
     * Opens the color eyedropper dialog, of the same window type as the chooser. It is not owned by the chooser,
     * which is hidden while the user picks a color, but by the nearest window that stays shown.
     *
     * @param params the params of the eyedropper
     * @return the port of the eyedropper
     */
    ColorEyedropperDialogPort openEyedropperDialog(ColorEyedropperDialogParams params);
}
