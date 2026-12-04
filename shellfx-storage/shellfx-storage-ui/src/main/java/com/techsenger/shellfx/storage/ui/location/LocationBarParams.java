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
import com.techsenger.shellfx.core.settings.ShellSettings;
import com.techsenger.shellfx.storage.base.StorageProvider;

/**
 *
 * @author Pavel Castornii
 */
public class LocationBarParams extends AreaParams {

    private final StorageProvider storageProvider;

    private final ShellSettings settings;

    public LocationBarParams(StorageProvider storageProvider, ShellSettings settings) {
        super(null);
        this.storageProvider = storageProvider;
        this.settings = settings;
    }

    public StorageProvider getStorageProvider() {
        return storageProvider;
    }

    public ShellSettings getSettings() {
        return settings;
    }
}
