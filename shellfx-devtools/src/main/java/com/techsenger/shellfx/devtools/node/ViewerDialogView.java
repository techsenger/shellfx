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

package com.techsenger.shellfx.devtools.node;

import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.core.dialog.AbstractDialogView;
import com.techsenger.shellfx.core.registries.StylesheetRegistry;
import com.techsenger.shellfx.devtools.i18n.DevtoolsBundle;
import com.techsenger.shellfx.devtools.style.DevToolsIcons;
import com.techsenger.shellfx.material.button.ResultButton;
import com.techsenger.shellfx.material.icon.FontIconView;
import com.techsenger.shellfx.material.style.Spacing;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 *
 * @author Pavel Castornii
 */
public class ViewerDialogView<VM extends ViewerDialogViewModel<?>> extends AbstractDialogView<VM> {

    private final GridPane gridPane = new GridPane();

    private final Label nameLabel = new Label();

    private final HBox nameBox = new HBox(nameLabel);

    private final TextArea valueTextArea = new TextArea();

    private final Label cssLabel = new Label();

    private final HBox cssBox = new HBox(cssLabel);

    private final TextField cssTextField = new TextField();

    private final Label stateLabel = new Label();

    private final TextField stateTextField = new TextField();

    private final ResultButton okButton = new ResultButton(ViewerDialogButtons.OK);

    public ViewerDialogView(VM viewModel, StylesheetRegistry stylesheetRegistry) {
        super(viewModel, stylesheetRegistry);
    }

    @Override
    public void requestFocus() {
        gridPane.requestFocus();
    }

    @Override
    protected void build() {
        super.build();
        var registry = getViewModel().getBundleRegistry();
        cssLabel.setText(I18nUtils.getText(registry, DevtoolsBundle.Node.CSS_PROPERTY));
        stateLabel.setText(I18nUtils.getText(registry, DevtoolsBundle.STATE));
        okButton.setText(I18nUtils.getText(registry, DevtoolsBundle.Node.OK));

        nameLabel.setText(getViewModel().getName());
        nameLabel.setMinWidth(Label.USE_PREF_SIZE);
        nameBox.setAlignment(Pos.TOP_LEFT);
        var nameUrl = getViewModel().getNameUrl();
        if (nameUrl != null) {
            addLink(nameBox, nameUrl);
        }
        gridPane.add(nameBox, 0, 0);
        GridPane.setValignment(nameBox, VPos.TOP);
        valueTextArea.setText(getViewModel().getValue());
        valueTextArea.setEditable(false);
        valueTextArea.setWrapText(true);
        gridPane.add(valueTextArea, 1, 0);
        GridPane.setVgrow(valueTextArea, Priority.ALWAYS);
        GridPane.setHgrow(valueTextArea, Priority.ALWAYS);

        cssLabel.setMinWidth(Label.USE_PREF_SIZE);
        cssBox.setAlignment(Pos.CENTER_LEFT);
        var cssUrl = getViewModel().getCssUrl();
        if (cssUrl != null) {
            addLink(cssBox, cssUrl);
        }
        gridPane.add(cssBox, 0, 1);
        cssTextField.setText(getViewModel().getCss());
        cssTextField.setEditable(false);
        GridPane.setHgrow(cssTextField, Priority.ALWAYS);
        gridPane.add(cssTextField, 1, 1);

        stateLabel.setMinWidth(Hyperlink.USE_PREF_SIZE);
        gridPane.add(stateLabel, 0, 2);
        stateTextField.setText(getViewModel().getState());
        stateTextField.setEditable(false);
        GridPane.setHgrow(stateTextField, Priority.ALWAYS);
        gridPane.add(stateTextField, 1, 2);

        gridPane.setVgap(Spacing.getVertical());
        gridPane.setHgap(Spacing.getHorizontal());
        VBox.setVgrow(gridPane, Priority.ALWAYS);
        getContentBox().getChildren().addAll(gridPane);

        registerButtons(okButton);
        okButton.setDefaultButton(true);
    }

    private void addLink(HBox box, String url) {
        var link = new Hyperlink(null, new FontIconView(DevToolsIcons.OPEN_IN_NEW));
        link.setTooltip(new Tooltip(url));
        box.getChildren().add(link);
        box.setSpacing(Spacing.getHorizontalThird());
        link.setOnAction(e -> getViewModel().onFollowLink(url));
    }
}
