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

import java.util.ArrayList;
import java.util.List;

/**
 * Creates the default color models of the color chooser. A model keeps the state of the color being edited, so every
 * dialog needs models of its own.
 *
 * @author Pavel Castornii
 */
public final class ColorModels {

    /**
     * Creates new default models in the order the chooser offers them: RGB, HSB, HSL, OKLCH and CMYK.
     *
     * @return a new modifiable list, to which a client can add its own models
     */
    public static List<ColorModel> createDefault() {
        return new ArrayList<>(List.of(new RgbColorModel(), new HsbColorModel(), new HslColorModel(),
                new OklchColorModel(), new CmykColorModel()));
    }

    private ColorModels() {
        // empty
    }
}
