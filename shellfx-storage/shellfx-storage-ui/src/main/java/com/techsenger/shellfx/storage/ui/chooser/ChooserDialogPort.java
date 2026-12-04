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
import com.techsenger.shellfx.core.dialog.DialogPort;
import com.techsenger.shellfx.material.RequestSetter;
import com.techsenger.shellfx.shared.navigation.ReadOnlyNavigationHistory;
import com.techsenger.shellfx.storage.base.StorageFile;
import java.net.URI;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.collections.ObservableList;

/**
 * The client API shared by the chooser dialogs.
 *
 * @author Pavel Castornii
 */
public interface ChooserDialogPort extends DialogPort {

    /**
     * Returns what the user has chosen with the main button. A file that does not exist yet, as when saving, is a
     * virtual file of the storage.
     *
     * @return the chosen file or directory, or {@code null} if the user has not chosen one
     */
    @Nullable StorageFile getResult();

    Mode getMode();

    void setMode(Mode mode);

    ReadOnlyObjectProperty<Mode> modeProperty();

    double getDividerPosition();

    /**
     * Sets the position of the divider between the places and the files. This is a request, not a guarantee - observe
     * {@link #dividerPositionProperty()} for the value actually applied.
     *
     * @param position the requested position, from {@code 0} to {@code 1}
     */
    @RequestSetter
    void setDividerPosition(double position);

    ReadOnlyDoubleProperty dividerPositionProperty();

    /**
     * Returns the directory whose files the dialog shows.
     *
     * @return the directory, or {@code null} until the first one is opened or if none can be opened
     */
    @Nullable StorageFile getDirectory();

    ReadOnlyObjectProperty<@Nullable StorageFile> directoryProperty();

    /**
     * Returns the files of the current directory the dialog shows, as a read-only view.
     */
    @Unmodifiable ObservableList<StorageFile> getFiles();

    @Nullable StorageFile getFile();

    ReadOnlyObjectProperty<@Nullable StorageFile> fileProperty();

    int getFileIndex();

    ReadOnlyIntegerProperty fileIndexProperty();

    /**
     * Returns the URIs of the directories the chooser has shown, as a history that can only be read.
     */
    ReadOnlyNavigationHistory<URI> getHistory();
}
