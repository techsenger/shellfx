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

package com.techsenger.shellfx.storage.ui.location;

import com.techsenger.shellfx.core.area.AreaParams;
import com.techsenger.shellfx.storage.ui.StorageShellContextAccess;

/**
 *
 * @author Pavel Castornii
 */
public class LocationBarParams extends AreaParams {

    private final StorageShellContextAccess contextAccess;

    /**
     * Creates params.
     *
     * @param contextAccess the access to the context of the shell, whose settings the bar follows and whose
     *     registry of the storages tells the storages it offers
     */
    public LocationBarParams(StorageShellContextAccess contextAccess) {
        super(null);
        this.contextAccess = contextAccess;
    }

    public StorageShellContextAccess getContextAccess() {
        return contextAccess;
    }
}
