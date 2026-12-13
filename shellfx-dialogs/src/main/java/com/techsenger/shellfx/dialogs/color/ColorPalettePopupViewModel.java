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

import com.techsenger.annotations.Nullable;
import com.techsenger.annotations.Unmodifiable;
import com.techsenger.patternfx.core.ComponentState;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.close.CloseCheckResult;
import com.techsenger.shellfx.core.close.ClosePreparationResult;
import com.techsenger.shellfx.core.popup.AbstractPopupViewModel;
import com.techsenger.shellfx.material.color.PaletteColor;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.beans.Observable;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.paint.Color;

/**
 * The view model of the popup with the palette of colors.
 *
 * @param <C> the composer type
 * @author Pavel Castornii
 */
public class ColorPalettePopupViewModel<C extends ColorPalettePopupComposer> extends AbstractPopupViewModel<C>
        implements ColorPalettePopupPort {

    private final List<PaletteColor> defaultColors;

    private final ObservableList<PaletteColor> modifiableUserColors = FXCollections.observableArrayList();

    private final ObservableList<PaletteColor> userColors =
            FXCollections.unmodifiableObservableList(modifiableUserColors);

    private final ObjectProperty<@Nullable PaletteColor> color = new SimpleObjectProperty<>();

    private boolean suspended;

    private @Nullable Consumer<PaletteColor> onSubmit;

    public ColorPalettePopupViewModel(ColorPalettePopupParams params) {
        super(params);
        this.defaultColors = params.getDefaultColors();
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

    @Override
    public @Unmodifiable List<PaletteColor> getDefaultColors() {
        return defaultColors;
    }

    @Override
    public @Unmodifiable ObservableList<PaletteColor> getUserColors() {
        return userColors;
    }

    @Override
    public @Nullable PaletteColor getColor() {
        return color.get();
    }

    @Override
    public void setColor(@Nullable PaletteColor color) {
        this.color.set(color);
    }

    @Override
    public ObjectProperty<@Nullable PaletteColor> colorProperty() {
        return color;
    }

    @Override
    public @Nullable Consumer<PaletteColor> getOnSubmit() {
        return onSubmit;
    }

    @Override
    public void setOnSubmit(Consumer<PaletteColor> onSubmit) {
        this.onSubmit = onSubmit;
    }

    @Override
    protected ColorPalettePopupParams getParams() {
        return (ColorPalettePopupParams) super.getParams();
    }

    @Override
    protected ColorPalettePopupConfig getConfig() {
        return (ColorPalettePopupConfig) super.getConfig();
    }

    /**
     * Called by the view when the user picks a color of the palette; the popup is gone after it.
     */
    protected void onColorSelected(PaletteColor color) {
        submit(color);
        closeSafely();
    }

    /**
     * Called by the view when the user wants a new color to add to the colors of the user.
     */
    protected void onAddRequested() {
        requestColor(getColor(), this::addColor, true);
    }

    /**
     * Called by the view when the user wants to change a color of the user.
     */
    protected void onEditRequested(PaletteColor color) {
        requestColor(color, (edited) -> editColor(color, edited), true);
    }

    protected void onRemoveRequested(PaletteColor color) {
        modifiableUserColors.remove(color);
    }

    /**
     * Called by the view when the user wants any color without adding it; the popup is gone after it.
     */
    protected void onMoreRequested() {
        requestColor(getColor(), this::submit, false);
    }

    @Override
    protected void loadStateFromConfig() {
        super.loadStateFromConfig();
        modifiableUserColors.setAll(getConfig().getUserColors());
    }

    @Override
    protected void observeStateForConfig() {
        super.observeStateForConfig();
        modifiableUserColors.addListener((Observable observable) -> {
            getConfig().setUserColors(new ArrayList<>(modifiableUserColors));
            getConfig().notifyListeners();
        });
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        setAutoHide(true);
        // the popup only hides itself when the user leaves it, so it is closed here, unless it waits for a color;
        // a popup that is being closed is hidden too, and must not be closed again
        visibleProperty().addListener((ov, oldV, newV) -> {
            if (!newV && !suspended && getDescriptor().getState() == ComponentState.INITIALIZED) {
                closeSafely();
            }
        });
    }

    /**
     * Asks the user for a color in a dialog and hides the popup meanwhile, as the dialog takes the focus and the
     * popup would hide itself. The popup is suspended meanwhile, so it does not close itself, and is shown again if
     * asked, or closed.
     */
    private void requestColor(@Nullable PaletteColor initialColor, Consumer<PaletteColor> onChosen,
            boolean restore) {
        var models = ColorModels.createDefault();
        var color = initialColor == null ? Color.WHITE : initialColor.toColor();
        var configManager = getParams().getConfigManager();
        var config = configManager.getOrCreateConfig(ColorChooserDialogConfig.class, ColorChooserDialogConfig::new);
        var params = new ColorChooserDialogParams(config, getWindowType(), getSettings(), getBundleRegistry(),
                configManager, models, color);
        var dialog = getComposer().openColorChooserDialog(params);
        suspended = true;
        setVisible(false);
        dialog.setOnResult((buttonName) -> finishRequest(dialog,
                buttonName == ColorChooserDialogButtons.OK
                        ? ColorModelUtils.toPaletteColor(dialog.getColor(), models) : null,
                onChosen, restore));
        dialog.setOnCloseRequest(() -> finishRequest(dialog, null, onChosen, restore));
        dialog.setVisible(true);
    }

    private void finishRequest(ColorChooserDialogPort dialog, @Nullable PaletteColor color,
            Consumer<PaletteColor> onChosen, boolean restore) {
        dialog.closeSafely();
        if (color != null) {
            onChosen.accept(color);
        }
        suspended = false;
        if (restore) {
            setVisible(true);
        } else {
            closeSafely();
        }
    }

    private void submit(PaletteColor color) {
        setColor(color);
        var action = this.onSubmit;
        if (action != null) {
            action.accept(color);
        }
    }

    private void addColor(PaletteColor color) {
        if (!modifiableUserColors.contains(color)) {
            modifiableUserColors.add(color);
        }
        setColor(color);
    }

    private void editColor(PaletteColor oldColor, PaletteColor newColor) {
        var index = modifiableUserColors.indexOf(oldColor);
        if (index >= 0 && !newColor.equals(oldColor)) {
            if (modifiableUserColors.contains(newColor)) {
                modifiableUserColors.remove(index);
            } else {
                modifiableUserColors.set(index, newColor);
            }
        }
        if (oldColor.equals(getColor())) {
            setColor(newColor);
        }
    }
}
