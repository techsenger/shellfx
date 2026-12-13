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
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.core.dialog.AbstractDialogView;
import com.techsenger.shellfx.core.registries.StylesheetRegistry;
import com.techsenger.shellfx.material.style.Spacing;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import com.techsenger.toolkit.fx.value.ValueUtils;
import java.util.function.Function;
import javafx.beans.binding.Bindings;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.util.StringConverter;

/**
 * The base of the views of the bookmark dialogs: the group, the name and the URI of a bookmark in a grid, after the
 * rows a subclass puts first.
 *
 * @author Pavel Castornii
 */
public abstract class AbstractBookmarkDialogView<VM extends AbstractBookmarkDialogViewModel<?>>
        extends AbstractDialogView<VM> {

    /**
     * Creates a converter that shows a file of a combo box as the text the function gives.
     *
     * @param text the function that gives the text of a file
     * @return the converter, which can't convert a text back
     */
    protected static StringConverter<StorageFile> converter(Function<StorageFile, String> text) {
        return new StringConverter<StorageFile>() {

            @Override
            public String toString(@Nullable StorageFile file) {
                return file == null ? "" : text.apply(file);
            }

            @Override
            public @Nullable StorageFile fromString(String string) {
                return null;
            }
        };
    }

    private final Label groupLabel = new Label();

    private final ComboBox<StorageFile> groupComboBox = new ComboBox<>();

    private final Label nameLabel = new Label();

    private final TextField nameTextField = new TextField();

    private final Label uriLabel = new Label();

    private final TextField uriTextField = new TextField();

    private final GridPane gridPane = new GridPane();

    public AbstractBookmarkDialogView(VM viewModel, StylesheetRegistry stylesheetRegistry) {
        super(viewModel, stylesheetRegistry);
    }

    @Override
    protected void build() {
        super.build();
        var registry = getViewModel().getBundleRegistry();
        groupLabel.setText(I18nUtils.getText(registry, StorageUiBundle.Bookmark.GROUP));
        nameLabel.setText(I18nUtils.getText(registry, StorageUiBundle.Bookmark.NAME));
        uriLabel.setText(I18nUtils.getText(registry, StorageUiBundle.Bookmark.URI));
        groupLabel.setMinWidth(Label.USE_PREF_SIZE);
        nameLabel.setMinWidth(Label.USE_PREF_SIZE);
        uriLabel.setMinWidth(Label.USE_PREF_SIZE);
        groupComboBox.setItems(getViewModel().getGroups());
        groupComboBox.setConverter(converter(StorageFile::getName));
        groupComboBox.setPromptText(I18nUtils.getText(registry, StorageUiBundle.Bookmark.SELECT_GROUP));
        groupComboBox.setMaxWidth(Double.MAX_VALUE);
        gridPane.addRow(0, groupLabel, groupComboBox);
        gridPane.addRow(1, nameLabel, nameTextField);
        gridPane.addRow(2, uriLabel, uriTextField);
        GridPane.setHgrow(groupComboBox, Priority.ALWAYS);
        GridPane.setHgrow(nameTextField, Priority.ALWAYS);
        GridPane.setHgrow(uriTextField, Priority.ALWAYS);
        gridPane.setHgap(Spacing.getHorizontal());
        gridPane.setVgap(Spacing.getVertical());
        getContentBox().setSpacing(Spacing.getVertical());
        getContentBox().getChildren().add(gridPane);
    }

    @Override
    protected void bind() {
        super.bind();
        var viewModel = getViewModel();
        viewModel.groupWrapper().bind(groupComboBox.getSelectionModel().selectedItemProperty());
        nameTextField.textProperty().bindBidirectional(viewModel.nameProperty());
        uriTextField.textProperty().bindBidirectional(viewModel.uriProperty());
        groupComboBox.disableProperty().bind(Bindings.isEmpty(viewModel.getGroups()));
    }

    @Override
    protected void addListeners() {
        super.addListeners();
        var viewModel = getViewModel();
        updateGroup(viewModel.getGroup());
        viewModel.groupSource().addListener((group) -> updateGroup(group));
        ValueUtils.callAndAddListener(viewModel.groupInvalidProperty(),
                (ov, oldV, newV) -> groupComboBox.pseudoClassStateChanged(Styles.STATE_DANGER, newV));
        ValueUtils.callAndAddListener(viewModel.nameInvalidProperty(),
                (ov, oldV, newV) -> nameTextField.pseudoClassStateChanged(Styles.STATE_DANGER, newV));
        ValueUtils.callAndAddListener(viewModel.uriInvalidProperty(),
                (ov, oldV, newV) -> uriTextField.pseudoClassStateChanged(Styles.STATE_DANGER, newV));
    }

    /**
     * Returns the grid of the fields, with two columns, the labels and the controls, and the rows of the group, the
     * name and the URI, to which a subclass adds its own rows.
     */
    protected GridPane getGridPane() {
        return gridPane;
    }

    protected ComboBox<StorageFile> getGroupComboBox() {
        return groupComboBox;
    }

    protected TextField getNameTextField() {
        return nameTextField;
    }

    protected TextField getUriTextField() {
        return uriTextField;
    }

    private void updateGroup(@Nullable StorageFile group) {
        if (group == null) {
            groupComboBox.getSelectionModel().clearSelection();
        } else {
            groupComboBox.getSelectionModel().select(group);
        }
    }
}
