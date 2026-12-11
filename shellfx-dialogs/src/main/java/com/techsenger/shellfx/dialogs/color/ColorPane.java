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

import com.techsenger.shellfx.material.style.Spacing;
import javafx.geometry.Orientation;
import javafx.scene.layout.Region;

/**
 * Lays out the area as a square, as large as the available space allows, with the vertical strip of the same height
 * on its right and a footer under both, as wide as the square and the strip together. The width depends on the
 * height, so in a row the pane takes just the width of the square and the strip.
 *
 * @author Pavel Castornii
 */
final class ColorPane extends Region {

    private static final double PREF_SIZE = 220;

    private static final double MIN_SIZE = 120;

    private final ColorSquare square;

    private final ColorSlider slider;

    private final Region footer;

    ColorPane(ColorSquare square, ColorSlider slider, Region footer) {
        this.square = square;
        this.slider = slider;
        this.footer = footer;
        getChildren().addAll(square, slider, footer);
    }

    @Override
    public Orientation getContentBias() {
        return Orientation.VERTICAL;
    }

    @Override
    protected void layoutChildren() {
        var left = snappedLeftInset();
        var top = snappedTopInset();
        var width = getWidth() - left - snappedRightInset();
        var height = getHeight() - top - snappedBottomInset();
        var side = snapSizeX(Math.max(0, Math.min(width - getSliderWidth(), height - getFooterHeight())));
        var sliderWidth = snapSizeX(slider.prefWidth(-1));
        square.resizeRelocate(left, top, side, side);
        slider.resizeRelocate(left + side + Spacing.getHorizontal(), top, sliderWidth, side);
        footer.resizeRelocate(left, top + side + Spacing.getVertical(), side + getSliderWidth(),
                snapSizeY(footer.prefHeight(-1)));
    }

    @Override
    protected double computePrefWidth(double height) {
        var side = PREF_SIZE;
        if (height >= 0) {
            side = Math.max(MIN_SIZE, height - snappedTopInset() - snappedBottomInset() - getFooterHeight());
        }
        return snappedLeftInset() + Math.max(side + getSliderWidth(), footer.minWidth(-1)) + snappedRightInset();
    }

    @Override
    protected double computePrefHeight(double width) {
        return snappedTopInset() + PREF_SIZE + getFooterHeight() + snappedBottomInset();
    }

    @Override
    protected double computeMinWidth(double height) {
        return snappedLeftInset() + Math.max(MIN_SIZE + getSliderWidth(), footer.minWidth(-1)) + snappedRightInset();
    }

    @Override
    protected double computeMinHeight(double width) {
        return snappedTopInset() + MIN_SIZE + getFooterHeight() + snappedBottomInset();
    }

    /**
     * Returns the height the footer takes under the square, the gap included.
     */
    private double getFooterHeight() {
        return snapSizeY(footer.prefHeight(-1)) + Spacing.getVertical();
    }

    /**
     * Returns the width the strip takes next to the square, the gap included.
     */
    private double getSliderWidth() {
        return snapSizeX(slider.prefWidth(-1)) + Spacing.getHorizontal();
    }
}
