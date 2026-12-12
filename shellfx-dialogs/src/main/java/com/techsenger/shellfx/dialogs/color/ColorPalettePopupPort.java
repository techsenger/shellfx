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
import com.techsenger.shellfx.core.popup.PopupPort;
import com.techsenger.shellfx.material.color.PaletteColor;
import java.util.List;
import java.util.function.Consumer;
import javafx.beans.property.ObjectProperty;
import javafx.collections.ObservableList;

/**
 * Provides full access to the client API of the popup with the palette of colors: the default colors and the colors
 * of the user, which its config keeps, one of which the user picks. A color that is not in the palette the user
 * chooses in a dialog.
 *
 * @author Pavel Castornii
 */
public interface ColorPalettePopupPort extends PopupPort {

    @Unmodifiable List<PaletteColor> getDefaultColors();

    /**
     * Returns the colors of the user, which only the popup changes, when the user adds, edits or removes a color; a
     * client watches the list to follow the changes.
     */
    @Unmodifiable ObservableList<PaletteColor> getUserColors();

    /**
     * Returns the chosen color, or {@code null} if there is none.
     *
     * @return the chosen color
     */
    @Nullable PaletteColor getColor();

    void setColor(@Nullable PaletteColor color);

    ObjectProperty<@Nullable PaletteColor> colorProperty();

    /**
     * Returns the action called when the user chooses a color, or {@code null} if none is set.
     */
    @Nullable Consumer<PaletteColor> getOnSubmit();

    /**
     * Sets the action called when the user picks a color of the palette or chooses any color; the popup closes
     * itself after it, as it does when it hides without waiting for a color.
     *
     * @param onSubmit the action, given the chosen color
     */
    void setOnSubmit(Consumer<PaletteColor> onSubmit);
}
