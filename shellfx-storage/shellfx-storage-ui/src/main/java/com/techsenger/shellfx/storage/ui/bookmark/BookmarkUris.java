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

package com.techsenger.shellfx.storage.ui.bookmark;

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.storage.base.StorageFile;
import java.net.URI;
import java.net.URISyntaxException;

/**
 * The checks of the locations and the paths of bookmarks shared by the bookmark dialogs.
 *
 * @author Pavel Castornii
 */
final class BookmarkUris {

    /**
     * Reads the location of a bookmark the user typed: it must be an absolute URI, with a scheme, as a bookmark leads
     * to a directory of a storage.
     *
     * @return the URI, or {@code null} if the text is blank, malformed or relative
     */
    static @Nullable URI parse(String text) {
        var trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            var uri = new URI(trimmed);
            return uri.isAbsolute() ? uri : null;
        } catch (URISyntaxException ex) {
            return null;
        }
    }

    /**
     * Returns the name of the group of a bookmark, the first segment of its path.
     */
    static String groupNameOf(StorageFile bookmark) {
        var path = bookmark.getUri().getPath();
        var end = path.indexOf('/', 1);
        return end < 0 ? path.substring(1) : path.substring(1, end);
    }

    private BookmarkUris() {
        // empty
    }
}
