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

package com.techsenger.shellfx.storage.ui.location;

import com.techsenger.annotations.Nullable;
import com.techsenger.annotations.Unmodifiable;
import com.techsenger.shellfx.core.close.CloseCheckResult;
import com.techsenger.shellfx.core.close.ClosePreparationResult;
import com.techsenger.shellfx.core.popup.AbstractPopupViewModel;
import com.techsenger.shellfx.core.popup.PopupComposer;
import com.techsenger.shellfx.material.theme.Theme;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.toolkit.fx.value.ObservableSource;
import com.techsenger.toolkit.fx.value.SimpleObservableSource;
import java.util.Objects;
import java.util.function.Consumer;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * The view model of the popup that lists folders.
 *
 * @param <C> the composer type
 * @author Pavel Castornii
 */
public class FolderPopupViewModel<C extends PopupComposer> extends AbstractPopupViewModel<C>
        implements FolderPopupPort {

    private @Nullable FolderPopupParams params;

    private final ObservableList<StorageFile> modifiableFiles = FXCollections.observableArrayList();

    private final ObservableList<StorageFile> files = FXCollections.unmodifiableObservableList(modifiableFiles);

    private final ReadOnlyObjectWrapper<@Nullable StorageFile> file = new ReadOnlyObjectWrapper<>();

    private final ObservableSource<@Nullable StorageFile> fileSource = new SimpleObservableSource<>();

    private @Nullable Consumer<StorageFile> onSubmit;

    private final boolean showStorageIcon;

    public FolderPopupViewModel(FolderPopupParams params) {
        super(params);
        this.params = params;
        this.modifiableFiles.setAll(params.getFiles());
        this.showStorageIcon = params.isShowStorageIcon();
    }

    @Override
    public CloseCheckResult isReadyToClose() {
        return CloseCheckResult.READY;
    }

    @Override
    public void prepareToClose(Consumer<ClosePreparationResult> resultCallback) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @Unmodifiable ObservableList<StorageFile> getFiles() {
        return files;
    }

    @Override
    public @Nullable StorageFile getFile() {
        return file.get();
    }

    @Override
    public ReadOnlyObjectProperty<@Nullable StorageFile> fileProperty() {
        return file.getReadOnlyProperty();
    }

    @Override
    public @Nullable Consumer<StorageFile> getOnSubmit() {
        return onSubmit;
    }

    @Override
    public void setOnSubmit(Consumer<StorageFile> onSubmit) {
        this.onSubmit = onSubmit;
    }

    @Override
    protected Theme getTheme() {
        // the view reads the theme to pick the storage icons
        return getSettings().getAppearance().getTheme();
    }

    protected ObservableList<StorageFile> getModifiableFiles() {
        return modifiableFiles;
    }

    protected boolean isShowStorageIcon() {
        return showStorageIcon;
    }

    /**
     * Called by the view when the user submits the current file with a click or Enter; does nothing if there is none.
     */
    protected void onSubmit() {
        var file = this.file.get();
        var action = this.onSubmit;
        if (file != null && action != null) {
            action.accept(file);
        }
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        var params = Objects.requireNonNull(this.params);
        setAutoHide(true);
        fileSource.next(params.getFile());
        this.params = null;
    }

    /**
     * Written directly by the view, which binds it to the selection of its list; direct invocation by user code
     * results in undefined behavior.
     */
    ReadOnlyObjectWrapper<@Nullable StorageFile> fileWrapper() {
        return file;
    }

    ObservableSource<@Nullable StorageFile> fileSource() {
        return fileSource;
    }
}
