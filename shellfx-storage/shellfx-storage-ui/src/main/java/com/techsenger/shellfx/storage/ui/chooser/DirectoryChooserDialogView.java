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

import com.techsenger.shellfx.core.registries.StylesheetRegistry;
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

    private final Label folderNameLabel = new Label("Folder Name");

    private final TextField folderNameTextField = new TextField();

    public DirectoryChooserDialogView(VM viewModel, StylesheetRegistry stylesheetRegistry) {
        this(viewModel, stylesheetRegistry, new DefaultFileIconResolver(),
                new DefaultFileStyleResolver<FileStyleScheme>(FileStyleDefaults::getScheme));
    }

    public DirectoryChooserDialogView(VM viewModel, StylesheetRegistry stylesheetRegistry,
            FileIconResolver fileIconResolver, FileStyleResolver fileStyleResolver) {
        super(viewModel, stylesheetRegistry, fileIconResolver, fileStyleResolver);
    }

    @Override
    protected void build() {
        super.build();
        addFormRow(folderNameLabel, folderNameTextField);
        getMainButton().setText("Select");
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
