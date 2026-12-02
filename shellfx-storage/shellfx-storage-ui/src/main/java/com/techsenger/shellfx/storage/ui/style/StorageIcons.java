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

import com.techsenger.shellfx.base.icon.FontIcon;
import com.techsenger.shellfx.material.icon.StyleFontIcon;
import com.techsenger.shellfx.storage.base.FileType;
import com.techsenger.shellfx.storage.base.PersonalDirectoryType;

/**
 *
 * @author Pavel Castornii
 */
public interface StorageIcons {

    /**
     * Returns the default icon of a file type. It is only a default: the icon of an entry is not bound to its type,
     * e.g. a link gets one by what it points to.
     *
     * @param type the file type
     * @return the icon, never {@code null}
     */
    static FontIcon<?> ofFileType(FileType type) {
        return switch (type) {
            case ARCHIVE -> ARCHIVE_FILE;
            case CODE -> CODE_FILE;
            case TEXT -> TEXT_FILE;
            case DOCUMENT -> DOCUMENT_FILE;
            case IMAGE -> IMAGE_FILE;
            case AUDIO -> AUDIO_FILE;
            case VIDEO -> VIDEO_FILE;
            case FONT -> FONT_FILE;
            case APPLICATION -> APPLICATION_FILE;
            case UNKNOWN -> FILE;
        };
    }

    /**
     * Returns the icon of a personal directory of the user, as it is shown among other entries of a listing.
     *
     * @param type the role of the directory
     * @return the icon, never {@code null}
     */
    static FontIcon<?> ofPersonalDirectory(PersonalDirectoryType type) {
        return switch (type) {
            case HOME -> HOME_DIRECTORY;
            case DESKTOP -> DESKTOP_DIRECTORY;
            case DOCUMENTS -> DOCUMENTS_DIRECTORY;
            case DOWNLOADS -> DOWNLOADS_DIRECTORY;
            case MUSIC -> MUSIC_DIRECTORY;
            case PICTURES -> PICTURES_DIRECTORY;
            case VIDEOS -> VIDEOS_DIRECTORY;
        };
    }

    FontIcon<?> DIRECTORY = new StyleFontIcon("directory-icon");

    FontIcon<?> FILE = new StyleFontIcon("file-icon");

    FontIcon<?> OTHER = new StyleFontIcon("other-icon");

    FontIcon<?> DIRECTORY_LINK = new StyleFontIcon("directory-link-icon");

    FontIcon<?> FILE_LINK = new StyleFontIcon("file-link-icon");

    FontIcon<?> OTHER_LINK = new StyleFontIcon("other-link-icon");

    FontIcon<?> ERROR_DIRECTORY = new StyleFontIcon("error-directory-icon");

    FontIcon<?> ERROR_FILE = new StyleFontIcon("error-file-icon");

    FontIcon<?> ERROR_OTHER = new StyleFontIcon("error-other-icon");

    FontIcon<?> ERROR_DIRECTORY_LINK = new StyleFontIcon("error-directory-link-icon");

    FontIcon<?> ERROR_FILE_LINK = new StyleFontIcon("error-file-link-icon");

    FontIcon<?> ERROR_OTHER_LINK = new StyleFontIcon("error-other-link-icon");

    FontIcon<?> PENDING_DIRECTORY = new StyleFontIcon("pending-directory-icon");

    FontIcon<?> PENDING_FILE = new StyleFontIcon("pending-file-icon");

    FontIcon<?> PENDING_OTHER = new StyleFontIcon("pending-other-icon");

    FontIcon<?> PENDING_DIRECTORY_LINK = new StyleFontIcon("pending-directory-link-icon");

    FontIcon<?> PENDING_FILE_LINK = new StyleFontIcon("pending-file-link-icon");

    FontIcon<?> PENDING_OTHER_LINK = new StyleFontIcon("pending-other-link-icon");

    FontIcon<?> ARCHIVE_FILE = new StyleFontIcon("archive-file-icon");

    FontIcon<?> CODE_FILE = new StyleFontIcon("code-file-icon");

    FontIcon<?> TEXT_FILE = new StyleFontIcon("text-file-icon");

    FontIcon<?> DOCUMENT_FILE = new StyleFontIcon("document-file-icon");

    FontIcon<?> IMAGE_FILE = new StyleFontIcon("image-file-icon");

    FontIcon<?> AUDIO_FILE = new StyleFontIcon("audio-file-icon");

    FontIcon<?> VIDEO_FILE = new StyleFontIcon("video-file-icon");

    FontIcon<?> FONT_FILE = new StyleFontIcon("font-file-icon");

    FontIcon<?> APPLICATION_FILE = new StyleFontIcon("application-file-icon");

    FontIcon<?> HOME_DIRECTORY = new StyleFontIcon("home-directory-icon");

    FontIcon<?> DESKTOP_DIRECTORY = new StyleFontIcon("desktop-directory-icon");

    FontIcon<?> DOCUMENTS_DIRECTORY = new StyleFontIcon("documents-directory-icon");

    FontIcon<?> DOWNLOADS_DIRECTORY = new StyleFontIcon("downloads-directory-icon");

    FontIcon<?> MUSIC_DIRECTORY = new StyleFontIcon("music-directory-icon");

    FontIcon<?> PICTURES_DIRECTORY = new StyleFontIcon("pictures-directory-icon");

    FontIcon<?> VIDEOS_DIRECTORY = new StyleFontIcon("videos-directory-icon");
}
