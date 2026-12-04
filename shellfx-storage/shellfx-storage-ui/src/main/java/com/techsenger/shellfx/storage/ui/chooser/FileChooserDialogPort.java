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
import com.techsenger.shellfx.material.RequestSetter;
import java.util.List;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.ObservableList;

/**
 * Provides full access to the client API of the file chooser dialog.
 *
 * @author Pavel Castornii
 */
public interface FileChooserDialogPort extends ChooserDialogPort {

    FileChooserType getChooserType();

    @Nullable String getFileName();

    void setFileName(@Nullable String fileName);

    StringProperty fileNameProperty();

    @Unmodifiable ObservableList<ExtensionFilter> getExtensionFilters();

    void setExtensionFilters(List<ExtensionFilter> filters);

    @Nullable ExtensionFilter getExtensionFilter();

    /**
     * Sets the current extension filter. This is a request, not a guarantee - the underlying selection control may
     * adjust or ignore it; observe {@link #extensionFilterProperty()} for the value actually applied.
     *
     * @param filter the requested extension filter
     */
    @RequestSetter
    void setExtensionFilter(ExtensionFilter filter);

    ReadOnlyObjectProperty<@Nullable ExtensionFilter> extensionFilterProperty();
}
