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

import com.techsenger.shellfx.material.color.ModelColor;
import com.techsenger.shellfx.material.color.PaletteColor;
import java.util.ArrayList;
import java.util.List;

/**
 * Creates the default colors of the palette and of the user.
 *
 * @author Pavel Castornii
 */
public final class ColorPalettes {

    private static final int COLUMN_COUNT = 12;

    private static final int HUE_ROW_COUNT = 11;

    private static final double LIGHTEST = 0.96;

    private static final double DARKEST = 0.26;

    private static final double FIRST_HUE = 20;

    private static final double HUE_STEP = 30;

    private static final double CHROMA_LIMIT = 0.18;

    private static final double MAX_CHROMA = 0.4;

    private static final double CHROMA_TOLERANCE = 0.002;

    private static final int SEARCH_STEPS = 16;

    /**
     * The basic colors in RGB, two rows of the grid with the button that adds a color in the last cell.
     */
    private static final int[] BASIC_COLORS = {
        0xFF0000, 0xFFA500, 0xFFD700, 0xFFFF00, 0x00FF00, 0x008000, 0x008080, 0x00FFFF, 0x0000FF, 0x000080,
        0x800080, 0xFF00FF, 0xFFC0CB, 0xFF7F50, 0x800000, 0x8B4513, 0x808000, 0x40E0D0, 0x4B0082, 0xEE82EE,
        0x87CEEB, 0xB57EDC, 0xFA8072
    };

    /**
     * Creates a square grid of 12 by 12 colors in OKLCH: the first row of grays from white to black, and under it
     * the 11 rows of the hues from the dark to the light. A color has the largest chroma that fits into sRGB, but
     * not more than a limit, so the lightness of the colors looks equal.
     *
     * @return a new modifiable list of the colors, row by row
     */
    public static List<PaletteColor> createDefaultColors() {
        var converter = new OklchColorModel().getValueConverter();
        var colors = new ArrayList<PaletteColor>();
        for (var i = 0; i < COLUMN_COUNT; i++) {
            colors.add(createColor(converter, 1 - (double) i / (COLUMN_COUNT - 1), 0, 0));
        }
        for (var row = 0; row < HUE_ROW_COUNT; row++) {
            var lightness = DARKEST + row * (LIGHTEST - DARKEST) / (HUE_ROW_COUNT - 1);
            for (var i = 0; i < COLUMN_COUNT; i++) {
                var hue = (FIRST_HUE + i * HUE_STEP) % 360;
                var chroma = Math.min(findMaxChroma(converter, lightness, hue), CHROMA_LIMIT);
                colors.add(createColor(converter, lightness, chroma, hue));
            }
        }
        return colors;
    }

    /**
     * Creates the 23 basic colors in RGB, such as red, green and blue, which fill two rows of the grid together with
     * the button that adds a color. White, gray and black are not among them, as the palette has them. They are meant
     * as the first colors of the user, not as a part of the palette.
     *
     * @return a new modifiable list of the colors
     */
    public static List<PaletteColor> createUserColors() {
        var converter = new RgbColorModel().getValueConverter();
        var colors = new ArrayList<PaletteColor>();
        for (var rgb : BASIC_COLORS) {
            var values = new double[] {(rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF};
            colors.add(new PaletteColor(ModelColor.of(DefaultColorModelName.RGB, values, 1),
                    converter.toRgb(values)));
        }
        return colors;
    }

    private static PaletteColor createColor(ValueConverter converter, double lightness, double chroma, double hue) {
        var values = new double[] {lightness * 100, chroma, hue};
        return new PaletteColor(ModelColor.of(DefaultColorModelName.OKLCH, values, 1), converter.toRgb(values));
    }

    /**
     * Finds the largest chroma that is not clipped when converted to sRGB. A clipped color gives back a smaller
     * chroma than it had.
     */
    private static double findMaxChroma(ValueConverter converter, double lightness, double hue) {
        var low = 0.0;
        var high = MAX_CHROMA;
        for (var i = 0; i < SEARCH_STEPS; i++) {
            var middle = (low + high) / 2;
            var values = new double[] {lightness * 100, middle, hue};
            var chroma = converter.fromRgb(converter.toRgb(values), values)[1];
            if (chroma >= middle - CHROMA_TOLERANCE) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return low;
    }

    private ColorPalettes() {
        // empty
    }
}
