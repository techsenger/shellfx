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

import com.techsenger.shellfx.core.dialog.DialogConfig;
import com.techsenger.shellfx.material.color.ColorModelName;
import java.io.Serial;
import java.util.HashMap;
import java.util.Map;

/**
 * The config of the color chooser dialog: the size of the window, the model the user chose last and, for every model,
 * the index of the channel the user fixed in its vertical strip.
 *
 * @author Pavel Castornii
 */
public class ColorChooserDialogConfig extends DialogConfig {

    @Serial
    private static final long serialVersionUID = 1L;

    private ColorModelName model = DefaultColorModelName.RGB;

    private Map<ColorModelName, Integer> channelIndexesByModel = new HashMap<>();

    public ColorChooserDialogConfig() {
        setWidth(750);
    }

    public ColorModelName getModel() {
        return model;
    }

    public void setModel(ColorModelName model) {
        this.model = model;
    }

    /**
     * Returns the indexes of the channels that the user fixed in the vertical strip, by the name of the model; a model
     * without an index here fixes its first fixable channel.
     *
     * @return the indexes of the fixed channels, which the caller may change
     */
    public Map<ColorModelName, Integer> getChannelIndexesByModel() {
        return channelIndexesByModel;
    }

    public void setChannelIndexesByModel(Map<ColorModelName, Integer> channelIndexesByModel) {
        this.channelIndexesByModel = channelIndexesByModel;
    }
}
