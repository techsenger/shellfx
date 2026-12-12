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

import com.techsenger.shellfx.core.popup.PopupComposer;

/**
 * The composer of the popup with the palette of colors.
 *
 * @author Pavel Castornii
 */
public interface ColorPalettePopupComposer extends PopupComposer {

    /**
     * Opens the dialog that chooses a color, which belongs to the window of the popup.
     *
     * @param params the params of the dialog
     * @return the port of the dialog, which is not visible yet
     */
    ColorChooserDialogPort openColorChooserDialog(ColorChooserDialogParams params);
}
