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

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.material.color.Checkerboard;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.Image;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;

/**
 * A square that shows the pixels around one pixel of an image enlarged, with a grid and the central pixel framed. The
 * square is as close to the given width as whole cells allow: an odd number of them, so that the central pixel is in
 * the middle, each as large as a cell of the checkerboard. The square is in the middle of the given width.
 *
 * @author Pavel Castornii
 */
final class ColorMagnifier extends Region {

    private static final int CELL_SIZE = Checkerboard.CELL_SIZE;

    private static final int MIN_CELL_COUNT = 3;

    /**
     * The frame around the cells, styled by CSS.
     */
    private final Region frame = new Region();

    private final Canvas canvas = new Canvas();

    /**
     * The background where there is no pixel to show, the same as under the colors that are not opaque.
     */
    private final ImagePattern checkerboard = Checkerboard.createPattern();

    private @Nullable Image image;

    private int centerX;

    private int centerY;

    ColorMagnifier() {
        frame.getStyleClass().add("color-magnifier");
        frame.setManaged(false);
        canvas.setManaged(false);
        getChildren().addAll(frame, canvas);
        // the parent gives the width; the height follows it, so the square is as large as its place allows
        widthProperty().addListener((ov, oldV, newV) -> {
            var height = frame.snappedTopInset() + getCellCount(newV.doubleValue()) * CELL_SIZE
                    + frame.snappedBottomInset();
            setPrefHeight(height);
            setMinHeight(height);
        });
    }

    @Override
    protected void layoutChildren() {
        var side = getCellCount(getWidth()) * CELL_SIZE;
        var left = frame.snappedLeftInset();
        var top = frame.snappedTopInset();
        var frameWidth = left + side + frame.snappedRightInset();
        var x = snapPositionX((getWidth() - frameWidth) / 2);
        frame.resizeRelocate(x, 0, frameWidth, top + side + frame.snappedBottomInset());
        canvas.setWidth(side);
        canvas.setHeight(side);
        canvas.relocate(x + left, top);
        paint();
    }

    @Override
    protected double computePrefWidth(double height) {
        // the magnifier does not widen its place, it takes the width the other content gives
        return computeMinWidth(height);
    }

    @Override
    protected double computeMinWidth(double height) {
        return getFrameInsetsWidth() + MIN_CELL_COUNT * CELL_SIZE;
    }

    /**
     * Returns the frame around the cells, so that other content can be as wide as the square.
     */
    Region getFrame() {
        return frame;
    }

    /**
     * Shows the pixels around the given pixel of the image.
     */
    void show(Image image, int x, int y) {
        this.image = image;
        this.centerX = x;
        this.centerY = y;
        paint();
    }

    /**
     * Shows no pixels.
     */
    void clear() {
        this.image = null;
        paint();
    }

    /**
     * Returns the largest odd number of whole cells that fit into the given width with the frame.
     */
    private int getCellCount(double width) {
        var count = (int) Math.floor((width - getFrameInsetsWidth()) / CELL_SIZE);
        if (count % 2 == 0) {
            count--;
        }
        return Math.max(MIN_CELL_COUNT, count);
    }

    private double getFrameInsetsWidth() {
        return frame.snappedLeftInset() + frame.snappedRightInset();
    }

    private void paint() {
        var graphics = canvas.getGraphicsContext2D();
        var size = canvas.getWidth();
        graphics.setFill(checkerboard);
        graphics.fillRect(0, 0, size, size);
        if (image == null || size <= 0) {
            return;
        }
        var count = (int) Math.round(size / CELL_SIZE);
        var half = count / 2;
        var reader = image.getPixelReader();
        for (var row = 0; row < count; row++) {
            for (var column = 0; column < count; column++) {
                var x = centerX + column - half;
                var y = centerY + row - half;
                if (x >= 0 && y >= 0 && x < image.getWidth() && y < image.getHeight()) {
                    graphics.setFill(reader.getColor(x, y));
                    graphics.fillRect(column * CELL_SIZE, row * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                }
            }
        }
        graphics.setStroke(Color.gray(0.5, 0.3));
        graphics.setLineWidth(1);
        for (var i = 1; i < count; i++) {
            var position = i * CELL_SIZE + 0.5;
            graphics.strokeLine(position, 0, position, size);
            graphics.strokeLine(0, position, size, position);
        }
        var start = half * CELL_SIZE;
        graphics.setStroke(Color.BLACK);
        graphics.strokeRect(start - 0.5, start - 0.5, CELL_SIZE + 1, CELL_SIZE + 1);
        graphics.setStroke(Color.WHITE);
        graphics.strokeRect(start + 0.5, start + 0.5, CELL_SIZE - 1, CELL_SIZE - 1);
    }
}
