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
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.close.CloseCheckResult;
import com.techsenger.shellfx.core.close.ClosePreparationResult;
import com.techsenger.shellfx.core.config.ConfigUtils;
import com.techsenger.shellfx.core.dialog.AbstractDialogViewModel;
import com.techsenger.shellfx.core.window.WindowComposer;
import com.techsenger.shellfx.dialogs.i18n.DialogsBundle;
import com.techsenger.shellfx.dialogs.style.DialogIcons;
import com.techsenger.shellfx.material.RequestSetter;
import com.techsenger.toolkit.fx.value.ObservableSource;
import com.techsenger.toolkit.fx.value.SimpleObservableSource;
import java.util.List;
import java.util.function.Consumer;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.paint.Color;
import javafx.stage.Screen;

/**
 * Picks a color from a snapshot of a screen, which the user can zoom; a click on the snapshot picks the color of the
 * pixel under the cursor and gives the result {@code OK}.
 *
 * @author Pavel Castornii
 */
public class ColorEyedropperDialogViewModel<C extends WindowComposer> extends AbstractDialogViewModel<C>
        implements ColorEyedropperDialogPort {

    private static final @Unmodifiable List<Double> ZOOMS = List.of(0.33, 0.5, 0.67, 0.8, 0.9, 1.0, 1.1, 1.2, 1.33,
            1.5, 1.7, 2.0, 3.0, 4.0, 5.0, 8.0, 10.0, 16.0, 24.0, 32.0);

    private final @Unmodifiable List<Screen> screens = List.copyOf(Screen.getScreens());

    private final ReadOnlyObjectWrapper<Screen> screen = new ReadOnlyObjectWrapper<>();

    private final ObservableSource<Screen> screenSource = new SimpleObservableSource<>();

    private final ReadOnlyObjectWrapper<@Nullable Color> hoveredColor = new ReadOnlyObjectWrapper<>();

    private final ReadOnlyDoubleWrapper zoom = new ReadOnlyDoubleWrapper(1);

    private final ObservableSource<ZoomRequest> zoomSource = new SimpleObservableSource<>();

    private @Nullable Color color;

    public ColorEyedropperDialogViewModel(ColorEyedropperDialogParams params) {
        super(params);
    }

    public BundleRegistry getBundleRegistry() {
        return getParams().getContextAccess().getBundleRegistry();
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
    public @Nullable Color getColor() {
        return color;
    }

    @Override
    public @Unmodifiable List<Screen> getScreens() {
        return screens;
    }

    @Override
    public Screen getScreen() {
        return screen.get();
    }

    @Override
    @RequestSetter
    public void setScreen(Screen screen) {
        screenSource.next(screen);
    }

    @Override
    public ReadOnlyObjectProperty<Screen> screenProperty() {
        return screen.getReadOnlyProperty();
    }

    /**
     * Returns the color of the pixel under the cursor, which the magnifier and the hexadecimal text show.
     *
     * @return the color, or {@code null} if the cursor is not over the snapshot
     */
    public @Nullable Color getHoveredColor() {
        return hoveredColor.get();
    }

    public ReadOnlyObjectProperty<@Nullable Color> hoveredColorProperty() {
        return hoveredColor.getReadOnlyProperty();
    }

    @Override
    public @Unmodifiable List<Double> getZooms() {
        return ZOOMS;
    }

    @Override
    public double getZoom() {
        return zoom.get();
    }

    @Override
    @RequestSetter
    public void setZoom(double zoom) {
        zoomSource.next(new ZoomRequest(zoom));
    }

    @Override
    public ReadOnlyDoubleProperty zoomProperty() {
        return zoom.getReadOnlyProperty();
    }

    /**
     * Shows the color of the pixel under the cursor.
     *
     * @param color the color, or {@code null} if the cursor has left the snapshot
     */
    protected void onColorHovered(@Nullable Color color) {
        hoveredColor.set(color);
    }

    /**
     * Picks the color the user has clicked and gives the result {@code OK}.
     *
     * @param color the color of the clicked pixel
     */
    protected void onColorPicked(Color color) {
        this.color = color;
        onResult(ColorEyedropperDialogButtons.OK);
    }

    /**
     * Requests the nearest larger or smaller zoom of the dialog than the current one, keeping the point under the
     * cursor in its place; nothing happens at the ends of the list.
     *
     * @param zoomIn {@code true} for the next (larger) zoom, {@code false} for the previous one
     * @param sceneX the x of the cursor in the scene
     * @param sceneY the y of the cursor in the scene
     */
    protected void onZoomRequested(boolean zoomIn, double sceneX, double sceneY) {
        var current = getZoom();
        var target = zoomIn
                ? ZOOMS.stream().filter((zoom) -> zoom > current).findFirst()
                : ZOOMS.reversed().stream().filter((zoom) -> zoom < current).findFirst();
        target.ifPresent((zoom) -> zoomSource.next(new ZoomRequest(zoom, sceneX, sceneY)));
    }

    @Override
    protected ColorEyedropperDialogParams getParams() {
        return (ColorEyedropperDialogParams) super.getParams();
    }

    @Override
    protected ColorEyedropperDialogConfig getConfig() {
        return (ColorEyedropperDialogConfig) super.getConfig();
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        setTitle(I18nUtils.getText(getBundleRegistry(), DialogsBundle.Color.PICK_TITLE));
        setIcon(DialogIcons.EYEDROPPER);
        setRightButtons(ColorEyedropperDialogButtons.CANCEL);
        setScreen(Screen.getPrimary());
    }

    @Override
    protected void loadStateFromConfig() {
        super.loadStateFromConfig();
        setZoom(getConfig().getZoom());
    }

    @Override
    protected void observeStateForConfig() {
        super.observeStateForConfig();
        ConfigUtils.observe(zoom.getReadOnlyProperty(), getConfig(), ColorEyedropperDialogConfig::setZoom);
    }

    ReadOnlyObjectWrapper<Screen> screenWrapper() {
        return screen;
    }

    ObservableSource<Screen> screenSource() {
        return screenSource;
    }

    ReadOnlyDoubleWrapper zoomWrapper() {
        return zoom;
    }

    ObservableSource<ZoomRequest> zoomSource() {
        return zoomSource;
    }
}
