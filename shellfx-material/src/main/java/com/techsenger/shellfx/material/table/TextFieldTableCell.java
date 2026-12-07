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

package com.techsenger.shellfx.material.table;

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.material.textfield.TextFieldUtils;
import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.control.TableCell;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.util.StringConverter;

/**
 * A {@link TableCell} that edits its value in place with a {@link TextField}, converting to/from the cell's
 * value type via a {@link StringConverter}. Unlike JavaFX's own built-in {@code TextFieldTableCell}, the edit
 * graphic and non-editing display are both overridable hooks ({@link #buildEditGraphic()},
 * {@link #updateDisplay()}), so a subclass can add icons or other nodes alongside the text field/text.
 *
 * @param <S> the row type of the {@code TableView} this cell belongs to
 * @param <T> the cell's value type
 * @author Pavel Castornii
 */
public class TextFieldTableCell<S, T> extends TableCell<S, T> {

    private static final PseudoClass EDITING = PseudoClass.getPseudoClass("editing");

    private final StringConverter<T> converter;

    private TextField textField;

    /**
     * The graphic the cell shows to the left of the text when it is not edited.
     */
    private @Nullable Node displayGraphic;

    /**
     * Creates a cell that converts its value to/from text via {@code converter}.
     *
     * @param converter the converter used to display and parse the cell's value
     */
    public TextFieldTableCell(StringConverter<T> converter) {
        this.converter = converter;
        getStyleClass().add("text-field-table-cell");
    }

    /**
     * Enters editing mode: lazily creates the text field (committing on Enter, cancelling on Escape), seeds it
     * with the current value, and shows {@link #buildEditGraphic()} in place of the plain display.
     */
    @Override
    public void startEdit() {
        super.startEdit();
        // the table may refuse to start the editing: then the cell must not look as if it were edited
        if (!isEditing() || getItem() == null) {
            return;
        }
        if (textField == null) {
            textField = new TextField();
            textField.setOnAction(e -> commitEdit(converter.fromString(textField.getText())));
            textField.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ESCAPE) {
                    cancelEdit();
                }
            });
        }
        textField.setText(converter.toString(getItem()));
        HBox.setHgrow(textField, Priority.ALWAYS);
        this.displayGraphic = getGraphic();
        setGraphic(buildEditGraphic());
        setText(null);
        textField.selectAll();
        textField.requestFocus();
        updateEditing(true);
    }

    /**
     * Cancels editing without committing, restoring the plain (non-editing) display.
     */
    @Override
    public void cancelEdit() {
        super.cancelEdit();
        updateEditing(false);
        this.textField = null;
        this.displayGraphic = null;
        updateDisplay();
    }

    /**
     * Commits {@code t} as the cell's new value and restores the plain (non-editing) display.
     */
    @Override
    public void commitEdit(T t) {
        super.commitEdit(t);
        updateEditing(false);
        this.textField = null;
        this.displayGraphic = null;
        updateDisplay();
    }

    /**
     * Updates the cell for {@code item}, clearing text/graphic when empty and otherwise delegating to
     * {@link #updateDisplay()}.
     */
    @Override
    public void updateItem(T item, boolean empty) {
        super.updateItem(item, empty);
        if (item == null || empty) {
            setText(null);
            setGraphic(null);
        } else {
            updateDisplay();
        }
    }

    /**
     * Returns the text field currently in use for editing, or {@code null} when not currently editing.
     *
     * @return the active text field, or {@code null}
     */
    protected @Nullable TextField getTextField() {
        return textField;
    }

    /**
     * Returns the converter used to display and parse the cell's value.
     *
     * @return the string converter
     */
    protected StringConverter<T> getConverter() {
        return converter;
    }

    /**
     * Returns the graphic to display during editing. The text field is
     * included by default. Override to add icons or other nodes alongside it.
     */
    protected Node buildEditGraphic() {
        return textField;
    }

    /**
     * Updates text and graphic in non-editing state. Override to customize display.
     */
    protected void updateDisplay() {
        setText(converter.toString(getItem()));
        setGraphic(null);
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        if (isEditing() && this.textField != null) {
            TextFieldUtils.alignWithCellText(this, this.displayGraphic, this.textField);
        }
    }

    /**
     * Marks both the cell and its row with the {@code editing} pseudo-class, so the row can be styled while one of
     * its values is edited (for example, without the selection color around the text field).
     */
    private void updateEditing(boolean editing) {
        pseudoClassStateChanged(EDITING, editing);
        var row = getTableRow();
        if (row != null) {
            row.pseudoClassStateChanged(EDITING, editing);
        }
    }
}
