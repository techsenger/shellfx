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

package com.techsenger.shellfx.dialogs.namevalue;

import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.core.dialog.AbstractDialogView;
import com.techsenger.shellfx.core.registries.StylesheetRegistry;
import com.techsenger.shellfx.dialogs.i18n.DialogsBundle;
import com.techsenger.shellfx.material.button.ResultButton;
import com.techsenger.shellfx.material.style.Spacing;
import javafx.geometry.VPos;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 *
 * @author Pavel Castornii
 */
public class NameValueDialogView<VM extends NameValueDialogViewModel<?>> extends AbstractDialogView<VM> {

    private final Label nameLabel = new Label();

    private final TextField nameTextField = new TextField();

    private final Label valueLabel = new Label();

    private final TextArea valueTextArea = new TextArea();

    private final GridPane gridPane = new GridPane();

    private final ResultButton cancelButton = new ResultButton(NameValueButtons.CANCEL);

    private final ResultButton okButton = new ResultButton(NameValueButtons.OK);

    public NameValueDialogView(VM viewModel, StylesheetRegistry stylesheetRegistry) {
        super(viewModel, stylesheetRegistry);
    }

    public NameValueDialogView(VM viewModel, StylesheetRegistry stylesheetRegistry, String nameLabelText,
            String valueLabelText) {
        super(viewModel, stylesheetRegistry);
        nameLabel.setText(nameLabelText);
        valueLabel.setText(valueLabelText);
    }

    @Override
    public void requestFocus() {
        nameTextField.requestFocus();
        nameTextField.deselect();
    }

    @Override
    protected void build() {
        super.build();
        var registry = getViewModel().getBundleRegistry();
        // the label has a text already if it was given to the constructor
        if (nameLabel.getText().isEmpty()) {
            nameLabel.setText(I18nUtils.getText(registry, DialogsBundle.NameValue.NAME));
        }
        if (valueLabel.getText().isEmpty()) {
            valueLabel.setText(I18nUtils.getText(registry, DialogsBundle.NameValue.VALUE));
        }
        cancelButton.setText(I18nUtils.getText(registry, DialogsBundle.CANCEL));
        okButton.setText(I18nUtils.getText(registry, DialogsBundle.OK));
        nameLabel.setMinWidth(Label.USE_PREF_SIZE);
        gridPane.add(nameLabel, 0, 0);
        gridPane.add(nameTextField, 1, 0);
        nameTextField.setEditable(false);
        GridPane.setHgrow(nameTextField, Priority.ALWAYS);

        gridPane.add(valueLabel, 0, 1);
        valueLabel.setMinWidth(Label.USE_PREF_SIZE);
        GridPane.setValignment(valueLabel, VPos.TOP);
        gridPane.add(valueTextArea, 1, 1);
        valueTextArea.setEditable(false);
        valueTextArea.setWrapText(true);
        GridPane.setHgrow(valueTextArea, Priority.ALWAYS);
        GridPane.setVgrow(valueTextArea, Priority.ALWAYS);

        gridPane.setVgap(Spacing.getVertical());
        gridPane.setHgap(Spacing.getHorizontal());
        VBox.setVgrow(gridPane, Priority.ALWAYS);
        getContentBox().getChildren().add(gridPane);

        okButton.setDefaultButton(true);
        registerButtons(cancelButton, okButton);
        getButtonWidthGroup().add(cancelButton, okButton);
    }

    @Override
    protected void bind() {
        super.bind();
        var viewModel = getViewModel();
        nameTextField.textProperty().bindBidirectional(viewModel.nameProperty());
        nameTextField.editableProperty().bind(viewModel.nameEditableProperty());
        valueTextArea.textProperty().bindBidirectional(viewModel.valueProperty());
        valueTextArea.editableProperty().bind(viewModel.valueEditableProperty());
    }

    protected Label getNameLabel() {
        return nameLabel;
    }

    protected TextField getNameTextField() {
        return nameTextField;
    }

    protected Label getValueLabel() {
        return valueLabel;
    }

    protected TextArea getValueTextArea() {
        return valueTextArea;
    }

    protected GridPane getGridPane() {
        return gridPane;
    }
}
