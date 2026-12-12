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

import com.techsenger.shellfx.core.popup.PopupConfig;
import com.techsenger.shellfx.material.color.PaletteColor;
import java.io.Serial;
import java.util.List;

/**
 * The config of the popup with the palette of colors: the colors of the user, which are the same for every popup.
 *
 * @author Pavel Castornii
 */
public class ColorPalettePopupConfig extends PopupConfig {

    @Serial
    private static final long serialVersionUID = 1L;

    private List<PaletteColor> userColors = ColorPalettes.createUserColors();

    public List<PaletteColor> getUserColors() {
        return userColors;
    }

    public void setUserColors(List<PaletteColor> userColors) {
        this.userColors = userColors;
    }
}
