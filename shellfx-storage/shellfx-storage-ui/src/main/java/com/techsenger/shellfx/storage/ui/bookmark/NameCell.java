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

package com.techsenger.shellfx.storage.ui.bookmark;

import atlantafx.base.theme.Styles;
import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.material.table.TextFieldTableCell;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.util.converter.DefaultStringConverter;

/**
 * The cell of a name that is edited in place. A name that is not valid for the item of the row is not saved: the
 * border of the cell turns red and the editing goes on.
 *
 * @param <S> the type of the items of the table
 * @author Pavel Castornii
 */
final class NameCell<S> extends TextFieldTableCell<S, String> {

    private final BiPredicate<S, String> validator;

    private final Consumer<S> onEscape;

    /**
     * Creates a cell.
     *
     * @param validator tells whether a typed name is valid for the item of the row
     * @param onEscape is told the item of the row when the user presses Escape in the text field; unlike the
     *     cancelling of the editing, which the table may do itself, it comes only from the user
     */
    NameCell(BiPredicate<S, String> validator, Consumer<S> onEscape) {
        super(new DefaultStringConverter());
        this.validator = validator;
        this.onEscape = onEscape;
    }

    @Override
    public void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        // the cell is reused for other rows: the red border must not stay when the editing ended without a callback
        if (!isEditing()) {
            setInvalid(false);
        }
    }

    @Override
    public void startEdit() {
        super.startEdit();
        var textField = getTextField();
        if (textField != null) {
            textField.textProperty().addListener((ov, oldV, newV) -> updateValidity(textField));
            // otherwise the text field passes Enter on to the table, which starts editing the selected cell
            textField.addEventHandler(ActionEvent.ACTION, ActionEvent::consume);
            textField.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                var item = getRowItem();
                if (event.getCode() == KeyCode.ESCAPE && item != null) {
                    // later, when the cell has cancelled the editing itself
                    Platform.runLater(() -> onEscape.accept(item));
                }
            });
            updateValidity(textField);
        }
    }

    @Override
    public void commitEdit(String name) {
        if (isValid(name)) {
            super.commitEdit(name);
            setInvalid(false);
        }
    }

    @Override
    public void cancelEdit() {
        super.cancelEdit();
        setInvalid(false);
    }

    private @Nullable S getRowItem() {
        var row = getTableRow();
        return row == null ? null : row.getItem();
    }

    private boolean isValid(String name) {
        var item = getRowItem();
        return item != null && validator.test(item, name);
    }

    private void updateValidity(TextField textField) {
        setInvalid(!isValid(textField.getText()));
    }

    private void setInvalid(boolean invalid) {
        var textField = getTextField();
        if (textField != null) {
            textField.pseudoClassStateChanged(Styles.STATE_DANGER, invalid);
        }
    }
}
