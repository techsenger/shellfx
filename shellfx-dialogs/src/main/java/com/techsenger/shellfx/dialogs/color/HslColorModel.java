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
 * The HSL model: hue in degrees, saturation and lightness in percent. The hue slider is the full spectrum, the
 * saturation slider goes from gray to the pure current hue and the lightness slider from black through it to white.
 *
 * @author Pavel Castornii
 */
public class HslColorModel extends AbstractColorModel {

    /**
     * Converts the values of the HSL model.
     */
    private static final class HslValueConverter implements ValueConverter {

        /**
         * The values in HSL.
         *
         * @param hue the hue, from 0 to 360
         * @param saturation the saturation, from 0 to 1
         * @param lightness the lightness, from 0 to 1
         */
        record Hsl(double hue, double saturation, double lightness) { }

        /**
         * Converts sRGB to HSL.
         *
         * @param rgb the values to convert
         * @param previous the previous values whose hue and saturation are kept where the color does not define them,
         *     or {@code null}
         * @return the values in HSL
         */
        private static Hsl rgbToHsl(SRgb rgb, @Nullable Hsl previous) {
            var max = Math.max(rgb.red(), Math.max(rgb.green(), rgb.blue()));
            var min = Math.min(rgb.red(), Math.min(rgb.green(), rgb.blue()));
            var delta = max - min;
            var lightness = (max + min) / 2;
            var hue = ColorConversions.computeHue(rgb, max, delta, previous == null ? 0 : previous.hue());
            double saturation;
            if (lightness < ColorConversions.EPSILON || lightness > 1 - ColorConversions.EPSILON) {
                saturation = previous == null ? 0 : previous.saturation();
            } else {
                saturation = delta / (1 - Math.abs(2 * lightness - 1));
            }
            return new Hsl(hue, ColorConversions.clamp(saturation), ColorConversions.clamp(lightness));
        }

        /**
         * Converts HSL to sRGB.
         *
         * @param hsl the values to convert
         * @return the values in sRGB
         */
        private static SRgb hslToRgb(Hsl hsl) {
            var chroma = (1 - Math.abs(2 * hsl.lightness() - 1)) * hsl.saturation();
            return ColorConversions.chromaToRgb(hsl.hue(), chroma, hsl.lightness() - chroma / 2);
        }

        @Override
        public SRgb toRgb(double[] values) {
            return hslToRgb(new Hsl(values[0], values[1] / 100, values[2] / 100));
        }

        @Override
        public double[] fromRgb(SRgb rgb, double @Nullable [] previous) {
            var hsl = rgbToHsl(rgb,
                    previous == null ? null : new Hsl(previous[0], previous[1] / 100, previous[2] / 100));
            return new double[] {hsl.hue(), hsl.saturation() * 100, hsl.lightness() * 100};
        }

        @Override
        public SRgb toChannelRgb(int index, double value, double[] values) {
            var hsl = switch (index) {
                case 0 -> new Hsl(value, 1, 0.5);
                case 1 -> new Hsl(values[0], value / 100, 0.5);
                case 2 -> new Hsl(values[0], 1, value / 100);
                default -> throw new IllegalArgumentException("No channel " + index);
            };
            return hslToRgb(hsl);
        }
    }

    public HslColorModel() {
        super(DefaultColorModelName.HSL, List.of(
                new ColorChannel("H", 0, 360, 0, "°", true),
                new ColorChannel("S", 0, 100, 0, "%", true),
                new ColorChannel("L", 0, 100, 0, "%", true)),
                new HslValueConverter());
    }
}
