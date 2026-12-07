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

/**
 * A bookmark as it is kept in the storage and in the data file. Like the time of a file, its modification time changes
 * when it gets another target, not when it is renamed, moved or reordered.
 *
 * @param name the name of the bookmark, unique in its group
 * @param uri the URI of the directory the bookmark leads to, as text
 * @param modified the time of the last change in milliseconds since the Unix epoch, or {@code 0} if unknown
 * @author Pavel Castornii
 */
record Bookmark(String name, String uri, long modified) {

}
