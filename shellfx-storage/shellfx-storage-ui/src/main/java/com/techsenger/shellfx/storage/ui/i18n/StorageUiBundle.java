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

package com.techsenger.shellfx.storage.ui.i18n;

import com.techsenger.shellfx.base.i18n.TextBundle;
import com.techsenger.shellfx.base.i18n.TextKey;

/**
 * The bundle of the texts of the module: the keys of its texts. The texts of a package are grouped in the
 * class named after it, the texts of no single package are the constants of this class.
 *
 * @author Pavel Castornii
 */
public final class StorageUiBundle implements TextBundle {

    /**
     * The texts of the {@code bookmark} package.
     */
    public static final class Bookmark {

        public static final TextKey ADD = new TextKey(StorageUiBundle.class, "bookmark.add");

        public static final TextKey REMOVE = new TextKey(StorageUiBundle.class, "bookmark.remove");

        public static final TextKey BOOKMARK = new TextKey(StorageUiBundle.class, "bookmark.bookmark");

        public static final TextKey GROUP = new TextKey(StorageUiBundle.class, "bookmark.group");

        public static final TextKey NAME = new TextKey(StorageUiBundle.class, "bookmark.name");

        public static final TextKey URI = new TextKey(StorageUiBundle.class, "bookmark.uri");

        public static final TextKey SELECT_GROUP = new TextKey(StorageUiBundle.class, "bookmark.selectGroup");

        public static final TextKey ADD_TITLE = new TextKey(StorageUiBundle.class, "bookmark.addTitle");

        public static final TextKey EDIT_TITLE = new TextKey(StorageUiBundle.class, "bookmark.editTitle");

        public static final TextKey TITLE = new TextKey(StorageUiBundle.class, "bookmark.title");

        public static final TextKey COUNT = new TextKey(StorageUiBundle.class, "bookmark.count");

        public static final TextKey LOCATION = new TextKey(StorageUiBundle.class, "bookmark.location");

        public static final TextKey ADD_GROUP = new TextKey(StorageUiBundle.class, "bookmark.addGroup");

        public static final TextKey REMOVE_GROUP = new TextKey(StorageUiBundle.class, "bookmark.removeGroup");

        public static final TextKey IMPORT = new TextKey(StorageUiBundle.class, "bookmark.import");

        public static final TextKey EXPORT = new TextKey(StorageUiBundle.class, "bookmark.export");

        public static final TextKey REMOVE_BOOKMARK = new TextKey(StorageUiBundle.class, "bookmark.removeBookmark");

        public static final TextKey NEW_GROUP = new TextKey(StorageUiBundle.class, "bookmark.newGroup");

        public static final TextKey NEW_BOOKMARK = new TextKey(StorageUiBundle.class, "bookmark.newBookmark");

        public static final TextKey FILES = new TextKey(StorageUiBundle.class, "bookmark.files");

        public static final TextKey ALL_FILES = new TextKey(StorageUiBundle.class, "bookmark.allFiles");

        public static final TextKey REMOVE_GROUP_MESSAGE =
                new TextKey(StorageUiBundle.class, "bookmark.removeGroupMessage");

        public static final TextKey LOCAL_ONLY = new TextKey(StorageUiBundle.class, "bookmark.localOnly");

        public static final TextKey IMPORT_CONFIRMATION =
                new TextKey(StorageUiBundle.class, "bookmark.importConfirmation");

        public static final TextKey EXPORT_FAILED = new TextKey(StorageUiBundle.class, "bookmark.exportFailed");

        public static final TextKey IMPORT_FAILED = new TextKey(StorageUiBundle.class, "bookmark.importFailed");

        public static final TextKey CHANGE_FAILED = new TextKey(StorageUiBundle.class, "bookmark.changeFailed");

        public static final TextKey NO_GROUPS = new TextKey(StorageUiBundle.class, "bookmark.noGroups");

        public static final TextKey ADD_FAILED = new TextKey(StorageUiBundle.class, "bookmark.addFailed");

        private Bookmark() {
            // empty
        }
    }

    /**
     * The texts of the {@code chooser} package.
     */
    public static final class Chooser {

        public static final TextKey OPEN = new TextKey(StorageUiBundle.class, "chooser.open");

        public static final TextKey SAVE = new TextKey(StorageUiBundle.class, "chooser.save");

        public static final TextKey SELECT = new TextKey(StorageUiBundle.class, "chooser.select");

        public static final TextKey FILE_NAME = new TextKey(StorageUiBundle.class, "chooser.fileName");

        public static final TextKey FILES_OF_TYPE = new TextKey(StorageUiBundle.class, "chooser.filesOfType");

        public static final TextKey FOLDER_NAME = new TextKey(StorageUiBundle.class, "chooser.folderName");

        public static final TextKey OPEN_TITLE = new TextKey(StorageUiBundle.class, "chooser.openTitle");

        public static final TextKey SAVE_AS_TITLE = new TextKey(StorageUiBundle.class, "chooser.saveAsTitle");

        public static final TextKey SELECT_FOLDER_TITLE =
                new TextKey(StorageUiBundle.class, "chooser.selectFolderTitle");

        public static final TextKey NEW_FOLDER = new TextKey(StorageUiBundle.class, "chooser.newFolder");

        public static final TextKey RENAME = new TextKey(StorageUiBundle.class, "chooser.rename");

        public static final TextKey DIRECTORY_NOT_OPENED =
                new TextKey(StorageUiBundle.class, "chooser.directoryNotOpened");

        public static final TextKey STORAGE_NOT_AVAILABLE =
                new TextKey(StorageUiBundle.class, "chooser.storageNotAvailable");

        public static final TextKey NOTHING_SELECTED = new TextKey(StorageUiBundle.class, "chooser.nothingSelected");

