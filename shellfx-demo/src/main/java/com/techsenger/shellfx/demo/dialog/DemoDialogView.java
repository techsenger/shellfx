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

import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.core.dialog.AbstractDialogView;
import com.techsenger.shellfx.core.registries.StylesheetRegistry;
import com.techsenger.shellfx.core.window.AbstractFrameWindowView;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.demo.i18n.DemoBundle;
import com.techsenger.shellfx.dialogs.DialogsComponentFactory;
import com.techsenger.shellfx.dialogs.color.ColorPalettePopupParams;
import com.techsenger.shellfx.dialogs.color.ColorPalettePopupPort;
import com.techsenger.shellfx.dialogs.color.ColorPalettePopupView;
import com.techsenger.shellfx.dialogs.i18n.DialogsBundle;
import com.techsenger.shellfx.material.BoundsAnchors;
import com.techsenger.shellfx.material.button.ResultButton;
import com.techsenger.shellfx.material.color.AdvancedColorPicker;
import com.techsenger.shellfx.material.style.Spacing;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 *
 * @author Pavel Castornii
 */
public class DemoDialogView<VM extends DemoDialogViewModel<?>> extends AbstractDialogView<VM> {

    public class Composer extends AbstractFrameWindowView<VM>.Composer implements DemoDialogComposer {

        @Override
        public ColorPalettePopupPort openColorPalettePopup(ColorPalettePopupParams params) {
            if (params.getWindowType() == WindowType.NESTED) {
                var popupView = createColorPalettePopup(params);
                var container = getParent();
                var bounds = container.toContainerBounds(colorPicker);
                // the container puts the popup under the control, over it if there is no room, and keeps it inside
                container.getComposer().addPopup(popupView, BoundsAnchors.below(bounds, Spacing.getVerticalThird()));
                return popupView.getViewModel();
            }
            var popupView = createColorPalettePopup(params, colorPicker.getScene().getWindow());
            ColorPalettePopupPort port = popupView.getViewModel();
            // a top-level popup is placed under the control in the screen coordinates
            var screenBounds = colorPicker.localToScreen(colorPicker.getBoundsInLocal());
            port.setX(screenBounds.getMinX());
            port.setY(screenBounds.getMaxY() + Spacing.getVerticalThird());
            return port;
        }

        protected ColorPalettePopupView<?> createColorPalettePopup(ColorPalettePopupParams params) {
            return DialogsComponentFactory.createColorPalettePopup(getStylesheetRegistry(), params);
        }

        protected ColorPalettePopupView<?> createColorPalettePopup(ColorPalettePopupParams params, Window owner) {
            return DialogsComponentFactory.createColorPalettePopup(getStylesheetRegistry(), owner, params);
        }
    }

    private final Label fooLabel = new Label("Foo");

    private final TextField fooTextField = new TextField();

    private final Label barLabel = new Label("Bar");

    private final TextField barTextField = new TextField();

    private final Label colorLabel = new Label();

    private final AdvancedColorPicker colorPicker = new AdvancedColorPicker();

    private final GridPane gridPane = new GridPane();

    private final ResultButton okButton = new ResultButton(DemoDailogResultButtons.OK);

    private final ResultButton cancelButton = new ResultButton(DemoDailogResultButtons.CANCEL);

    public DemoDialogView(VM viewModel, StylesheetRegistry stylesheetRegistry) {
        super(viewModel, stylesheetRegistry);
    }

    @Override
    public Composer getComposer() {
        return (Composer) super.getComposer();
    }

    @Override
    public void requestFocus() {
        fooTextField.requestFocus();
        fooTextField.deselect();
    }

    @Override
    protected Composer createComposer() {
        return new DemoDialogView.Composer();
    }

    @Override
    protected void build() {
        super.build();
        var registry = getViewModel().getBundleRegistry();
        colorLabel.setText(I18nUtils.getText(registry, DemoBundle.Dialog.COLOR));
        okButton.setText(I18nUtils.getText(registry, DialogsBundle.OK));
        cancelButton.setText(I18nUtils.getText(registry, DialogsBundle.CANCEL));
        gridPane.setHgap(Spacing.getHorizontal());
        gridPane.setVgap(Spacing.getVertical());
        gridPane.addRow(0, fooLabel, fooTextField);
        fooTextField.setText(I18nUtils.getText(registry, DemoBundle.Dialog.NO_CLOSE_REQUEST));
        fooTextField.setFocusTraversable(true);
        GridPane.setHgrow(fooTextField, Priority.ALWAYS);
        gridPane.addRow(1, barLabel, barTextField);
        GridPane.setHgrow(barTextField, Priority.ALWAYS);
        barTextField.setFocusTraversable(true);
        gridPane.addRow(2, colorLabel, colorPicker);
        VBox.setVgrow(gridPane, Priority.ALWAYS);

        okButton.setDefaultButton(true);
        registerButtons(okButton, cancelButton);
        getButtonWidthGroup().add(okButton, cancelButton);
        getContentBox().getChildren().add(gridPane);
        getContentBox().setSpacing(Spacing.getVertical());
        getFocusTrap().activate();
    }

    @Override
    protected void bind() {
        super.bind();
        colorPicker.valueProperty().bindBidirectional(getViewModel().colorProperty());
    }

    @Override
    protected void addHandlers() {
        super.addHandlers();
        colorPicker.setOnAction((e) -> getViewModel().onColorPickerAction());
    }
}
