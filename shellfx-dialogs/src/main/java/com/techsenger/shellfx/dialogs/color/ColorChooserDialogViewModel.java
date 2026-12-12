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
import com.techsenger.shellfx.core.close.CloseCheckResult;
import com.techsenger.shellfx.core.close.ClosePreparationResult;
import com.techsenger.shellfx.core.config.ConfigUtils;
import com.techsenger.shellfx.core.dialog.AbstractDialogViewModel;
import com.techsenger.shellfx.material.RequestSetter;
import com.techsenger.shellfx.material.color.ColorModelName;
import com.techsenger.shellfx.material.color.ModelColor;
import com.techsenger.shellfx.material.color.SRgb;
import com.techsenger.toolkit.fx.value.ObservableSource;
import com.techsenger.toolkit.fx.value.SimpleObservableSource;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.paint.Color;
import javafx.stage.Screen;

/**
 * Chooses a color in one of the color models the user picks. The color is the values of the channels of the
 * current model and the opacity; the area and the vertical strip choose the fixable channels, the sliders and the
 * fields every channel; the hexadecimal text, the text of the values and the opacity are edited apart.
 *
 * <p>Channel sliders visualize individual component ranges, the area visualizes the resulting colors produced by
 * combinations of component values.
 *
 * @author Pavel Castornii
 */
