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

package com.techsenger.shellfx.demo.area;

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.area.AreaConfig;
import com.techsenger.shellfx.core.area.AreaParams;
import com.techsenger.shellfx.core.config.ConfigManager;
import com.techsenger.shellfx.core.settings.ShellSettings;

/**
 *
 * @author Pavel Castornii
 */
public class DemoAreaParams extends AreaParams {

    private final ShellSettings settings;

    private final ConfigManager configManager;

    private final BundleRegistry bundleRegistry;

    public DemoAreaParams(@Nullable AreaConfig config, ShellSettings settings, BundleRegistry bundleRegistry,
            ConfigManager configManager) {
        super(config);
        this.bundleRegistry = bundleRegistry;
        this.settings = settings;
        this.configManager = configManager;
    }

    public ShellSettings getSettings() {
        return settings;
    }

    public BundleRegistry getBundleRegistry() {
        return bundleRegistry;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }
}
