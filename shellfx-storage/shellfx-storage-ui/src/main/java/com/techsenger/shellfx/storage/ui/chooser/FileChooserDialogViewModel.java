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
import com.techsenger.annotations.Unmodifiable;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.dialogs.style.DialogIcons;
import com.techsenger.shellfx.material.RequestSetter;
import com.techsenger.shellfx.material.button.ResultButtonName;
import com.techsenger.shellfx.storage.base.FileEntryType;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.base.UriUtils;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import com.techsenger.toolkit.core.file.FileUtils;
import com.techsenger.toolkit.fx.value.ObservableSource;
import com.techsenger.toolkit.fx.value.SimpleObservableSource;
import java.net.URI;
import java.util.List;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * The view model of the file chooser dialog, which opens an existing file or chooses the file to save to. Only the
 * files that match the current extension filter are shown, together with all the directories.
 *
 * @param <C> the composer type
 * @author Pavel Castornii
 */
public class FileChooserDialogViewModel<C extends ChooserDialogComposer>
        extends AbstractChooserDialogViewModel<C> implements FileChooserDialogPort {

    private final FileChooserType chooserType;

    private final StringProperty fileName = new SimpleStringProperty();

    private final ReadOnlyObjectWrapper<@Nullable ExtensionFilter> extensionFilter = new ReadOnlyObjectWrapper<>();

    private final ObservableSource<ExtensionFilter> extensionFilterSource = new SimpleObservableSource<>();

    private final ObservableList<ExtensionFilter> modifiableExtensionFilters = FXCollections.observableArrayList();

    private final ObservableList<ExtensionFilter> extensionFilters =
            FXCollections.unmodifiableObservableList(modifiableExtensionFilters);

    public FileChooserDialogViewModel(FileChooserDialogParams params) {
        super(params);
        this.chooserType = params.getChooserType();
        this.fileName.set(params.getFileName());
        // only a selected file gives its name: a directory, or no selection, keeps the name the user has
        fileProperty().addListener((obs, oldV, newV) -> {
            if (newV != null && !newV.isDirectory() && !newV.isDirectoryLink()) {
                setFileName(newV.getName());
            }
        });
        extensionFilter.addListener((obs, oldV, newV) -> reload(getFile()));
    }

    @Override
    public FileChooserType getChooserType() {
        return chooserType;
    }

    @Override
    public @Nullable String getFileName() {
        return fileName.get();
    }

    @Override
    public void setFileName(@Nullable String fileName) {
        this.fileName.set(fileName);
    }

    @Override
    public StringProperty fileNameProperty() {
        return fileName;
    }

    @Override
    public @Unmodifiable ObservableList<ExtensionFilter> getExtensionFilters() {
        return extensionFilters;
    }

    @Override
    public void setExtensionFilters(List<ExtensionFilter> extensionFilters) {
        modifiableExtensionFilters.setAll(extensionFilters);
        reload(getFile());
    }

    @Override
    public @Nullable ExtensionFilter getExtensionFilter() {
        return extensionFilter.get();
    }

    @Override
    @RequestSetter
    public void setExtensionFilter(ExtensionFilter extensionFilter) {
        extensionFilterSource.next(extensionFilter);
    }

    @Override
    public ReadOnlyObjectProperty<@Nullable ExtensionFilter> extensionFilterProperty() {
        return extensionFilter.getReadOnlyProperty();
    }

    @Override
    protected FileChooserDialogParams getParams() {
        return (FileChooserDialogParams) super.getParams();
    }

    @Override
    protected void postInitialize() {
        switch (chooserType) {
            case OPEN -> {
                setTitle(I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Chooser.OPEN_TITLE));
                setIcon(DialogIcons.OPEN);
            }
            case SAVE_AS -> {
                setTitle(I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Chooser.SAVE_AS_TITLE));
                setIcon(DialogIcons.SAVE_AS);
            }
        }
        super.postInitialize();
    }

    @Override
    protected ResultButtonName getMainButtonName() {
        return switch (getChooserType()) {
            case OPEN -> FileChooserDialogButtons.OPEN;
            case SAVE_AS -> FileChooserDialogButtons.SAVE;
        };
    }

    @Override
    protected boolean isShown(StorageFile file) {
        if (file.isDirectory() || file.isDirectoryLink()) {
            return true;
        }
        var filter = getExtensionFilter();
        return filter == null || filter.matches(file.getName());
    }

    @Override
    protected @Nullable StorageFile computeResult() {
        var dir = getDirectory();
        if (dir == null) {
            showWarning(I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Chooser.NOTHING_SELECTED));
            return null;
        }
        var name = getFileName();
        if (name == null || name.trim().isEmpty()) {
            showWarning(I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Chooser.NO_FILE_NAME));
            return null;
        }
        name = name.trim();
        //there is a file with such name
        for (var f : getFiles()) {
            if (!f.isDirectory() && !f.isDirectoryLink() && f.getName().equals(name)) {
                return f;
            }
        }
        //there is no file with such name
        if (this.chooserType != FileChooserType.SAVE_AS) {
            showWarning(I18nUtils.getText(getBundleRegistry(),
                    StorageUiBundle.Chooser.FILE_NOT_FOUND).formatted(name));
            return null;
        }
        var filter = getExtensionFilter();
        if (!getExtensionFilters().isEmpty() && filter != null && !filter.matchesAllFiles()) {
            if (FileUtils.getExtension(name) != null) {
                if (!filter.matches(name)) {
                    showWarning(I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Chooser.FILTER_MISMATCH)
                            .formatted(name));
                    return null;
                }
            } else {
                name = name + "." + filter.getPureExtensions().get(0);
            }
        }
        URI fileUri = UriUtils.resolvePath(dir.getUri(), name, false);
        return dir.getStorage().createVirtual(fileUri, FileEntryType.FILE, name);
    }

    /**
     * Framework contract: written directly by the view to report the filter combo box's actual selected item. Direct
     * invocation by user code results in undefined behavior.
     */
    ReadOnlyObjectWrapper<@Nullable ExtensionFilter> extensionFilterWrapper() {
        return extensionFilter;
    }

    ObservableSource<ExtensionFilter> extensionFilterSource() {
        return extensionFilterSource;
    }
}
