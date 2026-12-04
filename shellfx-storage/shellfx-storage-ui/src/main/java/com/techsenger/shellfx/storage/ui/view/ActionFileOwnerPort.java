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

package com.techsenger.shellfx.storage.ui.view;

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.storage.base.StorageFile;
import javafx.beans.property.ReadOnlyObjectProperty;

/**
 * The port of a component that exposes a file of a storage, so that actions of other plugins and modules can be
 * performed on it without knowing the type of the component.
 *
 * @author Pavel Castornii
 */
public interface ActionFileOwnerPort {

    /**
     * Returns the single file that the actions of other plugins and modules are performed on, or {@code null} if
     * there is none. It is not necessarily the selected file of the component.
     */
    @Nullable StorageFile getActionFile();

    ReadOnlyObjectProperty<@Nullable StorageFile> actionFileProperty();
}
