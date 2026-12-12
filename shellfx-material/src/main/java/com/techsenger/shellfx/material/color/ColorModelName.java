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

import java.io.Serializable;

/**
 * The name of a color model, by which a saved color finds its model again. A client implements it with an enumeration
 * of its own models; the name is written together with the color, so the class of the enumeration must be available
 * to the class loader that reads it, and its constants must keep their names.
 *
 * @author Pavel Castornii
 */
public interface ColorModelName extends Serializable {

    /**
     * Returns the text of the name the user sees, for example {@code RGB}.
     *
     * @return the text of the name
     */
    String getText();
}
