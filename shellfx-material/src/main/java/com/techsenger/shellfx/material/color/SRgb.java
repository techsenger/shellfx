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

/**
 * The values of a color in sRGB, every channel from 0 to 1. They are not the channels of the RGB model, which are
 * from 0 to 255.
 *
 * @param red the red channel
 * @param green the green channel
 * @param blue the blue channel
 * @author Pavel Castornii
 */
public record SRgb(double red, double green, double blue) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
}
