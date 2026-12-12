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

import com.techsenger.shellfx.material.color.ModelColor;
import com.techsenger.shellfx.material.color.PaletteColor;
import com.techsenger.shellfx.material.color.SRgb;
import java.util.List;
import javafx.scene.paint.Color;

/**
 * Converts the colors of the color chooser between a JavaFX color, the color of a model and the color of a palette.
 *
 * @author Pavel Castornii
 */
public final class ColorModelUtils {

    /**
     * Creates the color of a JavaFX color in the given model.
     *
     * @param color the color
     * @param model the model whose values the color gets
     * @return the color of the model
     */
    public static ModelColor toModelColor(Color color, ColorModel model) {
        var srgb = new SRgb(color.getRed(), color.getGreen(), color.getBlue());
        return ModelColor.of(model.getName(), model.getValueConverter().fromRgb(srgb, null), color.getOpacity());
    }

    /**
     * Creates the color of the current values of the channels of a model.
     *
     * @param model the model
     * @param alpha the opacity, from 0 to 1
     * @return the color of the model
     */
    public static ModelColor toModelColor(ColorModel model, double alpha) {
        return ModelColor.of(model.getName(), model.getValues(), alpha);
    }

    /**
     * Creates the palette color of a color of one of the given models.
     *
     * @param color the color
     * @param models the models, one of which has the name of the color
     * @return the palette color
     * @throws IllegalArgumentException if no model has the name of the color
     */
    public static PaletteColor toPaletteColor(ModelColor color, List<ColorModel> models) {
        for (var model : models) {
            if (model.getName().equals(color.getModelName())) {
                return new PaletteColor(color, model.getValueConverter().toRgb(color.getValues()));
            }
        }
        throw new IllegalArgumentException("No model " + color.getModelName().getText());
    }

    private ColorModelUtils() {
        // empty
    }
}
