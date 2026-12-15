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

package com.techsenger.shellfx.storage.ui.chooser;

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.storage.ui.StorageShellContext;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import com.techsenger.shellfx.storage.ui.style.DefaultFileIconResolver;
import com.techsenger.shellfx.storage.ui.style.DefaultFileStyleResolver;
import com.techsenger.shellfx.storage.ui.style.FileIconResolver;
import com.techsenger.shellfx.storage.ui.style.FileStyleDefaults;
import com.techsenger.shellfx.storage.ui.style.FileStyleResolver;
import com.techsenger.shellfx.storage.ui.style.FileStyleScheme;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * The file chooser dialog: below the files it has the name of the file and the filter of the files shown.
 *
 * @param <VM> the view model type
 * @author Pavel Castornii
 */
public class FileChooserDialogView<VM extends FileChooserDialogViewModel<?>> extends AbstractChooserDialogView<VM> {

    private final Label fileNameLabel = new Label();

    private final TextField fileNameTextField = new TextField();

    private final Label extensionFilterLabel = new Label();

    private final ComboBox<ExtensionFilter> extensionFilterComboBox = new ComboBox<>();

    /**
     * Creates the dialog whose places area has the context menus that are registered for its slots.
     *
     * @param viewModel the view model
     * @param context the context of the shell, whose registries the dialog and its places area use
     */
    public FileChooserDialogView(VM viewModel, StorageShellContext context) {
        this(viewModel, context, new DefaultFileIconResolver(),
                new DefaultFileStyleResolver<FileStyleScheme>(FileStyleDefaults::getScheme));
    }

    public FileChooserDialogView(VM viewModel, StorageShellContext context, FileIconResolver fileIconResolver,
            FileStyleResolver fileStyleResolver) {
        super(viewModel, context, fileIconResolver, fileStyleResolver);
    }

    @Override
    protected void build() {
        super.build();
        var registry = getViewModel().getBundleRegistry();
        fileNameLabel.setText(I18nUtils.getText(registry, StorageUiBundle.Chooser.FILE_NAME));
        extensionFilterLabel.setText(I18nUtils.getText(registry, StorageUiBundle.Chooser.FILES_OF_TYPE));
        addFormRow(fileNameLabel, fileNameTextField);
        addFormRow(extensionFilterLabel, extensionFilterComboBox);
        var mainKey = switch (getViewModel().getChooserType()) {
            case OPEN -> StorageUiBundle.Chooser.OPEN;
            case SAVE_AS -> StorageUiBundle.Chooser.SAVE;
        };
        getMainButton().setText(I18nUtils.getText(registry, mainKey));
    }

    @Override
    protected void bind() {
        super.bind();
        var viewModel = getViewModel();
        fileNameTextField.textProperty().bindBidirectional(viewModel.fileNameProperty());
        viewModel.extensionFilterWrapper().bind(extensionFilterComboBox.getSelectionModel().selectedItemProperty());
    }

    @Override
    protected void addListeners() {
        super.addListeners();
        var viewModel = getViewModel();
        extensionFilterComboBox.setItems(viewModel.getExtensionFilters());
        updateExtensionFilter(viewModel.getExtensionFilter());
        viewModel.extensionFilterSource().addListener((filter) -> updateExtensionFilter(filter));
    }

    protected Label getFileNameLabel() {
        return fileNameLabel;
    }

    protected TextField getFileNameTextField() {
        return fileNameTextField;
    }

    protected Label getExtensionFilterLabel() {
        return extensionFilterLabel;
    }

    protected ComboBox<ExtensionFilter> getExtensionFilterComboBox() {
        return extensionFilterComboBox;
    }

    private void updateExtensionFilter(@Nullable ExtensionFilter filter) {
        extensionFilterComboBox.getSelectionModel().select(filter);
    }
}
