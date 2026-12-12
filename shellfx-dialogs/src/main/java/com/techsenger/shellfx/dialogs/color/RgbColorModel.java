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
 * The sRGB model: red, green and blue, from 0 to 255. The slider of a channel goes from black to the pure color of the
 * channel.
 *
 * @author Pavel Castornii
 */
public class RgbColorModel extends AbstractColorModel {

    /**
     * Converts the values of the sRGB model.
     */
    private static final class RgbValueConverter implements ValueConverter {

        @Override
        public SRgb toRgb(double[] values) {
            return new SRgb(values[0] / MAXIMUM, values[1] / MAXIMUM, values[2] / MAXIMUM);
        }

        @Override
        public double[] fromRgb(SRgb rgb, double @Nullable [] previous) {
            return new double[] {rgb.red() * MAXIMUM, rgb.green() * MAXIMUM, rgb.blue() * MAXIMUM};
        }

        @Override
        public SRgb toChannelRgb(int index, double value, double[] values) {
            var level = value / MAXIMUM;
            return switch (index) {
                case 0 -> new SRgb(level, 0, 0);
                case 1 -> new SRgb(0, level, 0);
                case 2 -> new SRgb(0, 0, level);
                default -> throw new IllegalArgumentException("No channel " + index);
            };
        }
    }

    private static final double MAXIMUM = 255;

    public RgbColorModel() {
        super(DefaultColorModelName.RGB, List.of(
                new ColorChannel("R", 0, MAXIMUM, 0, "", true),
                new ColorChannel("G", 0, MAXIMUM, 0, "", true),
                new ColorChannel("B", 0, MAXIMUM, 0, "", true)),
                new RgbValueConverter());
    }
}
