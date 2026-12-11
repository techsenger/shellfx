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

import java.io.Serial;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Objects;
import javafx.scene.paint.Color;

/**
 * An immutable serializable color of the color chooser: the name of a color model, the values of its channels and the
 * opacity. The values are kept as given, so a color of a model that lies outside of sRGB keeps its values. The
 * color does not keep the model itself, so it is read back by a class loader that knows the class of the name.
 *
 * @author Pavel Castornii
 */
public final class ChooserColor implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Creates the chooser color of a JavaFX color in the given model.
     *
     * @param color the color
     * @param model the model whose values the color gets
     * @return the chooser color
     */
    public static ChooserColor of(Color color, ColorModel model) {
        var srgb = new SRgb(color.getRed(), color.getGreen(), color.getBlue());
        return new ChooserColor(model.getName(), model.getValueConverter().fromRgb(srgb, null), color.getOpacity());
    }

    /**
     * Creates the chooser color of the current values of the channels of a model, the values being copied.
     *
     * @param model the model
     * @param alpha the opacity, from 0 to 1
     * @return the chooser color
     */
    public static ChooserColor of(ColorModel model, double alpha) {
        return new ChooserColor(model.getName(), model.getValues(), alpha);
    }

    private final ColorModelName modelName;

    private final double[] values;

    private final double alpha;

    private ChooserColor(ColorModelName modelName, double[] values, double alpha) {
        this.modelName = Objects.requireNonNull(modelName);
        this.values = values;
        this.alpha = alpha;
    }

    public ColorModelName getModelName() {
        return modelName;
    }

    /**
     * Returns the values of the channels of the model, in the units of the channels.
     *
     * @return a new array of the values
     */
    public double[] getValues() {
        return values.clone();
    }

    /**
     * Returns the opacity of the color, from 0 (transparent) to 1 (opaque); it does not depend on the model.
     *
     * @return the opacity
     */
    public double getAlpha() {
        return alpha;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ChooserColor other)) {
            return false;
        }
        return modelName.equals(other.modelName) && Double.compare(alpha, other.alpha) == 0
                && Arrays.equals(values, other.values);
    }

    @Override
    public int hashCode() {
        return Objects.hash(modelName, Arrays.hashCode(values), alpha);
    }

    @Override
    public String toString() {
        return "ChooserColor{" + "model=" + modelName.getText() + ", values=" + Arrays.toString(values) + ", alpha="
                + alpha + '}';
    }
}
