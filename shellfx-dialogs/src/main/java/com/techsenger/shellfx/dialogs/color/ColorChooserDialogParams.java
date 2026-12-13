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

import com.techsenger.annotations.Unmodifiable;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.config.ConfigManager;
import com.techsenger.shellfx.core.dialog.DialogParams;
import com.techsenger.shellfx.core.settings.ShellSettings;
import com.techsenger.shellfx.core.window.WindowType;
import java.util.List;
import java.util.Objects;
import javafx.scene.paint.Color;

/**
 * The parameters of the color chooser dialog.
 *
 * @author Pavel Castornii
 */
public class ColorChooserDialogParams extends DialogParams {

    private final BundleRegistry bundleRegistry;

    private final ConfigManager configManager;

    private final List<ColorModel> models;

    private final Color oldColor;

    /**
     * Creates the parameters.
     *
     * @param config the config of the dialog
     * @param type the type of the window
     * @param settings the settings
     * @param configManager the manager that gives the dialog the config of the color eyedropper it opens
     * @param models the models the user can pick, the first being shown at the start, for example the standard ones;
     *     the dialog keeps the state of the color in them, so they must not be shared with another dialog
     * @param oldColor the color the user changes; it is shown as the old color and is the current color at the start
     */
    public ColorChooserDialogParams(ColorChooserDialogConfig config, WindowType type, ShellSettings settings,
            BundleRegistry bundleRegistry, ConfigManager configManager, List<ColorModel> models, Color oldColor) {
        super(config, type, settings);
        this.bundleRegistry = bundleRegistry;
        this.configManager = configManager;
        this.models = List.copyOf(models);
        this.oldColor = oldColor;
    }

    public BundleRegistry getBundleRegistry() {
        return bundleRegistry;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public @Unmodifiable List<ColorModel> getModels() {
        return models;
    }

    public Color getOldColor() {
        return oldColor;
    }

    @Override
    public ColorChooserDialogConfig getConfig() {
        return (ColorChooserDialogConfig) super.getConfig();
    }

    @Override
    public void validate() {
        super.validate();
        Objects.requireNonNull(bundleRegistry);
        Objects.requireNonNull(getConfig());
        Objects.requireNonNull(configManager);
        if (models.isEmpty()) {
            throw new IllegalArgumentException("The color chooser needs at least one model");
        }
        Objects.requireNonNull(oldColor);
    }
}
