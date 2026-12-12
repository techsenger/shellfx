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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The base class of the color models: a subclass gives the name, the channels and the converter of the values, and the
 * class keeps the channels, works with their values and converts them with the converter.
 *
 * @author Pavel Castornii
 */
public abstract class AbstractColorModel implements ColorModel {

    /**
     * The number of the fixable channels of a model that has an area: one channel is fixed in the vertical strip, and
     * the other two are the axes of the square area.
     */
    private static final int FIXABLE_CHANNEL_COUNT = 3;

    private final ColorModelName name;

    private final List<ColorChannel> channels;

    private final int[] fixableChannels;

    private final ValueConverter converter;

    /**
     * Creates the model.
     *
     * @param name the name of the model, by which a saved color finds it
     * @param channels the channels in the order they are shown
     * @param converter the converter of the values of the channels to sRGB and back
     * @throws IllegalArgumentException if there are no channels or the number of the fixable ones is neither 3 nor 0
     */
    protected AbstractColorModel(ColorModelName name, List<ColorChannel> channels, ValueConverter converter) {
        this.name = Objects.requireNonNull(name);
        this.converter = Objects.requireNonNull(converter);
        this.channels = List.copyOf(channels);
        if (this.channels.isEmpty()) {
            throw new IllegalArgumentException("The model " + name.getText() + " has no channels");
        }
        var fixable = new ArrayList<Integer>();
        for (var i = 0; i < this.channels.size(); i++) {
            if (this.channels.get(i).fixable()) {
                fixable.add(i);
            }
        }
        if (!fixable.isEmpty() && fixable.size() != FIXABLE_CHANNEL_COUNT) {
            throw new IllegalArgumentException("The model " + name.getText() + " must have " + FIXABLE_CHANNEL_COUNT
                    + " fixable channels or none");
        }
        this.fixableChannels = fixable.stream().mapToInt(Integer::intValue).toArray();
    }

    @Override
    public ColorModelName getName() {
        return name;
    }

    @Override
    public @Unmodifiable List<ColorChannel> getChannels() {
        return channels;
    }

    @Override
    public ValueConverter getValueConverter() {
        return converter;
    }

    @Override
    public int[] getFixableChannels() {
        return fixableChannels.clone();
    }

    @Override
    public double[] getValues() {
        var values = new double[channels.size()];
        for (var i = 0; i < values.length; i++) {
            values[i] = channels.get(i).getValue();
        }
        return values;
    }

    @Override
    public void setValues(double[] values) {
        if (values.length != channels.size()) {
            throw new IllegalArgumentException("The model " + name.getText() + " has " + channels.size()
                    + " channels, not " + values.length);
        }
        for (var i = 0; i < values.length; i++) {
            channels.get(i).setValue(values[i]);
        }
    }

    @Override
    public SRgb getSrgb() {
        return ColorConversions.clamp(converter.toRgb(getValues()));
    }

    @Override
    public void setSrgb(SRgb rgb) {
        setValues(converter.fromRgb(ColorConversions.clamp(rgb), getValues()));
    }
}
