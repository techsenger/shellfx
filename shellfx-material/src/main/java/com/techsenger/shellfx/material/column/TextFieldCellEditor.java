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

package com.techsenger.shellfx.material.column;

import com.techsenger.shellfx.material.textfield.TextFieldUtils;
import com.techsenger.toolkit.fx.utils.NodeUtils;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.util.StringConverter;

/**
 * Edits the text of a column cell in a text field shown together with the graphic of the cell. It is shared by the
 * text field cells of the column views, which forward their editing and layout calls to it.
 *
 * @param <T> the type of the item of the cell
 * @author Pavel Castornii
 */
final class TextFieldCellEditor<T> {

    private final AbstractColumnCell<T> cell;

    private final StringConverter<T> converter;

    private HBox box;

    private TextField textField;

    /**
     * The graphic the cell shows to the left of the text when it is not edited.
     */
    private Node displayGraphic;

    TextFieldCellEditor(AbstractColumnCell<T> cell, StringConverter<T> converter) {
        this.cell = cell;
        this.converter = converter;
    }

    TextField getTextField() {
        return textField;
    }

    /**
     * Shows the text field in the cell. It is called after the cell has started editing.
     */
    void startEdit() {
        createBox();
        updateBox();
    }

    /**
     * Forgets the text field. It is called after the cell has stopped editing, before the cell updates its item.
     */
    void stopEdit() {
        this.box = null;
        this.textField = null;
        this.displayGraphic = null;
    }

    /**
     * Updates the cell for its item. It is called after the cell has updated its item.
     */
    void updateItem() {
        if (cell.isEmpty()) {
            cell.setGraphic(null);
            cell.setText(null);
        } else {
            if (cell.isEditing()) {
                if (this.box == null) {
                    createBox();
                }
                updateBox();
            }
        }
    }

    /**
     * Aligns the text of the text field with the text of the cell. It is called after the cell is laid out.
     */
    void layoutChildren() {
        if (cell.isEditing() && this.textField != null) {
            TextFieldUtils.alignWithCellText(cell, this.displayGraphic, this.textField);
        }
    }

    private void createBox() {
        this.box = new HBox();
        this.box.getStyleClass().add("box");
        // the same gap as between the graphic and the text, so the text does not move when the editing starts
        this.box.setSpacing(cell.getGraphicTextGap());
        // the cell lays the box out in its content area (the cell without its padding); the preferred width keeps
        // the preferred width of the cell unchanged while it is edited
        this.box.setPrefWidth(cell.getWidth() - cell.snappedLeftInset() - cell.snappedRightInset());
        this.textField = new TextField();
        HBox.setHgrow(textField, Priority.ALWAYS);
        this.textField.setMaxHeight(Double.MAX_VALUE);
        if (this.converter != null) {
            textField.setText(this.converter.toString(cell.getItem()));
        } else {
            textField.setText(cell.getText());
        }
        textField.selectAll();
        NodeUtils.requestFocus(textField);
        textField.setOnKeyPressed((KeyEvent event) -> {
            if (event.getCode() == KeyCode.ENTER) {
                cell.commitEdit(this.converter.fromString(textField.getText()));
                event.consume();
                NodeUtils.requestFocus(cell);
            } else if (event.getCode() == KeyCode.ESCAPE) {
                cell.cancelEdit();
                event.consume();
                NodeUtils.requestFocus(cell);
            }
        });
        textField.focusedProperty().addListener((ov, oldV, newV) -> {
            if (!newV && oldV && cell.isEditing()) {
                cell.cancelEdit();
            }
        });
    }

    private void updateBox() {
        cell.setText(null);
        this.box.getChildren().clear();
        var graphic = cell.getGraphic();
        this.displayGraphic = graphic;
        cell.setGraphic(null); //otherwise it is not possible to reuse graphic
        if (graphic != null) {
            this.box.getChildren().add(graphic);
        }
        this.box.getChildren().add(this.textField);
        cell.setGraphic(this.box);
    }
}
