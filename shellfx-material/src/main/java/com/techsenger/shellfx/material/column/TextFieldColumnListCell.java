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

import javafx.scene.control.TextField;
import javafx.util.StringConverter;

/**
 * When using this class, keep in mind that if the {@link TextFieldColumnListCell#updateItem(java.lang.Object, boolean)}
 * method is overridden, then {@code super.updateItem(Object, boolean)} must be called AFTER your custom code.
 *
 * <p> Using {@link StringConverter} is optional. It it is not used, then item list is not modified.
 *
 * @author Pavel Castornii
 */
public class TextFieldColumnListCell<T> extends ColumnListCell<T> {

    private final TextFieldCellEditor<T> editor;

    public TextFieldColumnListCell() {
        this(null);
    }

    public TextFieldColumnListCell(StringConverter<T> converter) {
        this.editor = new TextFieldCellEditor<>(this, converter);
        setEditable(true);
    }

    @Override
    public void startEdit() {
        super.startEdit();
        editor.startEdit();
    }

    @Override
    public void commitEdit(T newValue) {
        super.commitEdit(newValue);
        stopEdit();
    }

    @Override
    public void cancelEdit() {
        super.cancelEdit();
        stopEdit();
    }

    public TextField getTextField() {
        return editor.getTextField();
    }

    @Override
    protected void updateItem(T item, boolean empty) {
        super.updateItem(item, empty);
        editor.updateItem();
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        editor.layoutChildren();
    }

    private void stopEdit() {
        editor.stopEdit();
        updateSelected(false);
        updateItem(getItem(), isEmpty());
    }
}
