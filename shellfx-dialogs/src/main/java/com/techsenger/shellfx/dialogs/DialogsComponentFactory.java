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

package com.techsenger.shellfx.dialogs;

import com.techsenger.shellfx.core.registries.StylesheetRegistry;
import com.techsenger.shellfx.dialogs.alert.AlertDialogParams;
import com.techsenger.shellfx.dialogs.alert.AlertDialogView;
import com.techsenger.shellfx.dialogs.alert.AlertDialogViewModel;
import com.techsenger.shellfx.dialogs.color.ColorChooserDialogParams;
import com.techsenger.shellfx.dialogs.color.ColorChooserDialogView;
import com.techsenger.shellfx.dialogs.color.ColorChooserDialogViewModel;
import com.techsenger.shellfx.dialogs.color.ColorEyedropperDialogParams;
import com.techsenger.shellfx.dialogs.color.ColorEyedropperDialogView;
import com.techsenger.shellfx.dialogs.color.ColorEyedropperDialogViewModel;
import com.techsenger.shellfx.dialogs.color.ColorPalettePopupParams;
import com.techsenger.shellfx.dialogs.color.ColorPalettePopupView;
import com.techsenger.shellfx.dialogs.color.ColorPalettePopupViewModel;
import com.techsenger.shellfx.dialogs.namevalue.NameValueDialogParams;
import com.techsenger.shellfx.dialogs.namevalue.NameValueDialogView;
import com.techsenger.shellfx.dialogs.namevalue.NameValueDialogViewModel;
import com.techsenger.shellfx.dialogs.progress.ProgressDialogParams;
import com.techsenger.shellfx.dialogs.progress.ProgressDialogView;
import com.techsenger.shellfx.dialogs.progress.ProgressDialogViewModel;
import com.techsenger.shellfx.dialogs.text.LongTextDialogParams;
import com.techsenger.shellfx.dialogs.text.LongTextDialogView;
import com.techsenger.shellfx.dialogs.text.LongTextDialogViewModel;
import com.techsenger.shellfx.dialogs.text.TextChoiceDialogParams;
import com.techsenger.shellfx.dialogs.text.TextChoiceDialogView;
import com.techsenger.shellfx.dialogs.text.TextChoiceDialogViewModel;
import com.techsenger.shellfx.dialogs.text.TextDialogParams;
import com.techsenger.shellfx.dialogs.text.TextDialogView;
import com.techsenger.shellfx.dialogs.text.TextDialogViewModel;
import com.techsenger.shellfx.dialogs.text.TextsDialogParams;
import com.techsenger.shellfx.dialogs.text.TextsDialogView;
import com.techsenger.shellfx.dialogs.text.TextsDialogViewModel;
import javafx.stage.Window;

/**
 * Creates the components of this module with their default view models and views, already initialized, so that the
 * caller doesn't need to know how every view is built. A composer may use it in its {@code create*} methods.
 *
 * @author Pavel Castornii
 */
public final class DialogsComponentFactory {

