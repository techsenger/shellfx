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

package com.techsenger.shellfx.material.color;

import java.io.Serial;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Objects;

/**
 * An immutable serializable color of a color model: the name of a color model, the values of its channels and the
 * opacity. The values are kept as given, so a color of a model that lies outside of sRGB keeps its values. The
 * color does not keep the model itself, so it is read back by a class loader that knows the class of the name.
 *
 * @author Pavel Castornii
 */
public final class ModelColor implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Creates a color of a color model.
     *
     * @param modelName the name of the model
     * @param values the values of the channels of the model, in the units of the channels; they are copied
     * @param alpha the opacity, from 0 to 1
     * @return the color
     */
    public static ModelColor of(ColorModelName modelName, double[] values, double alpha) {
        return new ModelColor(modelName, values.clone(), alpha);
    }

    private final ColorModelName modelName;

    private final double[] values;

    private final double alpha;

    private ModelColor(ColorModelName modelName, double[] values, double alpha) {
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
        if (!(obj instanceof ModelColor other)) {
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
        return "ModelColor{" + "model=" + modelName.getText() + ", values=" + Arrays.toString(values) + ", alpha="
                + alpha + '}';
    }
}
