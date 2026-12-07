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

package com.techsenger.shellfx.storage.bookmark;

import java.util.ArrayList;
import java.util.List;

/**
 * A group as it is kept in the storage and in the data file. It is changed in place, so it is only used under the lock
 * of the storage. Like the time of a directory, its modification time changes when a bookmark is added to it, removed
 * from it or renamed in it, not when the group itself is renamed or reordered.
 *
 * @author Pavel Castornii
 */
final class BookmarkGroup {

    private String name;

    private final List<Bookmark> bookmarks;

    private long modified;

    BookmarkGroup(String name, long modified) {
        this(name, List.of(), modified);
    }

    BookmarkGroup(String name, List<Bookmark> bookmarks, long modified) {
        this.name = name;
        this.bookmarks = new ArrayList<>(bookmarks);
        this.modified = modified;
    }

    String getName() {
        return name;
    }

    void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the bookmarks of the group in their order; the list is the group's own and is changed in place.
     */
    List<Bookmark> getBookmarks() {
        return bookmarks;
    }

    /**
     * Returns the time of the last change of the list of the bookmarks in milliseconds since the Unix epoch, or
     * {@code 0} if unknown.
     */
    long getModified() {
        return modified;
    }

    void setModified(long modified) {
        this.modified = modified;
    }
}
