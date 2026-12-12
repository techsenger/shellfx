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

import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;

/**
 * Creates the checkerboard pattern that is painted under a translucent color, so that its opacity can be seen.
 *
 * @author Pavel Castornii
 */
public final class Checkerboard {

    /**
     * The side of one cell of the board.
     */
    public static final int CELL_SIZE = 6;

    private static final Color LIGHT_COLOR = Color.web("#ffffff");

    private static final Color DARK_COLOR = Color.web("#cccccc");

    public static ImagePattern createPattern() {
        var size = CELL_SIZE * 2;
        var image = new WritableImage(size, size);
        var writer = image.getPixelWriter();
        for (var y = 0; y < size; y++) {
            for (var x = 0; x < size; x++) {
                var light = (x / CELL_SIZE + y / CELL_SIZE) % 2 == 0;
                writer.setColor(x, y, light ? LIGHT_COLOR : DARK_COLOR);
            }
        }
        return new ImagePattern(image, 0, 0, size, size, false);
    }

    private Checkerboard() {
        // empty
    }
}
