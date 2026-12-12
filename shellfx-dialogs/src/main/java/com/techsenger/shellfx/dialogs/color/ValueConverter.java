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
 * Converts the values of the channels of a color model to sRGB and to the text the user sees and back, and gives the
 * colors of the sliders of the channels. A converter has no state, so one instance can serve many models and dialogs.
 *
 * @author Pavel Castornii
 */
public interface ValueConverter {

    /**
     * Converts the values of the channels to sRGB; a color outside of sRGB is clipped to it.
     *
     * @param values the values of all the channels, within their ranges; the array is not kept
     * @return the values in sRGB
     */
    SRgb toRgb(double[] values);

    /**
     * Converts sRGB to the values of the channels. The previous values keep the values the color does not
     * define, such as the hue of a gray, so that they do not jump while the user moves through such colors.
     *
     * @param rgb the values in sRGB
     * @param previous the previous values of the channels, or {@code null}
     * @return a new array of the values of the channels, within their ranges
     */
    double[] fromRgb(SRgb rgb, double @Nullable [] previous);

    /**
     * Returns the color of one value of a channel for its slider, which shows the range of the channel alone. The
     * other channels take fixed reference values; a channel without a color of its own, such as saturation, can take
     * the current hue.
     *
     * @param index the index of the channel
     * @param value the value of the channel
     * @param values the current values of all the channels; the array is not kept
     * @return the values in sRGB
     */
    SRgb toChannelRgb(int index, double value, double[] values);

    /**
     * Returns the values of the channels as one text of numbers without units, the opacity not included, for example
     * {@code 58, 123, 213}.
     *
     * @param channels the channels of the model
     * @param values the values of all the channels
     * @return the text of the values
     */
    default String toValue(List<ColorChannel> channels, double[] values) {
        var builder = new StringBuilder();
        for (var i = 0; i < channels.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(channels.get(i).formatNumber(values[i]));
        }
        return builder.toString();
    }

    /**
     * Parses the text of the values typed by the user, one value for every channel; the values may be separated by
     * commas or spaces and may have their units.
     *
     * @param channels the channels of the model
     * @param text the typed text
     * @return a new array of the values of the channels, clamped to their ranges
     * @throws IllegalArgumentException if the text is not a value of the model
     */
    default double[] fromValue(List<ColorChannel> channels, String text) {
        var parts = text.trim().split("[\\s,]+");
        if (parts.length != channels.size()) {
            throw new IllegalArgumentException("Wrong number of the values: " + text);
        }
        var values = new double[parts.length];
        for (var i = 0; i < parts.length; i++) {
            values[i] = channels.get(i).parse(parts[i]);
        }
        return values;
    }
}
