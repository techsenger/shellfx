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
 * The CMYK model without a color profile, all channels in percent; cyan, magenta and yellow are fixable, black is not.
 * The slider of a channel goes from white to the pure ink of the channel.
 *
 * @author Pavel Castornii
 */
public class CmykColorModel extends AbstractColorModel {

    /**
     * Converts the values of the CMYK model.
     */
    private static final class CmykValueConverter implements ValueConverter {

        /**
         * The values in CMYK without a color profile, every channel from 0 to 1.
         *
         * @param cyan the cyan channel
         * @param magenta the magenta channel
         * @param yellow the yellow channel
         * @param black the black channel
         */
        record Cmyk(double cyan, double magenta, double yellow, double black) { }

        /**
         * Converts sRGB to CMYK without a color profile.
         *
         * @param rgb the values to convert
         * @param previous the previous values whose cyan, magenta and yellow are kept for black, or {@code null}
         * @return the values in CMYK
         */
        private static Cmyk rgbToCmyk(SRgb rgb, @Nullable Cmyk previous) {
            var max = Math.max(rgb.red(), Math.max(rgb.green(), rgb.blue()));
            var black = 1 - max;
            if (max < ColorConversions.EPSILON) {
                if (previous == null) {
                    return new Cmyk(0, 0, 0, 1);
                }
                return new Cmyk(previous.cyan(), previous.magenta(), previous.yellow(), 1);
            }
            return new Cmyk(ColorConversions.clamp((max - rgb.red()) / max),
                    ColorConversions.clamp((max - rgb.green()) / max),
                    ColorConversions.clamp((max - rgb.blue()) / max), ColorConversions.clamp(black));
        }

        /**
         * Converts CMYK to sRGB without a color profile.
         *
         * @param cmyk the values to convert
         * @return the values in sRGB
         */
        private static SRgb cmykToRgb(Cmyk cmyk) {
            var white = 1 - cmyk.black();
            return new SRgb((1 - cmyk.cyan()) * white, (1 - cmyk.magenta()) * white, (1 - cmyk.yellow()) * white);
        }

        @Override
        public SRgb toRgb(double[] values) {
            return cmykToRgb(new Cmyk(values[0] / 100, values[1] / 100, values[2] / 100,
                    values[3] / 100));
        }

        @Override
        public double[] fromRgb(SRgb rgb, double @Nullable [] previous) {
            var cmyk = rgbToCmyk(rgb, previous == null ? null
                    : new Cmyk(previous[0] / 100, previous[1] / 100, previous[2] / 100, previous[3] / 100));
            return new double[] {cmyk.cyan() * 100, cmyk.magenta() * 100, cmyk.yellow() * 100, cmyk.black() * 100};
        }

        @Override
        public SRgb toChannelRgb(int index, double value, double[] values) {
            var ink = value / 100;
            var cmyk = switch (index) {
                case 0 -> new Cmyk(ink, 0, 0, 0);
                case 1 -> new Cmyk(0, ink, 0, 0);
                case 2 -> new Cmyk(0, 0, ink, 0);
                case 3 -> new Cmyk(0, 0, 0, ink);
                default -> throw new IllegalArgumentException("No channel " + index);
            };
            return cmykToRgb(cmyk);
        }
    }

    public CmykColorModel() {
        super(DefaultColorModelName.CMYK, List.of(
                new ColorChannel("C", 0, 100, 0, "%", true),
                new ColorChannel("M", 0, 100, 0, "%", true),
                new ColorChannel("Y", 0, 100, 0, "%", true),
                new ColorChannel("K", 0, 100, 0, "%", false)),
                new CmykValueConverter());
    }
}
