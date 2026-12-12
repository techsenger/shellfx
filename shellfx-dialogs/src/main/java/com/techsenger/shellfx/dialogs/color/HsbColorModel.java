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
 * The HSB model: hue in degrees, saturation and brightness in percent. The hue slider is the full spectrum, the
 * saturation slider goes from white and the brightness slider from black to the pure current hue.
 *
 * @author Pavel Castornii
 */
public class HsbColorModel extends AbstractColorModel {

    /**
     * Converts the values of the HSB model.
     */
    private static final class HsbValueConverter implements ValueConverter {

        /**
         * The values in HSB.
         *
         * @param hue the hue, from 0 to 360
         * @param saturation the saturation, from 0 to 1
         * @param brightness the brightness, from 0 to 1
         */
        record Hsb(double hue, double saturation, double brightness) { }

        /**
         * Converts sRGB to HSB.
         *
         * @param rgb the values to convert
         * @param previous the previous values whose hue and saturation are kept where the color does not define them,
         *     or {@code null}
         * @return the values in HSB
         */
        private static Hsb rgbToHsb(SRgb rgb, @Nullable Hsb previous) {
            var max = Math.max(rgb.red(), Math.max(rgb.green(), rgb.blue()));
            var min = Math.min(rgb.red(), Math.min(rgb.green(), rgb.blue()));
            var delta = max - min;
            var hue = ColorConversions.computeHue(rgb, max, delta, previous == null ? 0 : previous.hue());
            double saturation;
            if (max < ColorConversions.EPSILON) {
                saturation = previous == null ? 0 : previous.saturation();
            } else {
                saturation = delta / max;
            }
            return new Hsb(hue, ColorConversions.clamp(saturation), ColorConversions.clamp(max));
        }

        /**
         * Converts HSB to sRGB.
         *
         * @param hsb the values to convert
         * @return the values in sRGB
         */
        private static SRgb hsbToRgb(Hsb hsb) {
            var chroma = hsb.brightness() * hsb.saturation();
            return ColorConversions.chromaToRgb(hsb.hue(), chroma, hsb.brightness() - chroma);
        }

        @Override
        public SRgb toRgb(double[] values) {
            return hsbToRgb(new Hsb(values[0], values[1] / 100, values[2] / 100));
        }

        @Override
        public double[] fromRgb(SRgb rgb, double @Nullable [] previous) {
            var hsb = rgbToHsb(rgb,
                    previous == null ? null : new Hsb(previous[0], previous[1] / 100, previous[2] / 100));
            return new double[] {hsb.hue(), hsb.saturation() * 100, hsb.brightness() * 100};
        }

        @Override
        public SRgb toChannelRgb(int index, double value, double[] values) {
            var hsb = switch (index) {
                case 0 -> new Hsb(value, 1, 1);
                case 1 -> new Hsb(values[0], value / 100, 1);
                case 2 -> new Hsb(values[0], 1, value / 100);
                default -> throw new IllegalArgumentException("No channel " + index);
            };
            return hsbToRgb(hsb);
        }
    }

    public HsbColorModel() {
        super(DefaultColorModelName.HSB, List.of(
                new ColorChannel("H", 0, 360, 0, "°", true),
                new ColorChannel("S", 0, 100, 0, "%", true),
                new ColorChannel("B", 0, 100, 0, "%", true)),
                new HsbValueConverter());
    }
}
