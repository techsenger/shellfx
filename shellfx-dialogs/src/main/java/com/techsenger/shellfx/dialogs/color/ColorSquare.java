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
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * The area where the user chooses the values of two channels at once by clicking or dragging. The horizontal axis is
 * the first channel and the vertical axis, from the bottom up, is the second one; the values are within the ranges of
 * the channels.
 *
 * @author Pavel Castornii
 */
final class ColorSquare extends Region {

    /**
     * Gives the color of a point of the area.
     */
    @FunctionalInterface
    interface Painter {

        Color getColor(double x, double y);
    }

    /**
     * Receives the values the user has chosen.
     */
    @FunctionalInterface
    interface ValueHandler {

        void handle(double x, double y);
    }

    private static final int IMAGE_SIZE = 128;

    private static final double PREF_SIZE = 220;

    private static final double MIN_SIZE = 120;

    private static final double THUMB_RADIUS = 6;

    private final WritableImage image = new WritableImage(IMAGE_SIZE, IMAGE_SIZE);

    private final ImageView imageView = new ImageView(image);

    private final Circle thumb = new Circle(THUMB_RADIUS);

    private double xMinimum;

    private double xMaximum = 1;

    private double yMinimum;

    private double yMaximum = 1;

    private double xValue;

    private double yValue;

    private @Nullable ValueHandler onValueChanged;

    ColorSquare() {
        getStyleClass().add("color-square");
        imageView.setSmooth(true);
        imageView.setPreserveRatio(false);
        imageView.setManaged(false);
        thumb.setManaged(false);
        thumb.setFill(Color.TRANSPARENT);
        thumb.setStroke(Color.WHITE);
        thumb.setStrokeWidth(2);
        thumb.setEffect(new DropShadow(2, Color.BLACK));
        thumb.setMouseTransparent(true);
        getChildren().addAll(imageView, thumb);
        addEventHandler(MouseEvent.MOUSE_PRESSED, this::onMouse);
        addEventHandler(MouseEvent.MOUSE_DRAGGED, this::onMouse);
    }

    @Override
    protected void layoutChildren() {
        var left = snappedLeftInset();
        var top = snappedTopInset();
        var width = getWidth() - left - snappedRightInset();
        var height = getHeight() - top - snappedBottomInset();
        imageView.setFitWidth(width);
        imageView.setFitHeight(height);
        imageView.relocate(left, top);
        var xPosition = ColorConversions.clamp((xValue - xMinimum) / (xMaximum - xMinimum));
        var yPosition = ColorConversions.clamp((yValue - yMinimum) / (yMaximum - yMinimum));
        thumb.setCenterX(left + xPosition * width);
        thumb.setCenterY(top + (1 - yPosition) * height);
    }

    @Override
    protected double computePrefWidth(double height) {
        return PREF_SIZE;
    }

    @Override
    protected double computePrefHeight(double width) {
        return PREF_SIZE;
    }

    @Override
    protected double computeMinWidth(double height) {
        return MIN_SIZE;
    }

    @Override
    protected double computeMinHeight(double width) {
        return MIN_SIZE;
    }

    /**
     * Sets the ranges of the values of the horizontal and the vertical axes.
     */
    void setRanges(double xMinimum, double xMaximum, double yMinimum, double yMaximum) {
        this.xMinimum = xMinimum;
        this.xMaximum = xMaximum;
        this.yMinimum = yMinimum;
        this.yMaximum = yMaximum;
        requestLayout();
    }

    /**
     * Repaints the area; every point gets the color of its values within the ranges.
     */
    void paint(Painter painter) {
        var writer = image.getPixelWriter();
        var last = IMAGE_SIZE - 1;
        for (var row = 0; row < IMAGE_SIZE; row++) {
            var y = yMinimum + (1 - (double) row / last) * (yMaximum - yMinimum);
            for (var column = 0; column < IMAGE_SIZE; column++) {
                var x = xMinimum + (double) column / last * (xMaximum - xMinimum);
                writer.setColor(column, row, painter.getColor(x, y));
            }
        }
    }

    /**
     * Moves the thumb to the given values without notifying the handler.
     */
    void setValues(double x, double y) {
        this.xValue = x;
        this.yValue = y;
        requestLayout();
    }

    void setOnValueChanged(@Nullable ValueHandler handler) {
        this.onValueChanged = handler;
    }

    private void onMouse(MouseEvent event) {
        var left = snappedLeftInset();
        var top = snappedTopInset();
        var width = getWidth() - left - snappedRightInset();
        var height = getHeight() - top - snappedBottomInset();
        if (width <= 0 || height <= 0 || onValueChanged == null) {
            return;
        }
        var x = ColorConversions.clamp((event.getX() - left) / width);
        var y = ColorConversions.clamp(1 - (event.getY() - top) / height);
        onValueChanged.handle(xMinimum + x * (xMaximum - xMinimum), yMinimum + y * (yMaximum - yMinimum));
        event.consume();
    }
}
