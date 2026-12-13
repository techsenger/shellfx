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
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.core.registries.StylesheetRegistry;
import com.techsenger.shellfx.material.button.ResultButton;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import com.techsenger.toolkit.fx.utils.NodeUtils;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

/**
 * The view of the dialog that edits the bookmarks of a directory: the bookmark to edit is chosen first.
 *
 * @author Pavel Castornii
 */
public class EditBookmarkDialogView<VM extends EditBookmarkDialogViewModel<?>> extends AbstractBookmarkDialogView<VM> {

    private final Label bookmarkLabel = new Label();

    private final ComboBox<StorageFile> bookmarkComboBox = new ComboBox<>();

    private final ResultButton removeButton = new ResultButton(EditBookmarkDialogButtons.REMOVE);

    private final ResultButton closeButton = new ResultButton(EditBookmarkDialogButtons.CLOSE);

    public EditBookmarkDialogView(VM viewModel, StylesheetRegistry stylesheetRegistry) {
        super(viewModel, stylesheetRegistry);
    }

    @Override
    public void requestFocus() {
        NodeUtils.requestFocus(bookmarkComboBox);
    }

    @Override
    protected void build() {
        super.build();
        var registry = getViewModel().getBundleRegistry();
        bookmarkLabel.setText(I18nUtils.getText(registry, StorageUiBundle.Bookmark.BOOKMARK));
        removeButton.setText(I18nUtils.getText(registry, StorageUiBundle.Bookmark.REMOVE));
        closeButton.setText(I18nUtils.getText(registry, StorageUiBundle.CLOSE));
        buildBookmarkRow();
        registerButtons(removeButton, closeButton);
        getButtonWidthGroup().add(removeButton, closeButton);
        getFocusTrap().activate();
    }

    @Override
    protected void bind() {
        super.bind();
        var viewModel = getViewModel();
        viewModel.bookmarkWrapper().bind(bookmarkComboBox.getSelectionModel().selectedItemProperty());
    }

    @Override
    protected void addListeners() {
        super.addListeners();
        var viewModel = getViewModel();
        updateBookmark(viewModel.getBookmark());
        viewModel.bookmarkSource().addListener((bookmark) -> updateBookmark(bookmark));
    }

    @Override
    protected void addHandlers() {
        super.addHandlers();
        var viewModel = getViewModel();
        bookmarkComboBox.setOnShowing(event -> viewModel.onBookmarksShowing());
        getNameTextField().setOnAction(event -> viewModel.onCommitName());
        getNameTextField().focusedProperty().addListener((ov, oldV, newV) -> {
            if (!newV) {
                viewModel.onCommitName();
            }
        });
        getUriTextField().setOnAction(event -> viewModel.onCommitUri());
        getUriTextField().focusedProperty().addListener((ov, oldV, newV) -> {
            if (!newV) {
                viewModel.onCommitUri();
            }
        });
    }

    private void updateBookmark(@Nullable StorageFile bookmark) {
        if (bookmark == null) {
            bookmarkComboBox.getSelectionModel().clearSelection();
        } else {
            bookmarkComboBox.getSelectionModel().select(bookmark);
        }
    }

    /**
     * Puts the row of the bookmark above the rows of the base, which move one row down.
     */
    private void buildBookmarkRow() {
        var viewModel = getViewModel();
        bookmarkLabel.setMinWidth(Label.USE_PREF_SIZE);
        bookmarkComboBox.setItems(viewModel.getBookmarks());
        bookmarkComboBox.setConverter(converter(viewModel::getBookmarkLabel));
        bookmarkComboBox.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(bookmarkComboBox, Priority.ALWAYS);
        var grid = getGridPane();
        for (var child : grid.getChildren()) {
            GridPane.setRowIndex(child, GridPane.getRowIndex(child) + 1);
        }
        grid.addRow(0, bookmarkLabel, bookmarkComboBox);
    }
}
