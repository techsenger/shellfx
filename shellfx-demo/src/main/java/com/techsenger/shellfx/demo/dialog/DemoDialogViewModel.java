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
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.close.CloseCheckResult;
import com.techsenger.shellfx.core.close.ClosePreparationResult;
import com.techsenger.shellfx.core.config.ConfigManager;
import com.techsenger.shellfx.core.dialog.AbstractDialogViewModel;
import com.techsenger.shellfx.demo.i18n.DemoBundle;
import com.techsenger.shellfx.dialogs.color.ColorPalettePopupConfig;
import com.techsenger.shellfx.dialogs.color.ColorPalettePopupParams;
import com.techsenger.shellfx.dialogs.color.ColorPalettePopupPort;
import com.techsenger.shellfx.dialogs.color.ColorPalettes;
import com.techsenger.shellfx.material.color.PaletteColor;
import java.util.List;
import java.util.function.Consumer;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

/**
 *
 * @author Pavel Castornii
 */
public class DemoDialogViewModel<C extends DemoDialogComposer> extends AbstractDialogViewModel<C> {

    private final ConfigManager configManager;

    private final List<PaletteColor> defaultColors = ColorPalettes.createDefaultColors();

    private final ObjectProperty<@Nullable PaletteColor> color = new SimpleObjectProperty<>(defaultColors.get(0));

    private @Nullable ColorPalettePopupPort colorPalette;

    public DemoDialogViewModel(DemoDialogParams params) {
        super(params);
        this.configManager = params.getConfigManager();
    }

    public BundleRegistry getBundleRegistry() {
        return getParams().getBundleRegistry();
    }

    @Override
    public CloseCheckResult isReadyToClose() {
        return CloseCheckResult.READY;
    }

    @Override
    public void prepareToClose(Consumer<ClosePreparationResult> resultCallback) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public ObjectProperty<@Nullable PaletteColor> colorProperty() {
        return color;
    }

    /**
     * Called by the view when the color picker is clicked: shows the palette, or closes it if it is shown.
     */
    @Override
    protected DemoDialogParams getParams() {
        return (DemoDialogParams) super.getParams();
    }

    protected void onColorPickerAction() {
        var shown = colorPalette;
        if (shown != null) {
            shown.closeSafely();
            return;
        }
        var config = configManager.getOrCreateConfig(ColorPalettePopupConfig.class, ColorPalettePopupConfig::new);
        var params = new ColorPalettePopupParams(config, getWindowType(), getSettings(), getBundleRegistry(),
                configManager, defaultColors);
        var port = getComposer().openColorPalettePopup(params);
        port.setColor(color.get());
        port.setOnSubmit(color::set);
        port.setOnClosed(() -> colorPalette = null);
        port.setVisible(true);
        port.requestFocus();
        colorPalette = port;
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        setResizable(true);
        setTitle(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialog.TITLE));
        setRightButtons(DemoDailogResultButtons.CANCEL, DemoDailogResultButtons.OK);
        setWidth(500);
    }
}
