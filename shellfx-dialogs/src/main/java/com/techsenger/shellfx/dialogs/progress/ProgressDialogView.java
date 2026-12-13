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

package com.techsenger.shellfx.dialogs.progress;

import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.core.dialog.AbstractDialogView;
import com.techsenger.shellfx.core.registries.StylesheetRegistry;
import com.techsenger.shellfx.dialogs.i18n.DialogsBundle;
import com.techsenger.shellfx.material.button.ResultButton;
import com.techsenger.shellfx.material.style.Spacing;
import com.techsenger.toolkit.fx.Spacer;
import com.techsenger.toolkit.fx.value.ValueUtils;
import javafx.geometry.Orientation;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 *
 * @author Pavel Castornii
 */
public class ProgressDialogView<VM extends ProgressDialogViewModel<?>> extends AbstractDialogView<VM> {

    private final Label messageLabel = new Label();

    private final Label currentStepLabel = new Label();

    private final Label stepCountLabel = new Label();

    private final HBox stepBox = new HBox(new Label("["), currentStepLabel, new Label(" / "), stepCountLabel,
            new Label("]"));

    private final HBox textBox = new HBox(messageLabel, new Spacer(Orientation.HORIZONTAL));

    private final ProgressBar progressBar = new ProgressBar();

    private final VBox mainBox = new VBox(Spacing.getVertical() * 3, textBox, progressBar);

    private final ResultButton cancelButton = new ResultButton(ProgressDialogButtons.CANCEL);

    public ProgressDialogView(VM viewModel, StylesheetRegistry stylesheetRegistry) {
        super(viewModel, stylesheetRegistry);
    }

    @Override
    public void requestFocus() {

    }

    @Override
    protected void build() {
        super.build();
        var registry = getViewModel().getBundleRegistry();
        cancelButton.setText(I18nUtils.getText(registry, DialogsBundle.CANCEL));
        progressBar.setMaxWidth(Double.MAX_VALUE);
        getContentBox().getChildren().add(mainBox);
        registerButtons(cancelButton);
    }

    @Override
    protected void bind() {
        super.bind();
        var viewModel = getViewModel();
        messageLabel.textProperty().bind(viewModel.messageProperty());
        currentStepLabel.textProperty().bind(viewModel.currentStepProperty().asString());
        stepCountLabel.textProperty().bind(viewModel.stepCountProperty().asString());
        progressBar.progressProperty().bind(viewModel.progressProperty());
    }

    @Override
    protected void addListeners() {
        super.addListeners();
        var viewModel = getViewModel();
        ValueUtils.callAndAddListener(viewModel.stepsVisibleProperty(), (ov, oldV, newV) -> updateStepsVisible(newV));
    }

    protected Label getMessageLabel() {
        return messageLabel;
    }

    protected Label getCurrentStepLabel() {
        return currentStepLabel;
    }

    protected Label getStepCountLabel() {
        return stepCountLabel;
    }

    protected HBox getStepBox() {
        return stepBox;
    }

    protected HBox getTextBox() {
        return textBox;
    }

    protected ProgressBar getProgressBar() {
        return progressBar;
    }

    protected VBox getMainBox() {
        return mainBox;
    }

    protected ResultButton getCancelButton() {
        return cancelButton;
    }

    private void updateStepsVisible(boolean value) {
        if (value && stepBox.getParent() == null) {
            textBox.getChildren().add(stepBox);
        } else if (!value && stepBox.getParent() != null) {
            textBox.getChildren().remove(stepBox);
        }
    }
}
