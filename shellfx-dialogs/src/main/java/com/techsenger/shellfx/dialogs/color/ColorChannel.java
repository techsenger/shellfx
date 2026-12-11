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

import java.util.Locale;
import java.util.Objects;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleWrapper;

/**
 * A channel of a color model with its range, the way the user sees its value and the current value. A fixable channel
 * can be fixed in the vertical strip, the two other fixable channels then being the axes of the area. A channel
 * belongs to one model, and a model to one dialog, as the value is the state of the color being edited.
 *
 * @author Pavel Castornii
 */
public final class ColorChannel {

    private final String name;

    private final double minimum;

    private final double maximum;

    private final int decimals;

    private final String unit;

    private final boolean fixable;

    private final ReadOnlyDoubleWrapper value;

    /**
     * Creates the channel, whose value is the minimum.
     *
     * @param name the short name of the channel, for example {@code R} or {@code H}
     * @param minimum the smallest value of the channel
     * @param maximum the largest value of the channel
     * @param decimals the number of the decimal places of the value the user sees
     * @param unit the text after the value the user sees, for example {@code %}, or an empty text
     * @param fixable whether the channel can be fixed in the vertical strip
     * @throws IllegalArgumentException if the range is empty or the number of the decimal places is negative
     */
    public ColorChannel(String name, double minimum, double maximum, int decimals, String unit, boolean fixable) {
        this.name = Objects.requireNonNull(name);
        this.unit = Objects.requireNonNull(unit);
        if (!(maximum > minimum)) {
            throw new IllegalArgumentException("The maximum of " + name + " must be greater than the minimum");
        }
        if (decimals < 0) {
            throw new IllegalArgumentException("The decimals of " + name + " can't be negative");
        }
        this.minimum = minimum;
        this.maximum = maximum;
        this.decimals = decimals;
        this.fixable = fixable;
        this.value = new ReadOnlyDoubleWrapper(minimum);
    }

    public String name() {
        return name;
    }

    public double minimum() {
        return minimum;
    }

    public double maximum() {
        return maximum;
    }

    public int decimals() {
        return decimals;
    }

    public String unit() {
        return unit;
    }

    public boolean fixable() {
        return fixable;
    }

    public double getValue() {
        return value.get();
    }

    /**
     * Returns the value of the channel, which only the model of the channel changes, with {@code setValues} or
     * {@code setSrgb}.
     *
     * @return the read-only property of the value
     */
    public ReadOnlyDoubleProperty valueProperty() {
        return value.getReadOnlyProperty();
    }

    /**
     * Returns the text of a value as the user sees it, with the unit.
     *
     * @param value the value of the channel
     * @return the text of the value
     */
    public String format(double value) {
        return formatNumber(value) + unit;
    }

    /**
     * Returns the text of a value without the unit, rounded to the decimal places of the channel.
     *
     * @param value the value of the channel
     * @return the text of the number
     */
    public String formatNumber(double value) {
        return String.format(Locale.ROOT, "%." + decimals + "f", value);
    }

    /**
     * Parses a value typed by the user, with or without the unit.
     *
     * @param text the typed text
     * @return the value, clamped to the range of the channel
     * @throws NumberFormatException if the text is not a number
     */
    public double parse(String text) {
        var value = text.trim();
        if (!unit.isEmpty() && value.endsWith(unit)) {
            value = value.substring(0, value.length() - unit.length()).trim();
        }
        return clamp(Double.parseDouble(value));
    }

    /**
     * Returns the value clamped to the range of the channel.
     *
     * @param value the value
     * @return the clamped value
     */
    public double clamp(double value) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    /**
     * Sets the value of the channel.
     *
     * @param value the value, clamped to the range of the channel
     */
    void setValue(double value) {
        this.value.set(clamp(value));
    }

    /**
     * Returns the property that the value is written to; the controls bound to the value write it directly, and
     * direct invocation by user code results in undefined behavior.
     */
    ReadOnlyDoubleWrapper valueWrapper() {
        return value;
    }
}
