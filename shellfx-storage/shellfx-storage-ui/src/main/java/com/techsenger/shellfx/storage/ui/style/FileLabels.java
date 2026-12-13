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

package com.techsenger.shellfx.storage.ui.style;

import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.i18n.TextKey;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.base.FileType;
import com.techsenger.shellfx.storage.base.FileEntryType;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Human-readable labels of the entry types and file types.
 *
 * @author Pavel Castornii
 */
public final class FileLabels {

    private static final Map<FileEntryType, TextKey> ENTRY_KEYS = new EnumMap<>(FileEntryType.class);

    private static final Map<FileType, TextKey> KEYS = new EnumMap<>(FileType.class);

    static {
        ENTRY_KEYS.put(FileEntryType.DIRECTORY, StorageUiBundle.Style.FOLDER);
        ENTRY_KEYS.put(FileEntryType.FILE, StorageUiBundle.Style.FILE);
        ENTRY_KEYS.put(FileEntryType.LINK, StorageUiBundle.Style.LINK);
        ENTRY_KEYS.put(FileEntryType.OTHER, StorageUiBundle.Style.OTHER);
        KEYS.put(FileType.ARCHIVE, StorageUiBundle.Style.ARCHIVE);
        KEYS.put(FileType.CODE, StorageUiBundle.Style.CODE);
        KEYS.put(FileType.TEXT, StorageUiBundle.Style.TEXT);
        KEYS.put(FileType.DOCUMENT, StorageUiBundle.Style.DOCUMENT);
        KEYS.put(FileType.IMAGE, StorageUiBundle.Style.IMAGE);
        KEYS.put(FileType.AUDIO, StorageUiBundle.Style.AUDIO);
        KEYS.put(FileType.VIDEO, StorageUiBundle.Style.VIDEO);
        KEYS.put(FileType.FONT, StorageUiBundle.Style.FONT);
        KEYS.put(FileType.APPLICATION, StorageUiBundle.Style.APPLICATION);
        KEYS.put(FileType.UNKNOWN, StorageUiBundle.Style.UNKNOWN);
    }

    /**
     * Returns the label of {@code entryType}.
     *
     * @param registry the registry of the texts
     * @param entryType the entry type to label.
     */
    public static String ofEntryType(BundleRegistry registry, FileEntryType entryType) {
        var key = Objects.requireNonNull(ENTRY_KEYS.get(entryType), "No label for entry type: " + entryType);
        return I18nUtils.getText(registry, key);
    }

    /**
     * Returns the label of {@code type}.
     *
     * @param registry the registry of the texts
     * @param type the file type to label.
     */
    public static String ofFileType(BundleRegistry registry, FileType type) {
        var key = Objects.requireNonNull(KEYS.get(type), "No label for file type: " + type);
        return I18nUtils.getText(registry, key);
    }

    /**
     * Returns the label describing the type of {@code file}: the label of its file type for a regular file, otherwise
     * the label of its entry type.
     *
     * @param registry the registry of the texts
     * @param file the file to describe.
     */
    public static String ofEntryOrFileType(BundleRegistry registry, StorageFile file) {
        return switch (file.getEntryType()) {
            case FILE -> ofFileType(registry, Objects.requireNonNull(file.getType(),
                    "A regular file without a type: " + file.getUri()));
            case DIRECTORY, LINK, OTHER -> ofEntryType(registry, file.getEntryType());
        };
    }

    private FileLabels() {
        // empty
    }
}
