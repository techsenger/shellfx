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

/**
 * Classifies how a storage was obtained by the application that keeps the storages.
 *
 * @author Pavel Castornii
 */
public enum StorageCategory {

    /**
     * A storage discovered from the OS (e.g. a local disk volume) and kept up to date as the drives change.
     */
    SYSTEM,

    /**
     * The single storage that aggregates the recently used files of other storages; it is a {@link RecentStorage}.
     */
    RECENT,

    /**
     * The single storage that holds the bookmarks of the user: groups of links to directories of other storages; it
     * is a {@link BookmarkStorage}.
     */
    BOOKMARK,

    /**
     * A storage contributed once and kept for the lifetime of the application (e.g. an FTP or a cloud drive).
     */
    CUSTOM
}
