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

package com.techsenger.shellfx.storage.icons;

import com.techsenger.annotations.Unmodifiable;
import com.techsenger.shellfx.material.style.Stylesheet;
import java.util.List;

/**
 * Creates the stylesheets with the icons of the storage modules: the files, the storages, the types of the files and
 * the personal directories. An application that wants other icons does not use them and gives its own stylesheets.
 *
 * @author Pavel Castornii
 */
public final class StorageIconStylesheetFactory {

    /**
     * Creates and returns the stylesheet with icons for the 'storage-system' module.
     */
    public static Stylesheet forSystemModule() {
        return create("system.css");
    }

    /**
     * Creates and returns the stylesheet with icons for the 'storage-recent' module.
     */
    public static Stylesheet forRecentModule() {
        return create("recent.css");
    }

    /**
     * Creates and returns the stylesheet with icons for the 'storage-bookmark' module.
     */
    public static Stylesheet forBookmarkModule() {
        return create("bookmark.css");
    }

    /**
     * Creates and returns the stylesheet with icons for the 'storage-ui' module.
     */
    public static Stylesheet forUiModule() {
        return create("ui.css");
    }

    /**
     * Creates and returns an unmodifiable list with icon stylesheets for all storage modules.
     */
    public static @Unmodifiable List<Stylesheet> forAllModules() {
        return List.of(
                forSystemModule(),
                forRecentModule(),
                forBookmarkModule(),
                forUiModule());
    }

    private static Stylesheet create(String name) {
        return new Stylesheet(StorageIconStylesheetFactory.class.getResource(name).toExternalForm());
    }

    private StorageIconStylesheetFactory() {
        // empty
    }
}
