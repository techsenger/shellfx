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

package com.techsenger.shellfx.demo.dialog;

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.config.ConfigManager;
import com.techsenger.shellfx.core.dialog.DialogConfig;
import com.techsenger.shellfx.core.dialog.DialogParams;
import com.techsenger.shellfx.core.settings.ShellSettings;
import com.techsenger.shellfx.core.window.WindowType;
import java.util.Objects;

/**
 * The parameters of the demo dialog.
 *
 * @author Pavel Castornii
 */
public class DemoDialogParams extends DialogParams {

    private final BundleRegistry bundleRegistry;

    private final ConfigManager configManager;

    public DemoDialogParams(@Nullable DialogConfig config, WindowType type, ShellSettings settings,
            BundleRegistry bundleRegistry, ConfigManager configManager) {
        super(config, type, settings);
        this.bundleRegistry = bundleRegistry;
        this.configManager = configManager;
    }

    public BundleRegistry getBundleRegistry() {
        return bundleRegistry;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    @Override
    public void validate() {
        super.validate();
        Objects.requireNonNull(bundleRegistry);
        Objects.requireNonNull(configManager);
    }
}
