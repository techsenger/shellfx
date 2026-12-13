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
import com.techsenger.shellfx.core.dialog.DialogParams;
import com.techsenger.shellfx.core.settings.ShellSettings;
import com.techsenger.shellfx.core.window.WindowType;
import java.util.Objects;

/**
 * The parameters of the color eyedropper dialog.
 *
 * @author Pavel Castornii
 */
public class ColorEyedropperDialogParams extends DialogParams {

    private final BundleRegistry bundleRegistry;

    /**
     * Creates the parameters.
     *
     * @param config the config of the dialog
     * @param type the type of the window
     * @param settings the settings
     */
    public ColorEyedropperDialogParams(ColorEyedropperDialogConfig config, WindowType type, ShellSettings settings,
            BundleRegistry bundleRegistry) {
        super(config, type, settings);
        this.bundleRegistry = bundleRegistry;
    }

    public BundleRegistry getBundleRegistry() {
        return bundleRegistry;
    }

    @Override
    public ColorEyedropperDialogConfig getConfig() {
        return (ColorEyedropperDialogConfig) super.getConfig();
    }

    @Override
    public void validate() {
        super.validate();
        Objects.requireNonNull(bundleRegistry);
        Objects.requireNonNull(getConfig());
    }
}
