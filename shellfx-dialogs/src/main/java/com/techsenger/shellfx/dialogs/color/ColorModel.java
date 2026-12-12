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

import com.techsenger.annotations.Unmodifiable;
import com.techsenger.shellfx.material.color.ColorModelName;
import com.techsenger.shellfx.material.color.SRgb;
import java.util.List;

/**
 * A color model of the color chooser, which the user picks in the list of the models. A model has the channels and
 * a converter to and from sRGB; the values of the channels are kept in the channels, in their units. A model keeps
 * the state of the color being edited, so it belongs to one dialog and is not shared.
 *
 * <p>A model has either three fixable channels, one fixed in the vertical strip and the others being the axes of the
 * area, or none, and then it has no area.
 *
 * @author Pavel Castornii
 */
public interface ColorModel {

    /**
     * Returns the name of the model, by which a saved color finds it.
     *
     * @return the name
     */
    ColorModelName getName();

    @Unmodifiable List<ColorChannel> getChannels();

    /**
     * Returns the converter of the values of the channels to sRGB and back.
     *
     * @return the converter
     */
    ValueConverter getValueConverter();

    /**
     * Returns the indexes of the fixable channels in the order of the channels.
     *
     * @return a new array of three indexes, or an empty one if the model has no area
     */
    int[] getFixableChannels();

    /**
     * Returns the current values of the channels.
     *
     * @return a new array of the values, in the order of the channels
     */
    double[] getValues();

    /**
     * Sets the values of the channels.
     *
     * @param values the values of all the channels, clamped to their ranges; the array is not kept
     * @throws IllegalArgumentException if the number of the values differs from the number of the channels
     */
    void setValues(double[] values);

    /**
     * Returns the color of the current values of the channels in sRGB, clipped to it.
     *
     * @return the values in sRGB
     */
    SRgb getSrgb();

    /**
     * Sets the values of the channels from the color in sRGB. The current values keep the values the color does
     * not define, such as the hue of a gray.
     *
     * @param rgb the values in sRGB, clamped to sRGB
     */
    void setSrgb(SRgb rgb);
}
