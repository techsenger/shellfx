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
import com.techsenger.shellfx.dialogs.style.DialogIcons;
import com.techsenger.shellfx.material.button.ResultButtonName;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import java.util.Objects;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * The view model of the directory chooser dialog. Only the directories are shown, and the Select button chooses the
 * directory whose name is in the folder name: the selected directory or, if none is selected, the current one.
 *
 * @param <C> the composer type
 * @author Pavel Castornii
 */
public class DirectoryChooserDialogViewModel<C extends ChooserDialogComposer>
        extends AbstractChooserDialogViewModel<C> implements DirectoryChooserDialogPort {

    private final StringProperty folderName = new SimpleStringProperty();

    public DirectoryChooserDialogViewModel(DirectoryChooserDialogParams params) {
        super(params);
        fileProperty().addListener((obs, oldV, newV) -> updateFolderName());
        directoryProperty().addListener((obs, oldV, newV) -> updateFolderName());
    }

    @Override
    public @Nullable String getFolderName() {
        return folderName.get();
    }

    @Override
    public void setFolderName(@Nullable String folderName) {
        this.folderName.set(folderName);
    }

    @Override
    public StringProperty folderNameProperty() {
        return folderName;
    }

    @Override
    protected DirectoryChooserDialogParams getParams() {
        return (DirectoryChooserDialogParams) super.getParams();
    }

    @Override
    protected void postInitialize() {
        setTitle(I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Chooser.SELECT_FOLDER_TITLE));
        setIcon(DialogIcons.OPEN);
        super.postInitialize();
    }

    @Override
    protected ResultButtonName getMainButtonName() {
        return DirectoryChooserDialogButtons.SELECT;
    }

    @Override
    protected boolean isShown(StorageFile file) {
        return file.isDirectory() || file.isDirectoryLink();
    }

    @Override
    protected @Nullable StorageFile computeResult() {
        var dir = getDirectory();
        if (dir == null) {
            showWarning(I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Chooser.FOLDER_NOT_SELECTED));
            return null;
        }
        var name = getFolderName();
        var file = getFile();
        var shown = file != null ? file : dir;
        if (Objects.equals(name, shown.getName())) {
            return shown;
        }
        if (name == null || name.isBlank()) {
            return dir;
        }
        name = name.trim();
        for (var f : getFiles()) {
            if ((f.isDirectory() || f.isDirectoryLink()) && f.getName().equals(name)) {
                return f;
            }
        }
        showWarning(I18nUtils.getText(getBundleRegistry(),
                StorageUiBundle.Chooser.FOLDER_NOT_FOUND).formatted(name));
        return null;
    }

    private void updateFolderName() {
        var file = getFile();
        var shown = file != null ? file : getDirectory();
        setFolderName(shown != null ? shown.getName() : null);
    }
}
