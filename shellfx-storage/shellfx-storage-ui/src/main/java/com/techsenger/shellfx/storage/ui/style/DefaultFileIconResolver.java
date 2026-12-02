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

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.base.icon.FontIcon;
import com.techsenger.shellfx.storage.base.FileEntryType;
import com.techsenger.shellfx.storage.base.PersonalDirectories;
import com.techsenger.shellfx.storage.base.StorageCategory;
import com.techsenger.shellfx.storage.base.StorageFile;

/**
 * Gives a file the icon of its kind: a regular file the icon of its type, a personal directory of the user the icon of
 * its role, and any other file the icon of its entry type. A link gets the link icon of the kind of the file it points
 * to, or of a file if the target is not known. A broken link and a file of the recent storage whose own storage was
 * not found get an error icon, a file that is still to be refined a pending one.
 *
 * @author Pavel Castornii
 */
public class DefaultFileIconResolver implements FileIconResolver {

    private enum Look {
        PENDING,
        ERROR,
        NORMAL
    }

    @Override
    public FontIcon<?> resolve(StorageFile file, FileDecorationType type) {
        if (type == FileDecorationType.FINAL && !isError(file)) {
            var icon = resolveSpecific(file);
            if (icon != null) {
                return icon;
            }
        }
        var link = file.getLink();
        var target = link == null ? null : link.getTarget();
        var look = Look.NORMAL;
        if (type == FileDecorationType.TEMP) {
            look = Look.PENDING;
        } else if (isError(file)) {
            look = Look.ERROR;
        }
        // a chain of links is followed to its end, so the target is never a link itself
        var kind = file.isLink() ? (target == null ? FileEntryType.FILE : target.getEntryType())
                : file.getEntryType();
        if (file.isLink()) {
            return switch (look) {
                case PENDING -> switch (kind) {
                    case DIRECTORY -> StorageIcons.PENDING_DIRECTORY_LINK;
                    case OTHER -> StorageIcons.PENDING_OTHER_LINK;
                    case FILE, LINK -> StorageIcons.PENDING_FILE_LINK;
                };
                case ERROR -> switch (kind) {
                    case DIRECTORY -> StorageIcons.ERROR_DIRECTORY_LINK;
                    case OTHER -> StorageIcons.ERROR_OTHER_LINK;
                    case FILE, LINK -> StorageIcons.ERROR_FILE_LINK;
                };
                case NORMAL -> switch (kind) {
                    case DIRECTORY -> StorageIcons.DIRECTORY_LINK;
                    case OTHER -> StorageIcons.OTHER_LINK;
                    case FILE, LINK -> StorageIcons.FILE_LINK;
                };
            };
        }
        return switch (look) {
            case PENDING -> switch (kind) {
                case DIRECTORY -> StorageIcons.PENDING_DIRECTORY;
                case OTHER -> StorageIcons.PENDING_OTHER;
                case FILE, LINK -> StorageIcons.PENDING_FILE;
            };
            case ERROR -> switch (kind) {
                case DIRECTORY -> StorageIcons.ERROR_DIRECTORY;
                case OTHER -> StorageIcons.ERROR_OTHER;
                case FILE, LINK -> StorageIcons.ERROR_FILE;
            };
            case NORMAL -> switch (kind) {
                case DIRECTORY -> StorageIcons.DIRECTORY;
                case OTHER -> StorageIcons.OTHER;
                case FILE, LINK -> StorageIcons.FILE;
            };
        };
    }

    /**
     * Tells whether the file is shown as erroneous, with an error icon: the default says so of a link whose target is
     * not known and of a file that is still in the recent storage, as it is one whose own storage was not found. An
     * application with more kinds of errors overrides it and keeps the answer of the superclass.
     *
     * @param file the file
     * @return {@code true} if the error icon is used for the file
     */
    protected boolean isError(StorageFile file) {
        var link = file.getLink();
        return (file.isLink() && (link == null || link.getTarget() == null))
                || file.getStorage().getCategory() == StorageCategory.RECENT;
    }

    private @Nullable FontIcon<?> resolveSpecific(StorageFile file) {
        if (file.getEntryType() == FileEntryType.FILE) {
            var fileType = file.getType();
            return fileType != null ? StorageIcons.ofFileType(fileType) : null;
        }
        if (file.getEntryType() == FileEntryType.DIRECTORY) {
            var personalDirectory = PersonalDirectories.getDirectoriesByUri().get(file.getUri());
            return personalDirectory != null ? StorageIcons.ofPersonalDirectory(personalDirectory.type()) : null;
        }
        return null;
    }
}
