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
import javafx.beans.property.StringProperty;

/**
 * Provides full access to the client API of the directory chooser dialog.
 *
 * @author Pavel Castornii
 */
public interface DirectoryChooserDialogPort extends ChooserDialogPort {

    /**
     * Returns the name of the directory the Select button chooses: that of the selected directory or, if none is
     * selected, of the current one. A name typed by the user is looked up among the subdirectories.
     *
     * @return the name, or {@code null} or a blank one to choose the current directory
     */
    @Nullable String getFolderName();

    void setFolderName(@Nullable String folderName);

    StringProperty folderNameProperty();
}
