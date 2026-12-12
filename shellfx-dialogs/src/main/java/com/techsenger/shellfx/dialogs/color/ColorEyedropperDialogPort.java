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
import com.techsenger.shellfx.core.dialog.DialogPort;
import com.techsenger.shellfx.material.RequestSetter;
import java.util.List;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.scene.paint.Color;
import javafx.stage.Screen;

/**
 * Provides full access to the component's client API.
 *
 * @author Pavel Castornii
 */
public interface ColorEyedropperDialogPort extends DialogPort {

    /**
     * Returns the color of the pixel the user has picked by clicking the snapshot of the screen.
     *
     * @return the picked color, or {@code null} if the user has not picked any
     */
    @Nullable Color getColor();

    /**
     * Returns the screens the user can take the snapshot of, as they were when the dialog was created.
     *
     * @return the screens
     */
    @Unmodifiable List<Screen> getScreens();

    /**
     * Returns the screen whose snapshot is shown; the snapshot is taken when the screen is selected. At the start it
     * is the primary screen.
     *
     * @return the selected screen
     */
    Screen getScreen();

    /**
     * Requests to show the snapshot of the given screen, which is taken when the screen is selected.
     *
     * <p>This is a request: a screen that is not one of the screens of the dialog is ignored; observe
     * {@link #screenProperty()} for the screen that is actually shown.
     *
     * @param screen the screen
     */
    @RequestSetter
    void setScreen(Screen screen);

    ReadOnlyObjectProperty<Screen> screenProperty();

    /**
     * Returns the scales of the snapshot the user can choose from; a scale is the number of the device-independent
     * pixels one pixel of the snapshot takes.
     *
     * @return the zooms
     */
    @Unmodifiable List<Double> getZooms();

    /**
     * Returns the scale of the snapshot, one of the zooms of the dialog.
     *
     * @return the selected zoom
     */
    double getZoom();

    /**
     * Requests to show the snapshot with the given scale.
     *
     * <p>This is a request: a zoom that is not one of the zooms of the dialog is ignored; observe
     * {@link #zoomProperty()} for the zoom that is actually used.
     *
     * @param zoom the zoom
     */
    @RequestSetter
    void setZoom(double zoom);

    ReadOnlyDoubleProperty zoomProperty();
}
