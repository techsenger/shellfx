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

import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.storage.ui.StorageShellContext;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import com.techsenger.shellfx.storage.ui.style.DefaultFileIconResolver;
import com.techsenger.shellfx.storage.ui.style.DefaultFileStyleResolver;
import com.techsenger.shellfx.storage.ui.style.FileIconResolver;
import com.techsenger.shellfx.storage.ui.style.FileStyleDefaults;
import com.techsenger.shellfx.storage.ui.style.FileStyleResolver;
import com.techsenger.shellfx.storage.ui.style.FileStyleScheme;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * The directory chooser dialog: below the directories it has the name of the directory the Select button chooses, which
 * the user can also type.
 *
 * @param <VM> the view model type
 * @author Pavel Castornii
 */
public class DirectoryChooserDialogView<VM extends DirectoryChooserDialogViewModel<?>>
        extends AbstractChooserDialogView<VM> {

    private final Label folderNameLabel = new Label();

    private final TextField folderNameTextField = new TextField();

    /**
     * Creates the dialog whose places area has the context menus that are registered for its slots.
     *
     * @param viewModel the view model
     * @param context the context of the shell, whose registries the dialog and its places area use
     */
    public DirectoryChooserDialogView(VM viewModel, StorageShellContext context) {
        this(viewModel, context, new DefaultFileIconResolver(),
                new DefaultFileStyleResolver<FileStyleScheme>(FileStyleDefaults::getScheme));
    }

    public DirectoryChooserDialogView(VM viewModel, StorageShellContext context, FileIconResolver fileIconResolver,
            FileStyleResolver fileStyleResolver) {
        super(viewModel, context, fileIconResolver, fileStyleResolver);
    }

    @Override
    protected void build() {
        super.build();
        var registry = getViewModel().getBundleRegistry();
        folderNameLabel.setText(I18nUtils.getText(registry, StorageUiBundle.Chooser.FOLDER_NAME));
        addFormRow(folderNameLabel, folderNameTextField);
        getMainButton().setText(I18nUtils.getText(getViewModel().getBundleRegistry(), StorageUiBundle.Chooser.SELECT));
    }

    @Override
    protected void bind() {
        super.bind();
        folderNameTextField.textProperty().bindBidirectional(getViewModel().folderNameProperty());
    }

    protected Label getFolderNameLabel() {
        return folderNameLabel;
    }

    protected TextField getFolderNameTextField() {
        return folderNameTextField;
    }
}