public class ColorChooserDialogViewModel<C extends ColorChooserDialogComposer> extends AbstractDialogViewModel<C>
        implements ColorChooserDialogPort {

    private final Color oldColor;

    private final @Unmodifiable List<ColorModel> models;

    private final ReadOnlyObjectWrapper<ColorModel> model = new ReadOnlyObjectWrapper<>();

    private final ObservableSource<ColorModel> modelSource = new SimpleObservableSource<>();

    private final DoubleProperty alpha = new SimpleDoubleProperty();

    private final ReadOnlyObjectWrapper<ModelColor> color = new ReadOnlyObjectWrapper<>();

    private final ObservableSource<ModelColor> colorSource = new SimpleObservableSource<>();

    private final ReadOnlyIntegerWrapper fixedChannel = new ReadOnlyIntegerWrapper();

    private final ObservableSource<Integer> fixedChannelSource = new SimpleObservableSource<>();

    private boolean changing;

    public ColorChooserDialogViewModel(ColorChooserDialogParams params) {
        super(params);
        this.oldColor = params.getOldColor();
        this.models = params.getModels();
        var initialModel = findInitialModel(params.getConfig().getModel());
        var initialColor = ColorModelUtils.toModelColor(oldColor, initialModel);
        initialModel.setValues(initialColor.getValues());
        this.model.set(initialModel);
        this.alpha.set(initialColor.getAlpha());
        this.fixedChannel.set(findFixedChannel(initialModel));
        this.color.set(ColorModelUtils.toModelColor(initialModel, alpha.get()));
        // the color is kept, so the channels of the new model get its values; the view sees the new model only
        // after that
        this.model.addListener((ov, oldV, newV) -> change(() -> {
            fixedChannelSource.next(findFixedChannel(newV));
            newV.setSrgb(oldV.getSrgb());
        }));
        this.fixedChannel.addListener((ov, oldV, newV) -> update());
        for (var colorModel : models) {
            for (var channel : colorModel.getChannels()) {
                channel.valueProperty().addListener((ov, oldV, newV) -> update());
            }
        }
        this.alpha.addListener((ov, oldV, newV) -> update());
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
    public ModelColor getColor() {
        return color.get();
    }

    public Color getCurrentColor() {
        var srgb = getModel().getSrgb();
        return Color.color(srgb.red(), srgb.green(), srgb.blue(), alpha.get());
    }

    @Override
    @RequestSetter
    public void setColor(ModelColor color) {
        models.stream().filter((colorModel) -> colorModel.getName().equals(color.getModelName())).findFirst()
                .ifPresent((colorModel) -> change(() -> {
                    setModel(colorModel);
                    colorModel.setValues(color.getValues());
                    alpha.set(color.getAlpha());
                }));
    }

    @Override
    public ReadOnlyObjectProperty<ModelColor> colorProperty() {
        return color.getReadOnlyProperty();
    }

    @Override
    public Color getOldColor() {
        return oldColor;
    }

    @Override
    public @Unmodifiable List<ColorModel> getModels() {
        return models;
    }

    @Override
    public ColorModel getModel() {
        return model.get();
    }

    @Override
    @RequestSetter
    public void setModel(ColorModel model) {
        modelSource.next(model);
    }

    @Override
    public ReadOnlyObjectProperty<ColorModel> modelProperty() {
        return model.getReadOnlyProperty();
    }

    /**
     * Returns the index of the channel fixed in the vertical strip, one of the fixable channels of the model.
     *
     * @return the index of the channel, or -1 if the model has no area
     */
    public int getFixedChannel() {
        return fixedChannel.get();
    }

    /**
     * Requests to fix a channel in the vertical strip; the other fixable channels become the axes of the area. A
     * channel that is not a fixable channel of the current model is ignored.
     *
     * @param fixedChannel the index of the channel
     */
    @RequestSetter
    public void setFixedChannel(int fixedChannel) {
        fixedChannelSource.next(fixedChannel);
    }

    public ReadOnlyIntegerProperty fixedChannelProperty() {
        return fixedChannel.getReadOnlyProperty();
    }

    /**
     * Returns the indexes of the channels of the horizontal and the vertical axes of the area, which are the fixable
     * channels except the fixed one.
     *
     * @return the indexes of the two channels, or an empty array if the model has no area
     */
    public int[] getSquareChannels() {
        var fixable = getModel().getFixableChannels();
        if (fixable.length == 0) {
            return fixable;
        }
        var result = new int[2];
        var index = 0;
        for (var channel : fixable) {
            if (channel != getFixedChannel()) {
                result[index] = channel;
                index++;
            }
        }
        return result;
    }

    /**
     * Returns the values of the channels of the current model and the opacity in percent as one text of numbers, for
     * example {@code 58, 123, 213, 100}.
     *
     * @return the text of the values
     */
    public String getValueText() {
        var colorModel = getModel();
        return colorModel.getValueConverter().toValue(colorModel.getChannels(), colorModel.getValues()) + ", "
                + AlphaUtils.formatNumber(alpha.get());
    }

    /**
     * Returns the opacity of the current color, from 0 to 1, which the slider of the opacity is bound to.
     *
     * @return the property of the opacity
     */
    public DoubleProperty alphaProperty() {
        return alpha;
    }

    /**
     * Returns the current color as the hexadecimal text {@code #RRGGBBAA}, the values rounded to bytes.
     *
     * @return the hexadecimal text of the color
     */
    public String getHexText() {
        var srgb = getModel().getSrgb();
        return String.format(Locale.ROOT, "#%02X%02X%02X%02X", toByte(srgb.red()), toByte(srgb.green()),
                toByte(srgb.blue()), toByte(alpha.get()));
    }

    /**
     * Returns the opacity of the current color as the dialog shows it, in percent with the unit.
     *
     * @return the text of the opacity
     */
    public String getAlphaText() {
        return AlphaUtils.format(alpha.get());
    }

    /**
     * Changes the values of the two channels of the axes of the area.
     *
     * @param x the value of the channel of the horizontal axis
     * @param y the value of the channel of the vertical axis
     */
    protected void onSquareChanged(double x, double y) {
        var squareChannels = getSquareChannels();
        var channels = getModel().getChannels();
        var xChannel = channels.get(squareChannels[0]);
        var yChannel = channels.get(squareChannels[1]);
        change(() -> {
            xChannel.setValue(x);
            yChannel.setValue(y);
        });
    }

    /**
     * Applies the value of a channel typed by the user; a text that is not a number is ignored.
     *
     * @param index the index of the channel
     * @param text the typed text, with or without the unit
     */
    protected void onChannelEntered(int index, String text) {
        var channel = getModel().getChannels().get(index);
        try {
            channel.setValue(channel.parse(text));
        } catch (NumberFormatException ex) {
            return;
        }
    }

    /**
     * Applies the text of the values of the model typed by the user; a text that is not a value of the model is
     * ignored.
     *
     * @param text the typed text, for example {@code 58, 123, 213}
     */
    protected void onValueEntered(String text) {
        var colorModel = getModel();
        var parts = text.trim().split("[\\s,]+");
        var count = colorModel.getChannels().size();
        if (parts.length != count && parts.length != count + 1) {
            return;
        }
        double[] values;
        double newAlpha = alpha.get();
        try {
            values = colorModel.getValueConverter().fromValue(colorModel.getChannels(),
                    String.join(", ", Arrays.copyOf(parts, count)));
            if (parts.length > count) {
                newAlpha = AlphaUtils.parse(parts[count]);
            }
        } catch (IllegalArgumentException ex) {
            return;
        }
        var finalAlpha = newAlpha;
        change(() -> {
            colorModel.setValues(values);
            alpha.set(finalAlpha);
        });
    }

    /**
     * Applies the hexadecimal text typed by the user, with or without the opacity; a text that is not a color is
     * ignored.
     *
     * @param text the typed text, for example {@code #3A7BD5} or {@code #3A7BD5FF}
     */
    protected void onHexEntered(String text) {
        Color newColor;
        try {
            newColor = Color.web(text.trim());
        } catch (IllegalArgumentException ex) {
            return;
        }
        var rgb = new SRgb(newColor.getRed(), newColor.getGreen(), newColor.getBlue());
        change(() -> {
            getModel().setSrgb(rgb);
            alpha.set(newColor.getOpacity());
        });
    }

    /**
     * Starts picking a color from the screen: hides the chooser and the palette that has opened it, so that they are
     * not in the snapshot. The eyedropper is opened by {@code onPickReady} once they have disappeared from the screen.
     */
    protected void onPickStarted() {
        setVisible(false);
        var paletteDialogPort = getComposer().getPaletteDialogPort();
        if (paletteDialogPort != null) {
            paletteDialogPort.setVisible(false);
        }
    }

    /**
     * Opens the color eyedropper; when it is closed, the chooser and the palette are shown again and the picked color,
     * if any, becomes the current color with the same opacity.
     *
     * @param screen the screen whose snapshot the eyedropper shows at the start
     */
    protected void onPickReady(Screen screen) {
        var eyedropperConfig = getParams().getConfigManager()
                .getOrCreateConfig(ColorEyedropperDialogConfig.class, ColorEyedropperDialogConfig::new);
        var params = new ColorEyedropperDialogParams(eyedropperConfig, getWindowType(), getSettings());
        var eyedropper = getComposer().openEyedropperDialog(params);
        eyedropper.setScreen(screen);
        eyedropper.setOnResult((name) -> finishPick(eyedropper,
                name == ColorEyedropperDialogButtons.OK ? eyedropper.getColor() : null));
        eyedropper.setOnCloseRequest(() -> finishPick(eyedropper, null));
        eyedropper.setVisible(true);
    }

    /**
     * Applies the opacity typed by the user, in percent with or without the unit; a text that is not a number is
     * ignored.
     *
     * @param text the typed text
     */
    protected void onAlphaEntered(String text) {
        try {
            alpha.set(AlphaUtils.parse(text));
        } catch (NumberFormatException ex) {
            return;
        }
    }

    @Override
    protected ColorChooserDialogParams getParams() {
        return (ColorChooserDialogParams) super.getParams();
    }

    @Override
    protected ColorChooserDialogConfig getConfig() {
        return (ColorChooserDialogConfig) super.getConfig();
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        setTitle("Choose Color");
        setRightButtons(ColorChooserDialogButtons.CANCEL, ColorChooserDialogButtons.OK);
        setButtonDefault(ColorChooserDialogButtons.OK, true);
        setMinWidth(650);
    }

    @Override
    protected void observeStateForConfig() {
        super.observeStateForConfig();
        ConfigUtils.observe(model, getConfig(), (config, colorModel) -> config.setModel(colorModel.getName()));
        ConfigUtils.observe(fixedChannel, getConfig(), (config, index) -> {
            if (index.intValue() >= 0) {
                config.getChannelIndexesByModel().put(getModel().getName(), index.intValue());
            }
        });
    }

    ReadOnlyIntegerWrapper fixedChannelWrapper() {
        return fixedChannel;
    }

    ObservableSource<Integer> fixedChannelSource() {
        return fixedChannelSource;
    }

    ObservableSource<ModelColor> colorSource() {
        return colorSource;
    }

    ReadOnlyObjectWrapper<ColorModel> modelWrapper() {
        return model;
    }

    ObservableSource<ColorModel> modelSource() {
        return modelSource;
    }

    private void finishPick(ColorEyedropperDialogPort eyedropper, @Nullable Color picked) {
        eyedropper.closeSafely();
        var paletteDialogPort = getComposer().getPaletteDialogPort();
        if (paletteDialogPort != null) {
            paletteDialogPort.setVisible(true);
        }
        setVisible(true);
        if (picked != null) {
            getModel().setSrgb(new SRgb(picked.getRed(), picked.getGreen(), picked.getBlue()));
        }
    }

    private int toByte(double value) {
        return (int) Math.round(ColorConversions.clamp(value) * 255);
    }

    /**
     * Returns the model of the given name, or the first model if the dialog has no such model.
     */
    private ColorModel findInitialModel(ColorModelName name) {
        return models.stream().filter((colorModel) -> colorModel.getName().equals(name)).findFirst()
                .orElse(models.get(0));
    }

    /**
     * Runs the change of several channels at once, so that the current color is shown once.
     */
    private void change(Runnable action) {
        var outer = changing;
        changing = true;
        try {
            action.run();
        } finally {
            changing = outer;
        }
        update();
    }

    /**
     * Updates the color from the current values of the channels, unless a change of several channels is running.
     */
    private void update() {
        if (!changing) {
            color.set(ColorModelUtils.toModelColor(getModel(), alpha.get()));
            colorSource.next(color.get());
        }
    }

    /**
     * Returns the index of the channel the user fixed in the model last, or of the first fixable channel if there is
     * no such channel, or -1 if the model has no fixable channels.
     */
    private int findFixedChannel(ColorModel model) {
        var channels = model.getChannels();
        var index = getConfig().getChannelIndexesByModel().get(model.getName());
        if (index != null && index >= 0 && index < channels.size() && channels.get(index).fixable()) {
            return index;
        }
        var fixable = model.getFixableChannels();
        return fixable.length == 0 ? -1 : fixable[0];
    }
}
