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
import com.techsenger.shellfx.core.popup.PopupPort;
import com.techsenger.shellfx.storage.base.StorageFile;
import java.util.function.Consumer;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.collections.ObservableList;

/**
 * Provides full access to the client API of the popup that lists folders.
 *
 * @author Pavel Castornii
 */
public interface FolderPopupPort extends PopupPort {

    @Unmodifiable ObservableList<StorageFile> getFiles();

    /**
     * Returns the file the list currently has selected, or {@code null} if it has none.
     *
     * @return the current file
     */
    @Nullable StorageFile getFile();

    ReadOnlyObjectProperty<@Nullable StorageFile> fileProperty();

    /**
     * Returns the action called when the user picks a file, or {@code null} if none is set.
     */
    @Nullable Consumer<StorageFile> getOnSubmit();

    /**
     * Sets the action called when the user picks a file with a click or Enter. The popup doesn't close itself after it.
     *
     * @param onSubmit the action, given the picked file
     */
    void setOnSubmit(Consumer<StorageFile> onSubmit);
}