    /**
     * Creates the dialog that shows an information, a warning or an error, or asks for a confirmation.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static AlertDialogView<?> createAlertDialog(StylesheetRegistry stylesheetRegistry,
            AlertDialogParams params) {
        var viewModel = new AlertDialogViewModel<>(params);
        var view = new AlertDialogView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that shows a name and its value, with the default captions of the fields.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static NameValueDialogView<?> createNameValueDialog(StylesheetRegistry stylesheetRegistry,
            NameValueDialogParams params) {
        var viewModel = new NameValueDialogViewModel<>(params);
        var view = new NameValueDialogView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that shows a name and its value, with the given captions of the fields.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param nameLabelText the caption of the name
     * @param valueLabelText the caption of the value
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static NameValueDialogView<?> createNameValueDialog(StylesheetRegistry stylesheetRegistry,
            String nameLabelText, String valueLabelText, NameValueDialogParams params) {
        var viewModel = new NameValueDialogViewModel<>(params);
        var view = new NameValueDialogView<>(viewModel, stylesheetRegistry, nameLabelText, valueLabelText);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that shows the progress of an operation, which lives elsewhere and outlives the dialog.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static ProgressDialogView<?> createProgressDialog(StylesheetRegistry stylesheetRegistry,
            ProgressDialogParams params) {
        var viewModel = new ProgressDialogViewModel<>(params);
        var view = new ProgressDialogView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog for a single line of text, with the default caption of the field.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static TextDialogView<?> createTextDialog(StylesheetRegistry stylesheetRegistry, TextDialogParams params) {
        var viewModel = new TextDialogViewModel<>(params);
        var view = new TextDialogView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog for a single line of text, with the given caption of the field.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param labelText the caption of the field
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static TextDialogView<?> createTextDialog(StylesheetRegistry stylesheetRegistry, String labelText,
            TextDialogParams params) {
        var viewModel = new TextDialogViewModel<>(params);
        var view = new TextDialogView<>(viewModel, stylesheetRegistry, labelText);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog for a single line of text that is typed or picked from the suggested texts, with the default
     * caption of the field.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static TextsDialogView<?> createTextsDialog(StylesheetRegistry stylesheetRegistry,
            TextsDialogParams params) {
        var viewModel = new TextsDialogViewModel<>(params);
        var view = new TextsDialogView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog for a single line of text that is typed or picked from the suggested texts, with the given
     * caption of the field.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param labelText the caption of the field
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static TextsDialogView<?> createTextsDialog(StylesheetRegistry stylesheetRegistry, String labelText,
            TextsDialogParams params) {
        var viewModel = new TextsDialogViewModel<>(params);
        var view = new TextsDialogView<>(viewModel, stylesheetRegistry, labelText);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog for a multiline text, with the default caption of the field.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static LongTextDialogView<?> createLongTextDialog(StylesheetRegistry stylesheetRegistry,
            LongTextDialogParams params) {
        var viewModel = new LongTextDialogViewModel<>(params);
        var view = new LongTextDialogView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog for a multiline text, with the given caption of the field.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param labelText the caption of the field
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static LongTextDialogView<?> createLongTextDialog(StylesheetRegistry stylesheetRegistry, String labelText,
            LongTextDialogParams params) {
        var viewModel = new LongTextDialogViewModel<>(params);
        var view = new LongTextDialogView<>(viewModel, stylesheetRegistry, labelText);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that chooses one of the given texts, nothing can be typed, with the default caption of the
     * field.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static TextChoiceDialogView<?> createTextChoiceDialog(StylesheetRegistry stylesheetRegistry,
            TextChoiceDialogParams params) {
        var viewModel = new TextChoiceDialogViewModel<>(params);
        var view = new TextChoiceDialogView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that chooses one of the given texts, nothing can be typed, with the given caption of the
     * field.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param labelText the caption of the field
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static TextChoiceDialogView<?> createTextChoiceDialog(StylesheetRegistry stylesheetRegistry,
            String labelText, TextChoiceDialogParams params) {
        var viewModel = new TextChoiceDialogViewModel<>(params);
        var view = new TextChoiceDialogView<>(viewModel, stylesheetRegistry, labelText);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that chooses a color in the color models given in the params.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static ColorChooserDialogView<?> createColorChooserDialog(StylesheetRegistry stylesheetRegistry,
            ColorChooserDialogParams params) {
        var viewModel = new ColorChooserDialogViewModel<>(params);
        var view = new ColorChooserDialogView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that picks a color from a snapshot of a screen; the snapshot of the screen given in the params
     * is taken here.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static ColorEyedropperDialogView<?> createColorEyedropperDialog(StylesheetRegistry stylesheetRegistry,
            ColorEyedropperDialogParams params) {
        var viewModel = new ColorEyedropperDialogViewModel<>(params);
        var view = new ColorEyedropperDialogView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    /**
     * Creates the nested popup with the palette of colors.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the popup
     * @return the initialized view
     */
    public static ColorPalettePopupView<?> createColorPalettePopup(StylesheetRegistry stylesheetRegistry,
            ColorPalettePopupParams params) {
        var viewModel = new ColorPalettePopupViewModel<>(params);
        var view = new ColorPalettePopupView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    /**
     * Creates the top-level popup with the palette of colors.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param owner the window the popup belongs to
     * @param params the params of the popup
     * @return the initialized view
     */
    public static ColorPalettePopupView<?> createColorPalettePopup(StylesheetRegistry stylesheetRegistry,
            Window owner, ColorPalettePopupParams params) {
        var viewModel = new ColorPalettePopupViewModel<>(params);
        var view = new ColorPalettePopupView<>(viewModel, stylesheetRegistry, owner);
        view.initialize();
        return view;
    }

    private DialogsComponentFactory() {
        // empty
    }
}
