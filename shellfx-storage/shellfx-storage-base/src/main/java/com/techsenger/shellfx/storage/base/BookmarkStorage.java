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

package com.techsenger.shellfx.storage.base;

import java.net.URI;
import java.util.List;

/**
 * A {@link FileStorage} that keeps the bookmarks of the user: its root holds the groups as directories, and a group
 * holds the bookmarks as links to directories of other storages. Bookmarks are managed with the operations of a
 * storage: a link is created, retargeted, renamed, reordered and deleted. A directory may be bookmarked in several
 * groups but only once in a group: an operation that would add a second bookmark of it to a group throws
 * {@code FileAlreadyExistsException}.
 *
 * @author Pavel Castornii
 */
public interface BookmarkStorage extends FileStorage, PersistentStorage, ReorderableStorage {

    /**
     * Returns the bookmarks that lead to the directory, in the order of the groups and of the bookmarks in them; a
     * directory may be bookmarked in several groups. URIs that differ only in a trailing slash are the same.
     *
     * @param target the URI of the directory
     * @return the bookmarks, or an empty list if there are none
     */
    List<StorageFile> getLinks(URI target);
}