        public static final TextKey NO_FILE_NAME = new TextKey(StorageUiBundle.class, "chooser.noFileName");

        public static final TextKey FILE_NOT_FOUND = new TextKey(StorageUiBundle.class, "chooser.fileNotFound");

        public static final TextKey FILTER_MISMATCH = new TextKey(StorageUiBundle.class, "chooser.filterMismatch");

        public static final TextKey FOLDER_NOT_SELECTED =
                new TextKey(StorageUiBundle.class, "chooser.folderNotSelected");

        public static final TextKey FOLDER_NOT_FOUND = new TextKey(StorageUiBundle.class, "chooser.folderNotFound");

        private Chooser() {
            // empty
        }
    }

    /**
     * The texts of the {@code place} package.
     */
    public static final class Place {

        public static final TextKey PERSONAL = new TextKey(StorageUiBundle.class, "place.personal");

        public static final TextKey BOOKMARKS = new TextKey(StorageUiBundle.class, "place.bookmarks");

        public static final TextKey STORAGES = new TextKey(StorageUiBundle.class, "place.storages");

        public static final TextKey HOME = new TextKey(StorageUiBundle.class, "place.home");

        public static final TextKey DESKTOP = new TextKey(StorageUiBundle.class, "place.desktop");

        public static final TextKey DOCUMENTS = new TextKey(StorageUiBundle.class, "place.documents");

        public static final TextKey DOWNLOADS = new TextKey(StorageUiBundle.class, "place.downloads");

        public static final TextKey MUSIC = new TextKey(StorageUiBundle.class, "place.music");

        public static final TextKey PICTURES = new TextKey(StorageUiBundle.class, "place.pictures");

        public static final TextKey VIDEOS = new TextKey(StorageUiBundle.class, "place.videos");

        public static final TextKey RECENT = new TextKey(StorageUiBundle.class, "place.recent");

        private Place() {
            // empty
        }
    }

    /**
     * The texts of the {@code registrars} package.
     */
    public static final class Registrars {

        public static final TextKey BACK = new TextKey(StorageUiBundle.class, "registrars.back");

        public static final TextKey FORWARD = new TextKey(StorageUiBundle.class, "registrars.forward");

        public static final TextKey UP = new TextKey(StorageUiBundle.class, "registrars.up");

        public static final TextKey CREATE_FOLDER = new TextKey(StorageUiBundle.class, "registrars.createFolder");

        public static final TextKey LIST = new TextKey(StorageUiBundle.class, "registrars.list");

        public static final TextKey DETAILS = new TextKey(StorageUiBundle.class, "registrars.details");

        public static final TextKey REMOVE_BOOKMARK = new TextKey(StorageUiBundle.class, "registrars.removeBookmark");

        public static final TextKey ADD_BOOKMARK = new TextKey(StorageUiBundle.class, "registrars.addBookmark");

        public static final TextKey EDIT = new TextKey(StorageUiBundle.class, "registrars.edit");

        private Registrars() {
            // empty
        }
    }

    /**
     * The texts of the {@code style} package.
     */
    public static final class Style {

        public static final TextKey FOLDER = new TextKey(StorageUiBundle.class, "style.folder");

        public static final TextKey FILE = new TextKey(StorageUiBundle.class, "style.file");

        public static final TextKey LINK = new TextKey(StorageUiBundle.class, "style.link");

        public static final TextKey OTHER = new TextKey(StorageUiBundle.class, "style.other");

        public static final TextKey ARCHIVE = new TextKey(StorageUiBundle.class, "style.archive");

        public static final TextKey CODE = new TextKey(StorageUiBundle.class, "style.code");

        public static final TextKey TEXT = new TextKey(StorageUiBundle.class, "style.text");

        public static final TextKey DOCUMENT = new TextKey(StorageUiBundle.class, "style.document");

        public static final TextKey IMAGE = new TextKey(StorageUiBundle.class, "style.image");

        public static final TextKey AUDIO = new TextKey(StorageUiBundle.class, "style.audio");

        public static final TextKey VIDEO = new TextKey(StorageUiBundle.class, "style.video");

        public static final TextKey FONT = new TextKey(StorageUiBundle.class, "style.font");

        public static final TextKey APPLICATION = new TextKey(StorageUiBundle.class, "style.application");

        public static final TextKey UNKNOWN = new TextKey(StorageUiBundle.class, "style.unknown");

        private Style() {
            // empty
        }
    }

    public static final TextKey NAME_COLUMN = new TextKey(StorageUiBundle.class, "nameColumn");

    public static final TextKey SIZE_COLUMN = new TextKey(StorageUiBundle.class, "sizeColumn");

    public static final TextKey MODIFIED_COLUMN = new TextKey(StorageUiBundle.class, "modifiedColumn");

    public static final TextKey UNKNOWN_ERROR = new TextKey(StorageUiBundle.class, "unknownError");

    public static final TextKey NOT_FOUND_ERROR = new TextKey(StorageUiBundle.class, "notFoundError");

    public static final TextKey ACCESS_DENIED_ERROR = new TextKey(StorageUiBundle.class, "accessDeniedError");

    public static final TextKey NOT_DIRECTORY_ERROR = new TextKey(StorageUiBundle.class, "notDirectoryError");

    public static final TextKey LINK_LOOP_ERROR = new TextKey(StorageUiBundle.class, "linkLoopError");

    public static final TextKey CANCEL = new TextKey(StorageUiBundle.class, "cancel");

    public static final TextKey CLOSE = new TextKey(StorageUiBundle.class, "close");

    public static final TextKey REFRESH = new TextKey(StorageUiBundle.class, "refresh");

    private StorageUiBundle() {
        // empty
    }
}
