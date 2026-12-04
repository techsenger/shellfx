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

package com.techsenger.shellfx.storage.ui.chooser;

import com.techsenger.shellfx.core.window.WindowComposer;
import com.techsenger.shellfx.dialogs.alert.AlertDialogParams;
import com.techsenger.shellfx.dialogs.alert.AlertDialogPort;
import com.techsenger.shellfx.storage.ui.location.LocationBarParams;
import com.techsenger.shellfx.storage.ui.location.LocationBarPort;
import com.techsenger.shellfx.storage.ui.place.PlacesAreaParams;
import com.techsenger.shellfx.storage.ui.place.PlacesAreaPort;

/**
 * The composer shared by the chooser dialogs.
 *
 * @author Pavel Castornii
 */
public interface ChooserDialogComposer extends WindowComposer {

    /**
     * Creates an alert dialog above the chooser.
     *
     * @param params the parameters of the alert dialog
     * @return the port of the alert dialog, which is not visible yet
     */
    AlertDialogPort openAlertDialog(AlertDialogParams params);

    /**
     * Creates the location bar that shows the path of the current directory and puts it above the files; its port is
     * then returned by {@code getLocationBarPort}.
     *
     * @param params the parameters of the location bar
     */
    void showLocationBar(LocationBarParams params);

    /**
     * Creates the area of the places of the user and of the storages and puts it to the left of the files; its port is
     * then returned by {@code getPlacesAreaPort}.
     *
     * @param params the parameters of the area
     */
    void showPlacesArea(PlacesAreaParams params);

    /**
     * Returns the port of the location bar shown with {@code showLocationBar}; it must be called only after that.
     *
     * @return the port of the location bar
     */
    LocationBarPort getLocationBarPort();

    /**
     * Returns the port of the places area shown with {@code showPlacesArea}; it must be called only after that.
     *
     * @return the port of the places area
     */
    PlacesAreaPort getPlacesAreaPort();
}
