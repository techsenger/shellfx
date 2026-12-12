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
import com.techsenger.shellfx.core.dialog.DialogPort;
import com.techsenger.shellfx.material.RequestSetter;
import com.techsenger.shellfx.material.color.ModelColor;
import java.util.List;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.scene.paint.Color;

/**
 * Provides full access to the component's client API.
 *
 * @author Pavel Castornii
 */
public interface ColorChooserDialogPort extends DialogPort {

    /**
     * Returns the current color as the state of the dialog: the name of the current model, the values of its channels
     * and the opacity, which can be saved and applied with {@code setColor}.
     *
     * @return the current color
     */
    ModelColor getColor();

    /**
     * Requests to make the values of the color the values of the channels of the model of its name, which becomes the
     * current one.
     *
     * <p>This is a request: a color of a model the dialog does not have is ignored; observe
     * {@link #colorProperty()} for the color that is actually shown.
     *
     * @param color the color
     */
    @RequestSetter
    void setColor(ModelColor color);

    ReadOnlyObjectProperty<ModelColor> colorProperty();

    /**
     * Returns the color given in the params, which is shown next to the current color for comparison.
     *
     * @return the old color
     */
    Color getOldColor();

    /**
     * Returns the color models the user can pick, in the order of the params.
     *
     * @return the models
     */
    @Unmodifiable List<ColorModel> getModels();

    /**
     * Returns the model the user edits the color in, which is the model of the current color.
     *
     * @return the current model
     */
    ColorModel getModel();

    /**
     * Requests to show the current color in another model, whose channels get the values of the color; the color
     * itself does not change.
     *
     * <p>This is a request: a model that is not one of the models of the dialog is ignored; observe
     * {@link #modelProperty()} for the model that is actually shown.
     *
     * @param model the model
     */
    @RequestSetter
    void setModel(ColorModel model);

    ReadOnlyObjectProperty<ColorModel> modelProperty();
}
