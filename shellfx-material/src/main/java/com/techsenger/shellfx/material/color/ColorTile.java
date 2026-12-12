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

import com.techsenger.annotations.Nullable;
import javafx.css.PseudoClass;
import javafx.scene.layout.Region;
import javafx.scene.shape.Rectangle;

/**
 * A square sample of a palette color over a checkerboard, so that its opacity can be seen. It is framed, and the frame
 * is marked when the tile is selected.
 *
 * @author Pavel Castornii
 */
public final class ColorTile extends Region {

    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");

    private static final double DEFAULT_SIZE = 20;

    private final Rectangle checkerboard = new Rectangle();

    private final Rectangle sample = new Rectangle();

    private @Nullable PaletteColor color;

    public ColorTile() {
        getStylesheets().add(ColorTile.class.getResource("color-tile.css").toExternalForm());
        getStyleClass().add("color-tile");
        checkerboard.setFill(Checkerboard.createPattern());
        for (var rectangle : new Rectangle[] {checkerboard, sample}) {
            rectangle.setManaged(false);
            rectangle.setMouseTransparent(true);
        }
        getChildren().addAll(checkerboard, sample);
    }

    @Override
    protected void layoutChildren() {
        var x = snappedLeftInset();
        var y = snappedTopInset();
        var width = Math.max(0, getWidth() - x - snappedRightInset());
        var height = Math.max(0, getHeight() - y - snappedBottomInset());
        for (var rectangle : new Rectangle[] {checkerboard, sample}) {
            rectangle.relocate(x, y);
            rectangle.setWidth(width);
            rectangle.setHeight(height);
        }
    }

    @Override
    protected double computePrefWidth(double height) {
        return snappedLeftInset() + DEFAULT_SIZE + snappedRightInset();
    }

    @Override
    protected double computePrefHeight(double width) {
        return snappedTopInset() + DEFAULT_SIZE + snappedBottomInset();
    }

    public @Nullable PaletteColor getColor() {
        return color;
    }

    /**
     * Shows the given color, or only the checkerboard if it is {@code null}.
     */
    public void setColor(@Nullable PaletteColor color) {
        this.color = color;
        sample.setFill(color == null ? null : color.toColor());
    }

    public void setSelected(boolean selected) {
        pseudoClassStateChanged(SELECTED, selected);
    }
}
