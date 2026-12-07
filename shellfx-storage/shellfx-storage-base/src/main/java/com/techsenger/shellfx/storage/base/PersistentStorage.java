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

import java.nio.file.Path;

/**
 * A storage that keeps its content in memory and persists it in a data file the application chooses: the application
 * restores the content when it starts and saves it when it stops.
 *
 * @author Pavel Castornii
 */
public interface PersistentStorage {

    /**
     * Replaces the content of the storage with the one read from the data file. What can't be used, such as an entry
     * with an invalid name, is left out.
     *
     * @param file the existing data file to read
     * @throws Exception if the file cannot be read
     */
    void restore(Path file) throws Exception;

    /**
     * Writes the content of the storage, in its order, to the data file.
     *
     * @param file the data file to write, whose directory exists
     * @throws Exception if the file cannot be written
     */
    void save(Path file) throws Exception;
}
