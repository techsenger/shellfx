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
import java.util.function.DoubleFunction;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Orientation;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * The strip where the user chooses the value of one channel by clicking or dragging. The strip shows the colors of
 * all its values; the value is within the range of the strip, from 0 to 1 by default, and grows from the left or from
 * the bottom. The value is a property, so the strip is bound to the value of a channel.
 *
 * @author Pavel Castornii
 */
final class ColorSlider extends Region {

    private static final int IMAGE_LENGTH = 128;

    private static final double LENGTH = 220;

    private static final double MIN_LENGTH = 80;

    /**
     * The thickness inside the border: two cells of the checkerboard, so that the board under the colors is even.
     */
    private static final double THICKNESS = 2 * Checkerboard.CELL_SIZE;

    private static final double THUMB_SIZE = 6;

    private static final double THUMB_OVERHANG = 2;

    private final Orientation orientation;

    private final WritableImage image;

    private final ImageView imageView;

    private final @Nullable Rectangle checkerboard;

    private final Region thumb = new Region();

    private final DoubleProperty value = new SimpleDoubleProperty();

    private double minimum;

    private double maximum = 1;

    /**
     * Creates the strip.
     *
     * @param orientation the orientation of the strip
     * @param checkered whether a checkerboard is shown under the colors, for the colors that are not opaque
     */
    ColorSlider(Orientation orientation, boolean checkered) {
        this.orientation = orientation;
        if (orientation == Orientation.HORIZONTAL) {
            image = new WritableImage(IMAGE_LENGTH, 1);
        } else {
            image = new WritableImage(1, IMAGE_LENGTH);
        }
        imageView = new ImageView(image);
        imageView.setSmooth(true);
        imageView.setPreserveRatio(false);
        imageView.setManaged(false);
        if (checkered) {
            checkerboard = new Rectangle();
            checkerboard.setFill(Checkerboard.createPattern());
            checkerboard.setManaged(false);
            getChildren().add(checkerboard);
        } else {
            checkerboard = null;
        }
        thumb.getStyleClass().add("thumb");
        thumb.setManaged(false);
        thumb.setMouseTransparent(true);
        getChildren().addAll(imageView, thumb);
        getStyleClass().addAll("color-slider", orientation == Orientation.HORIZONTAL ? "horizontal" : "vertical");
        addEventHandler(MouseEvent.MOUSE_PRESSED, this::onMouse);
        addEventHandler(MouseEvent.MOUSE_DRAGGED, this::onMouse);
        value.addListener((ov, oldV, newV) -> requestLayout());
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
        if (checkerboard != null) {
            checkerboard.setWidth(width);
            checkerboard.setHeight(height);
            checkerboard.relocate(left, top);
        }
        var position = ColorConversions.clamp((value.get() - minimum) / (maximum - minimum));
        if (orientation == Orientation.HORIZONTAL) {
            var x = left + position * width - THUMB_SIZE / 2;
            thumb.resizeRelocate(snapPositionX(x), -THUMB_OVERHANG, THUMB_SIZE, getHeight() + 2 * THUMB_OVERHANG);
        } else {
            var y = top + (1 - position) * height - THUMB_SIZE / 2;
            thumb.resizeRelocate(-THUMB_OVERHANG, snapPositionY(y), getWidth() + 2 * THUMB_OVERHANG, THUMB_SIZE);
        }
    }

    @Override
    protected double computePrefWidth(double height) {
        return orientation == Orientation.HORIZONTAL ? LENGTH : getThicknessX();
    }

    @Override
    protected double computePrefHeight(double width) {
        return orientation == Orientation.HORIZONTAL ? getThicknessY() : LENGTH;
    }

    @Override
    protected double computeMinWidth(double height) {
        return orientation == Orientation.HORIZONTAL ? MIN_LENGTH : getThicknessX();
    }

    @Override
    protected double computeMinHeight(double width) {
        return orientation == Orientation.HORIZONTAL ? getThicknessY() : MIN_LENGTH;
    }

    @Override
    protected double computeMaxWidth(double height) {
        return orientation == Orientation.HORIZONTAL ? Double.MAX_VALUE : getThicknessX();
    }

    @Override
    protected double computeMaxHeight(double width) {
        return orientation == Orientation.HORIZONTAL ? getThicknessY() : Double.MAX_VALUE;
    }

    /**
     * Returns the value, which the user changes with the mouse and which moves the thumb when it is changed.
     */
    DoubleProperty valueProperty() {
        return value;
    }

    /**
     * Sets the range of the values of the strip.
     */
    void setRange(double minimum, double maximum) {
        this.minimum = minimum;
        this.maximum = maximum;
        requestLayout();
    }

    /**
     * Repaints the strip; every point gets the color of its value within the range.
     */
    void paint(DoubleFunction<Color> painter) {
        var writer = image.getPixelWriter();
        var last = IMAGE_LENGTH - 1;
        for (var i = 0; i < IMAGE_LENGTH; i++) {
            if (orientation == Orientation.HORIZONTAL) {
                writer.setColor(i, 0, painter.apply(toValue((double) i / last)));
            } else {
                writer.setColor(0, i, painter.apply(toValue(1 - (double) i / last)));
            }
        }
    }

    /**
     * Returns the width of a vertical slider, the border included.
     */
    private double getThicknessX() {
        return snappedLeftInset() + THICKNESS + snappedRightInset();
    }

    /**
     * Returns the height of a horizontal slider, the border included.
     */
    private double getThicknessY() {
        return snappedTopInset() + THICKNESS + snappedBottomInset();
    }

    private double toValue(double position) {
        return minimum + position * (maximum - minimum);
    }

    private void onMouse(MouseEvent event) {
        var left = snappedLeftInset();
        var top = snappedTopInset();
        var width = getWidth() - left - snappedRightInset();
        var height = getHeight() - top - snappedBottomInset();
        if (width <= 0 || height <= 0) {
            return;
        }
        double position;
        if (orientation == Orientation.HORIZONTAL) {
            position = ColorConversions.clamp((event.getX() - left) / width);
        } else {
            position = ColorConversions.clamp(1 - (event.getY() - top) / height);
        }
        value.set(toValue(position));
        event.consume();
    }
}
