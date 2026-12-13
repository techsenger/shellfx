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

package com.techsenger.shellfx.dialogs.color;

import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.config.ConfigManager;
import com.techsenger.shellfx.core.popup.PopupParams;
import com.techsenger.shellfx.core.settings.ShellSettings;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.material.color.PaletteColor;
import java.util.List;
import java.util.Objects;

/**
 * The parameters of the popup with the palette of colors, which can be a nested or a top-level popup.
 *
 * @author Pavel Castornii
 */
public class ColorPalettePopupParams extends PopupParams {

    private final BundleRegistry bundleRegistry;

    private final ConfigManager configManager;

    private final List<PaletteColor> defaultColors;

    /**
     * Creates the parameters.
     *
     * @param config the config of the popup, which keeps the colors of the user
     * @param type the type of the window; the dialog that chooses a color gets the same one
     * @param settings the settings of the shell
     * @param configManager the config manager, which keeps the config of the dialog that chooses a color
     * @param defaultColors the default colors, which the user cannot change
     */
    public ColorPalettePopupParams(ColorPalettePopupConfig config, WindowType type, ShellSettings settings,
            BundleRegistry bundleRegistry, ConfigManager configManager, List<PaletteColor> defaultColors) {
        super(config, type, settings);
        this.bundleRegistry = Objects.requireNonNull(bundleRegistry);
        this.configManager = Objects.requireNonNull(configManager);
        this.defaultColors = List.copyOf(defaultColors);
    }

    public BundleRegistry getBundleRegistry() {
        return bundleRegistry;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public List<PaletteColor> getDefaultColors() {
        return defaultColors;
    }

    @Override
    public ColorPalettePopupConfig getConfig() {
        return (ColorPalettePopupConfig) super.getConfig();
    }

    @Override
    public void validate() {
        super.validate();
        Objects.requireNonNull(getConfig());
        Objects.requireNonNull(configManager);
    }
}
