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

package com.techsenger.shellfx.material.color;

import java.io.Serial;
import java.io.Serializable;
import java.util.Locale;
import java.util.Objects;
import javafx.scene.paint.Color;

/**
 * An immutable serializable color of a palette: the color in its own model, which is kept to be edited again, and
 * its sRGB values, which are shown without knowing the model. The opacity is the one of the model color.
 *
 * @param modelColor the color in its own model
 * @param srgb the values of the color in sRGB, the channels from 0 to 1
 * @author Pavel Castornii
 */
public record PaletteColor(ModelColor modelColor, SRgb srgb) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private static double clamp(double value) {
        return Math.max(0, Math.min(1, value));
    }

    private static int toByte(double value) {
        return (int) Math.round(clamp(value) * 255);
    }

    public PaletteColor {
        Objects.requireNonNull(modelColor);
        Objects.requireNonNull(srgb);
    }

    /**
     * Returns the JavaFX color to show, the channels outside of sRGB being clamped.
     *
     * @return the color with the opacity of the model color
     */
    public Color toColor() {
        return Color.color(clamp(srgb.red()), clamp(srgb.green()), clamp(srgb.blue()), clamp(modelColor.getAlpha()));
    }

    /**
     * Returns the color as text, for example {@code #3A7BD5FF}: the red, green, blue and alpha channels in
     * hexadecimal.
     *
     * @return the text of the color
     */
    public String toRgbaHex() {
        return String.format(Locale.ROOT, "#%02X%02X%02X%02X", toByte(srgb.red()), toByte(srgb.green()),
                toByte(srgb.blue()), toByte(modelColor.getAlpha()));
    }
}
