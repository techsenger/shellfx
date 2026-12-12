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

package com.techsenger.shellfx.demo.dialog;

import com.techsenger.shellfx.core.window.WindowComposer;
import com.techsenger.shellfx.dialogs.color.ColorPalettePopupParams;
import com.techsenger.shellfx.dialogs.color.ColorPalettePopupPort;

/**
 *
 * @author Pavel Castornii
 */
public interface DemoDialogComposer extends WindowComposer {

    /**
     * Opens the popup with the palette under the color picker.
     *
     * @param params the params of the popup
     * @return the port of the popup, which is not visible yet
     */
    ColorPalettePopupPort openColorPalettePopup(ColorPalettePopupParams params);
}
