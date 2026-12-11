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
 * Lays out the area on the left and the form on the right. When the width is not enough, the form is narrowed first,
 * and only when it has reached its minimum width, the area is narrowed; extra width goes to the form.
 *
 * @author Pavel Castornii
 */
final class ColorChooserPane extends Region {

    private final Region area;

    private final Region form;

    ColorChooserPane(Region area, Region form) {
        this.area = area;
        this.form = form;
        getChildren().addAll(area, form);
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
        var gap = Spacing.getHorizontal();
        var areaPrefWidth = snapSizeX(area.prefWidth(height));
        var formWidth = snapSizeX(Math.max(form.minWidth(height), width - gap - areaPrefWidth));
        var areaWidth = Math.max(0, width - gap - formWidth);
        area.resizeRelocate(left, top, areaWidth, height);
        form.resizeRelocate(left + areaWidth + gap, top, formWidth, height);
    }

    @Override
    protected double computePrefWidth(double height) {
        var contentHeight = height < 0 ? -1 : height - snappedTopInset() - snappedBottomInset();
        return snappedLeftInset() + snapSizeX(area.prefWidth(contentHeight)) + Spacing.getHorizontal()
                + snapSizeX(form.prefWidth(contentHeight)) + snappedRightInset();
    }

    @Override
    protected double computePrefHeight(double width) {
        return snappedTopInset() + Math.max(snapSizeY(area.prefHeight(-1)), snapSizeY(form.prefHeight(-1)))
                + snappedBottomInset();
    }

    @Override
    protected double computeMinWidth(double height) {
        var contentHeight = height < 0 ? -1 : height - snappedTopInset() - snappedBottomInset();
        return snappedLeftInset() + snapSizeX(area.minWidth(contentHeight)) + Spacing.getHorizontal()
                + snapSizeX(form.minWidth(contentHeight)) + snappedRightInset();
    }

    @Override
    protected double computeMinHeight(double width) {
        return snappedTopInset() + Math.max(snapSizeY(area.minHeight(-1)), snapSizeY(form.minHeight(-1)))
                + snappedBottomInset();
    }
}
