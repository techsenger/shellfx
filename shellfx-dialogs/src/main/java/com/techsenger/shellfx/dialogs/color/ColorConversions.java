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

import com.techsenger.shellfx.material.color.SRgb;
import javafx.scene.paint.Color;

/**
 * The conversions shared by the color models of the color chooser: the clamping of values, the hue and the JavaFX
 * color of sRGB. The conversions of one model are kept in the model itself.
 *
 * @author Pavel Castornii
 */
final class ColorConversions {

    static final double EPSILON = 1e-6;

    /**
     * Returns the opaque JavaFX color of the given values, clamping every channel to the range of sRGB.
     *
     * @param rgb the values
     * @return the color
     */
    public static Color toColor(SRgb rgb) {
        return Color.color(clamp(rgb.red()), clamp(rgb.green()), clamp(rgb.blue()));
    }

    /**
     * Returns the values with every channel clamped to the range of sRGB.
     *
     * @param rgb the values
     * @return the clamped values
     */
    public static SRgb clamp(SRgb rgb) {
        return new SRgb(clamp(rgb.red()), clamp(rgb.green()), clamp(rgb.blue()));
    }

    static double clamp(double value) {
        if (value < 0) {
            return 0;
        }
        if (value > 1) {
            return 1;
        }
        return value;
    }

    static double normalizeHue(double hue) {
        var result = hue % 360;
        if (result < 0) {
            result += 360;
        }
        return result;
    }

    static double computeHue(SRgb rgb, double max, double delta, double previousHue) {
        if (delta < EPSILON) {
            return previousHue;
        }
        double hue;
        if (max == rgb.red()) {
            hue = 60 * ((rgb.green() - rgb.blue()) / delta);
        } else if (max == rgb.green()) {
            hue = 60 * ((rgb.blue() - rgb.red()) / delta + 2);
        } else {
            hue = 60 * ((rgb.red() - rgb.green()) / delta + 4);
        }
        return normalizeHue(hue);
    }

    static SRgb chromaToRgb(double hue, double chroma, double match) {
        var sector = normalizeHue(hue) / 60;
        var x = chroma * (1 - Math.abs(sector % 2 - 1));
        double red;
        double green;
        double blue;
        if (sector < 1) {
            red = chroma;
            green = x;
            blue = 0;
        } else if (sector < 2) {
            red = x;
            green = chroma;
            blue = 0;
        } else if (sector < 3) {
            red = 0;
            green = chroma;
            blue = x;
        } else if (sector < 4) {
            red = 0;
            green = x;
            blue = chroma;
        } else if (sector < 5) {
            red = x;
            green = 0;
            blue = chroma;
        } else {
            red = chroma;
            green = 0;
            blue = x;
        }
        return new SRgb(clamp(red + match), clamp(green + match), clamp(blue + match));
    }

    private ColorConversions() {
        // empty
    }
}
