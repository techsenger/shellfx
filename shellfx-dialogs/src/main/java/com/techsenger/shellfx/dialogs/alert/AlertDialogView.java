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

package com.techsenger.shellfx.dialogs.alert;

import atlantafx.base.theme.Styles;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.core.dialog.AbstractDialogView;
import com.techsenger.shellfx.core.registries.StylesheetRegistry;
import com.techsenger.shellfx.core.window.WindowType;
import static com.techsenger.shellfx.dialogs.alert.AlertDialogType.ERROR;
import com.techsenger.shellfx.dialogs.i18n.DialogsBundle;
import com.techsenger.shellfx.material.button.ResultButton;
import com.techsenger.shellfx.material.icon.IconViewBox;
import com.techsenger.shellfx.material.style.Spacing;
import com.techsenger.toolkit.fx.utils.NodeUtils;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 *
 * @author Pavel Castornii
 */
public class AlertDialogView<VM extends AlertDialogViewModel<?>> extends AbstractDialogView<VM> {

    private final IconViewBox messageIconViewBox = new IconViewBox();

    // At least as high as the icon, so a shorter text is centered against it and a higher one starts at its top.
    private final Label messageLabel = new Label() {

        @Override
        protected double computeMinHeight(double width) {
            return Math.max(super.computeMinHeight(width), messageIconViewBox.prefHeight(-1));
        }
    };

    private final HBox messageBox = new HBox(messageIconViewBox, messageLabel);

    private final ResultButton okButton = new ResultButton(AlertDialogButtons.OK);

    private final ResultButton cancelButton = new ResultButton(AlertDialogButtons.CANCEL);

    private final ResultButton yesButton = new ResultButton(AlertDialogButtons.YES);

    private final ResultButton noButton = new ResultButton(AlertDialogButtons.NO);

    public AlertDialogView(VM viewModel, StylesheetRegistry stylesheetRegistry) {
        super(viewModel, stylesheetRegistry);
    }

    @Override
    public void requestFocus() {
        var defaultButton = getDefaultButton();
        NodeUtils.requestFocus(defaultButton != null ? defaultButton : getNode());
    }

    @Override
    protected void build() {
        super.build();
        var registry = getViewModel().getBundleRegistry();
        okButton.setText(I18nUtils.getText(registry, DialogsBundle.OK));
        cancelButton.setText(I18nUtils.getText(registry, DialogsBundle.CANCEL));
        yesButton.setText(I18nUtils.getText(registry, DialogsBundle.Alert.YES));
        noButton.setText(I18nUtils.getText(registry, DialogsBundle.Alert.NO));
        getContentBox().getStylesheets().add(AlertDialogView.class.getResource("alert.css").toExternalForm());
        messageIconViewBox.getStyleClass().add("icon-view-box");
        switch (getViewModel().getDialogType()) {
            case INFO:
                this.messageIconViewBox.getStyleClass().add(Styles.ACCENT);
            break;
            case ERROR:
                this.messageIconViewBox.getStyleClass().add(Styles.DANGER);
            break;
            case WARNING:
                this.messageIconViewBox.getStyleClass().add(Styles.WARNING);
            break;
            case CONFIRMATION:
                this.messageIconViewBox.getStyleClass().addAll(Styles.WARNING);
            break;
            default:
                throw new AssertionError();
        }
        messageLabel.getStyleClass().add("message-label");
        VBox.setVgrow(messageBox, Priority.ALWAYS);
        messageBox.getStyleClass().add("message-box");
        messageBox.setSpacing(Spacing.getHorizontalHalf());
        getContentBox().getChildren().add(messageBox);
        registerButtons(okButton, cancelButton, noButton, yesButton);
        getButtonWidthGroup().add(okButton, cancelButton, noButton, yesButton);
    }

    @Override
    protected void bind() {
        super.bind();
        var viewModel = getViewModel();
        messageLabel.textProperty().bind(viewModel.messageProperty());
        messageIconViewBox.iconProperty().bind(viewModel.messageIconProperty());
    }

    @Override
    protected void addListeners() {
        super.addListeners();
        if (getViewModel().getWindowType() == WindowType.TOP_LEVEL) {
            getViewModel().messageProperty().addListener((ov, oldV, newV) -> fitStageHeight());
        }
    }

    protected IconViewBox getMessageIconViewBox() {
        return messageIconViewBox;
    }

    protected Label getMessageLabel() {
        return messageLabel;
    }

    protected HBox getMessageBox() {
        return messageBox;
    }

    /**
     * A showing stage keeps its size when the message changes, so its height is fitted to the new message; the first
     * showing is sized by the window itself, and a nested dialog follows its content by itself.
     */
    private void fitStageHeight() {
        var stage = getWindow();
        var scene = stage.getScene();
        if (!stage.isShowing()) {
            return;
        }
        var root = getNode();
        root.applyCss();
        // Stage#sizeToScene() is not used: it changes the width too, setting it to the width of the unwrapped message
        // instead of the width of the dialog, so only the height is fitted, for the current width of the scene.
        var height = root.prefHeight(scene.getWidth());
        stage.setHeight(height + stage.getHeight() - scene.getHeight());
    }
}
