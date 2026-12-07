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
 * How final the data of a {@link StorageFile} is. A storage that can't tell everything about a file at once lists it
 * as pending, and the second loading phase makes it ready or failed; a view shows each state differently.
 *
 * @author Pavel Castornii
 */
public enum FileState {

    /**
     * The data is provisional: the second loading phase is still to complete it, for instance to find the target of
     * a link.
     */
    PENDING,

    /**
     * The data is final: the file was complete at once, or the second loading phase completed it.
     */
    READY,

    /**
     * The file couldn't be completed; the reason tells why.
     */
    FAILED
}
