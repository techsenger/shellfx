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

import com.techsenger.annotations.Nullable;
import java.util.function.BiConsumer;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DragEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.util.Callback;

/**
 * Makes the rows of a table view draggable, so that the user reorders the items; the order itself is changed by the
 * mover, which gets the index the item is dragged from and the index it has after the move. The rows can also accept
 * the rows dragged from another table. Where a dragged row comes from is told by the row that started the gesture, so
 * nothing dragged from another application is taken for a row.
 *
 * @param <T> the type of the items
 * @author Pavel Castornii
 */
final class ReorderableRowFactory<T> implements Callback<TableView<T>, TableRow<T>> {

    /**
     * The style class of a row a dragged row is dropped before.
     */
    private static final String DROP_BEFORE = "drop-before";

    /**
     * The style class of a row a dragged row is dropped after.
     */
    private static final String DROP_AFTER = "drop-after";

    /**
     * The style class of a row a row of another table is dropped onto.
     */
    private static final String DROP_INTO = "drop-into";

    /**
     * Shows where a dragged row goes: the row gets the style class, or none if {@code null}.
     */
    private static void setDropStyle(TableRow<?> row, @Nullable String styleClass) {
        row.getStyleClass().removeAll(DROP_BEFORE, DROP_AFTER, DROP_INTO);
        if (styleClass != null) {
            row.getStyleClass().add(styleClass);
        }
    }

    private final BiConsumer<Integer, Integer> mover;

    private @Nullable TableView<?> externalTable;

    private @Nullable BiConsumer<Integer, Integer> externalHandler;

    /**
     * Creates a factory.
     *
     * @param mover is told the index a row is dragged from and the index it is dropped at
     */
    ReorderableRowFactory(BiConsumer<Integer, Integer> mover) {
        this.mover = mover;
    }

    /**
     * Makes the rows accept the rows of another table dropped onto them; a selected row, which is the owner of the
     * dragged row, does not accept it.
     *
     * @param externalTable the other table
     * @param handler is told the index of the dragged row in its table and the index of the row it is dropped on
     * @return this factory
     */
    ReorderableRowFactory<T> acceptDrops(TableView<?> externalTable, BiConsumer<Integer, Integer> handler) {
        this.externalTable = externalTable;
        this.externalHandler = handler;
        return this;
    }

    @Override
    public TableRow<T> call(TableView<T> tableView) {
        var row = new TableRow<T>();
        row.setOnDragDetected(event -> onDragDetected(row, event));
        row.setOnDragOver(event -> onDragOver(row, event));
        row.setOnDragExited(event -> setDropStyle(row, null));
        row.setOnDragDropped(event -> onDragDropped(row, event));
        return row;
    }

    private void onDragDetected(TableRow<T> row, MouseEvent event) {
        if (row.isEmpty() || row.getTableView().getEditingCell() != null) {
            return;
        }
        var dragboard = row.startDragAndDrop(TransferMode.MOVE);
        var content = new ClipboardContent();
        content.putString(String.valueOf(row.getIndex()));
        dragboard.setContent(content);
        event.consume();
    }

    private void onDragOver(TableRow<T> row, DragEvent event) {
        var dragboard = event.getDragboard();
        if (isOwn(row, event)) {
            event.acceptTransferModes(TransferMode.MOVE);
            var from = Integer.parseInt(dragboard.getString());
            var target = getTargetIndex(row);
            if (row.isEmpty() || target == from) {
                setDropStyle(row, null);
            } else {
                setDropStyle(row, from < target ? DROP_AFTER : DROP_BEFORE);
            }
            event.consume();
        } else if (isExternal(event) && !row.isEmpty() && !row.isSelected()) {
            event.acceptTransferModes(TransferMode.MOVE);
            setDropStyle(row, DROP_INTO);
            event.consume();
        }
    }

    private void onDragDropped(TableRow<T> row, DragEvent event) {
        var dragboard = event.getDragboard();
        var completed = false;
        setDropStyle(row, null);
        if (isOwn(row, event)) {
            var from = Integer.parseInt(dragboard.getString());
            var to = getTargetIndex(row);
            completed = to >= 0 && from != to;
            if (completed) {
                mover.accept(from, to);
            }
        } else if (isExternal(event) && !row.isEmpty() && !row.isSelected() && externalHandler != null) {
            externalHandler.accept(Integer.parseInt(dragboard.getString()), row.getIndex());
            completed = true;
        }
        event.setDropCompleted(completed);
        event.consume();
    }

    /**
     * Returns the table of the row that started the gesture, or {@code null} if it was started elsewhere, for example
     * in another application.
     */
    private @Nullable TableView<?> getSourceTable(DragEvent event) {
        return event.getGestureSource() instanceof TableRow<?> source ? source.getTableView() : null;
    }

    private boolean isOwn(TableRow<T> row, DragEvent event) {
        var source = getSourceTable(event);
        return source != null && source == row.getTableView();
    }

    private boolean isExternal(DragEvent event) {
        var source = getSourceTable(event);
        return source != null && source == externalTable;
    }

    private int getTargetIndex(TableRow<T> row) {
        return row.isEmpty() ? row.getTableView().getItems().size() - 1 : row.getIndex();
    }
}
