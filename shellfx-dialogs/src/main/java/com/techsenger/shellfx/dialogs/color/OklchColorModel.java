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

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.material.color.SRgb;
import java.util.List;

/**
 * The OKLCH model: perceptual lightness in percent, chroma up to 0.4 and hue in degrees. The colors outside of sRGB
 * are clipped to it. The lightness slider is gray, the chroma slider goes from gray to the current hue and the hue
 * slider is the spectrum, both at a fixed lightness of 70%, the latter at a chroma of 0.15.
 *
 * @author Pavel Castornii
 */
public class OklchColorModel extends AbstractColorModel {

    /**
     * Converts the values of the OKLCH model.
     */
    private static final class OklchValueConverter implements ValueConverter {

        /**
         * The values in OKLCH. A color may lie outside of the gamut of sRGB; it is clipped to it when converted.
         *
         * @param lightness the perceptual lightness, from 0 to 1
         * @param chroma the chroma, from 0, practically not more than 0.4
         * @param hue the hue, from 0 to 360
         */
        record Oklch(double lightness, double chroma, double hue) { }

        private static final double CHROMA_EPSILON = 1e-4;

        /**
         * Converts sRGB to OKLCH.
         *
         * @param rgb the values to convert
         * @param previous the previous values whose hue and chroma are kept where the color does not define them,
         *     or {@code null}
         * @return the values in OKLCH
         */
        private static Oklch rgbToOklch(SRgb rgb, @Nullable Oklch previous) {
            var red = toLinear(rgb.red());
            var green = toLinear(rgb.green());
            var blue = toLinear(rgb.blue());
            var l = Math.cbrt(0.4122214708 * red + 0.5363325363 * green + 0.0514459929 * blue);
            var m = Math.cbrt(0.2119034982 * red + 0.6806995451 * green + 0.1073969566 * blue);
            var s = Math.cbrt(0.0883024619 * red + 0.2817188376 * green + 0.6299787005 * blue);
            var lightness = 0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s;
            var a = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s;
            var b = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s;
            var chroma = Math.sqrt(a * a + b * b);
            double hue;
            if (chroma < CHROMA_EPSILON) {
                hue = previous == null ? 0 : previous.hue();
            } else {
                hue = ColorConversions.normalizeHue(Math.toDegrees(Math.atan2(b, a)));
            }
            if (lightness < ColorConversions.EPSILON || lightness > 1 - ColorConversions.EPSILON) {
                chroma = previous == null ? 0 : previous.chroma();
            }
            return new Oklch(ColorConversions.clamp(lightness), chroma, hue);
        }

        /**
         * Converts OKLCH to sRGB. A color outside of the gamut of sRGB is clipped to it; at the lightness of 0 or 1 the
         * color is black or white whatever its chroma and hue are, as CSS defines.
         *
         * @param oklch the values to convert
         * @return the values in sRGB
         */
        private static SRgb oklchToRgb(Oklch oklch) {
            if (oklch.lightness() <= 0) {
                return new SRgb(0, 0, 0);
            }
            if (oklch.lightness() >= 1) {
                return new SRgb(1, 1, 1);
            }
            var radians = Math.toRadians(oklch.hue());
            var a = oklch.chroma() * Math.cos(radians);
            var b = oklch.chroma() * Math.sin(radians);
            var l = oklch.lightness() + 0.3963377774 * a + 0.2158037573 * b;
            var m = oklch.lightness() - 0.1055613458 * a - 0.0638541728 * b;
            var s = oklch.lightness() - 0.0894841775 * a - 1.2914855480 * b;
            l = l * l * l;
            m = m * m * m;
            s = s * s * s;
            var red = 4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s;
            var green = -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s;
            var blue = -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s;
            return new SRgb(toGamma(red), toGamma(green), toGamma(blue));
        }

        private static double toLinear(double value) {
            if (value <= 0.04045) {
                return value / 12.92;
            }
            return Math.pow((value + 0.055) / 1.055, 2.4);
        }

        private static double toGamma(double value) {
            var clamped = ColorConversions.clamp(value);
            if (clamped <= 0.0031308) {
                return 12.92 * clamped;
            }
            return ColorConversions.clamp(1.055 * Math.pow(clamped, 1 / 2.4) - 0.055);
        }

        @Override
        public SRgb toRgb(double[] values) {
            return oklchToRgb(new Oklch(values[0] / 100, values[1], values[2]));
        }

        @Override
        public double[] fromRgb(SRgb rgb, double @Nullable [] previous) {
            var oklch = rgbToOklch(rgb,
                    previous == null ? null : new Oklch(previous[0] / 100, previous[1], previous[2]));
            return new double[] {oklch.lightness() * 100, Math.min(oklch.chroma(), MAX_CHROMA), oklch.hue()};
        }

        @Override
        public SRgb toChannelRgb(int index, double value, double[] values) {
            var oklch = switch (index) {
                case 0 -> new Oklch(value / 100, 0, values[2]);
                case 1 -> new Oklch(REFERENCE_LIGHTNESS, value, values[2]);
                case 2 -> new Oklch(REFERENCE_LIGHTNESS, REFERENCE_CHROMA, value);
                default -> throw new IllegalArgumentException("No channel " + index);
            };
            return oklchToRgb(oklch);
        }
    }

    private static final double MAX_CHROMA = 0.4;

    private static final double REFERENCE_LIGHTNESS = 0.7;

    private static final double REFERENCE_CHROMA = 0.15;

    public OklchColorModel() {
        super(DefaultColorModelName.OKLCH, List.of(
                new ColorChannel("L", 0, 100, 1, "%", true),
                new ColorChannel("C", 0, MAX_CHROMA, 3, "", true),
                new ColorChannel("H", 0, 360, 0, "°", true)),
                new OklchValueConverter());
    }
}
