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

package com.techsenger.shellfx.storage.ui.place;

import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.area.AreaParams;
import com.techsenger.shellfx.core.settings.ShellSettings;
import com.techsenger.shellfx.storage.base.registries.FileStorageRegistry;

/**
 *
 * @author Pavel Castornii
 */
public class PlacesAreaParams extends AreaParams {

    private final FileStorageRegistry storageRegistry;

    private final ShellSettings settings;

    private final BundleRegistry bundleRegistry;

    public PlacesAreaParams(FileStorageRegistry storageRegistry, ShellSettings settings,
            BundleRegistry bundleRegistry) {
        super(null);
        this.storageRegistry = storageRegistry;
        this.settings = settings;
        this.bundleRegistry = bundleRegistry;
    }

    public FileStorageRegistry getStorageRegistry() {
        return storageRegistry;
    }

    public BundleRegistry getBundleRegistry() {
        return bundleRegistry;
    }

    public ShellSettings getSettings() {
        return settings;
    }
}
