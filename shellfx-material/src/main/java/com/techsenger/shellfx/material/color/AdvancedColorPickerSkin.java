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
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.skin.ComboBoxBaseSkin;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;

/**
 * The skin of the advanced color picker: the sample of the value with its text and the arrow.
 *
 * @author Pavel Castornii
 */
final class AdvancedColorPickerSkin extends ComboBoxBaseSkin<PaletteColor> {

    /**
     * The label of the text of a color, whose width does not depend on the text, as in the color picker of JavaFX: it
     * is measured on a sample of the longest text, #RRGGBBAA.
     */
    private static final class HexLabel extends Label {

        private static final String SAMPLE = "#00000000";

        @Override
        protected double computeMinWidth(double height) {
            return computePrefWidth(height);
        }

        @Override
        protected double computePrefWidth(double height) {
            var text = getText();
            setText(SAMPLE);
            var width = super.computePrefWidth(height);
            setText(text);
            return width;
        }
    }

    private final ColorTile tile = new ColorTile();

    private final Label label = new HexLabel();

    private final HBox box = new HBox(tile, label);

    private final EventHandler<MouseEvent> mousePressedHandler = (e) -> {
        if (e.getButton() == MouseButton.PRIMARY) {
            getSkinnable().requestFocus();
            fireAction();
            e.consume();
        }
    };

    private final EventHandler<KeyEvent> keyPressedHandler = (e) -> {
        if (e.getCode() == KeyCode.SPACE || e.getCode() == KeyCode.ENTER) {
            fireAction();
            e.consume();
        }
    };

    AdvancedColorPickerSkin(AdvancedColorPicker picker) {
        super(picker);
        box.getStyleClass().add("box");
        tile.getStyleClass().add("tile");
        updateValue(picker.getValue());
        picker.valueProperty().addListener((ov, oldV, newV) -> updateValue(newV));
        picker.addEventHandler(MouseEvent.MOUSE_PRESSED, mousePressedHandler);
        picker.addEventHandler(KeyEvent.KEY_PRESSED, keyPressedHandler);
    }

    @Override
    public Node getDisplayNode() {
        return box;
    }

    @Override
    public void show() {
        // the control has no popup of its own
    }

    @Override
    public void hide() {
        // the control has no popup of its own
    }

    @Override
    public void dispose() {
        var picker = getSkinnable();
        picker.removeEventHandler(MouseEvent.MOUSE_PRESSED, mousePressedHandler);
        picker.removeEventHandler(KeyEvent.KEY_PRESSED, keyPressedHandler);
        super.dispose();
    }

    private void updateValue(@Nullable PaletteColor color) {
        tile.setColor(color);
        label.setText(color == null ? "" : color.toRgbaHex());
    }

    private void fireAction() {
        getSkinnable().fireEvent(new ActionEvent());
    }
}
