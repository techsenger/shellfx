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
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * The sample of a color over a checkerboard, so that its opacity can be seen. The sample takes as many whole cells of
 * the checkerboard as fit into the given size, framed, and is placed in that size by its alignment; it may fill the
 * whole width instead, so that its frame reaches the edges.
 *
 * @author Pavel Castornii
 */
final class ColorSwatch extends Region {

    private static final double PREF_WIDTH = 150;

    private static final double PREF_HEIGHT = 56;

    private static final int CELL_SIZE = Checkerboard.CELL_SIZE;

    /**
     * The frame around the cells, styled by CSS.
     */
    private final Region frame = new Region();

    private final Rectangle checkerboard = new Rectangle();

    private final Rectangle sample = new Rectangle();

    private Pos alignment = Pos.TOP_LEFT;

    private boolean fillWidth;

    ColorSwatch() {
        getStyleClass().add("color-swatch");
        frame.getStyleClass().add("swatch-frame");
        checkerboard.setFill(Checkerboard.createPattern());
        frame.setManaged(false);
        checkerboard.setManaged(false);
        sample.setManaged(false);
        getChildren().addAll(frame, checkerboard, sample);
    }

    @Override
    protected void layoutChildren() {
        var frameLeft = frame.snappedLeftInset();
        var frameTop = frame.snappedTopInset();
        var contentWidth = getWidth() - frameLeft - frame.snappedRightInset();
        var frameWidth = frameLeft + (fillWidth ? Math.max(0, contentWidth) : fitCells(contentWidth))
                + frame.snappedRightInset();
        var frameHeight = frameTop + fitCells(getHeight() - frameTop - frame.snappedBottomInset())
                + frame.snappedBottomInset();
        var x = snapPositionX(computeOffset(getWidth() - frameWidth, alignment.getHpos() == HPos.LEFT,
                alignment.getHpos() == HPos.RIGHT));
        var y = snapPositionY(computeOffset(getHeight() - frameHeight, alignment.getVpos() == VPos.TOP,
                alignment.getVpos() == VPos.BOTTOM));
        frame.resizeRelocate(x, y, frameWidth, frameHeight);
        for (var rectangle : new Rectangle[] {checkerboard, sample}) {
            rectangle.setWidth(frameWidth - frameLeft - frame.snappedRightInset());
            rectangle.setHeight(frameHeight - frameTop - frame.snappedBottomInset());
            rectangle.relocate(x + frameLeft, y + frameTop);
        }
    }

    @Override
    protected double computePrefWidth(double height) {
        return PREF_WIDTH;
    }

    @Override
    protected double computePrefHeight(double width) {
        return PREF_HEIGHT;
    }

    /**
     * Shows the given color, or only the checkerboard if it is {@code null}.
     */
    void setColor(@Nullable Color color) {
        sample.setFill(color);
    }

    /**
     * Sets where the framed cells are placed in the size of the swatch.
     */
    void setAlignment(Pos alignment) {
        this.alignment = alignment;
        requestLayout();
    }

    /**
     * Sets whether the frame takes the whole width, the last cell of the checkerboard being cut, or only whole cells.
     */
    void setFillWidth(boolean fillWidth) {
        this.fillWidth = fillWidth;
        requestLayout();
    }

    /**
     * Returns the largest size of whole cells that fits into the given size.
     */
    private double fitCells(double size) {
        return Math.max(0, Math.floor(size / CELL_SIZE)) * CELL_SIZE;
    }

    private double computeOffset(double free, boolean start, boolean end) {
        if (start) {
            return 0;
        }
        if (end) {
            return free;
        }
        return free / 2;
    }
}
