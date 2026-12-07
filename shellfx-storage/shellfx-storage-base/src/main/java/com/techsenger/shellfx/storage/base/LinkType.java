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
 * The kind of a link a {@link FileStorage} can create. A storage tells which kinds it supports, so that a caller can
 * offer only the links that can be made there.
 *
 * @author Pavel Castornii
 */
public enum LinkType {

    /**
     * A link that refers to its target by its location: it can lead to a directory, may outlive its target and can
     * be made to lead to another target.
     */
    SOFT,

    /**
     * A second name of a regular file: after it is created, it is the same file as its target and is not a link any
     * more, so it has no target to change.
     */
    HARD
}
