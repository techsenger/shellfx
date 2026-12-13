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

package com.techsenger.shellfx.demo.popup;

import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.core.popup.AbstractPopupView;
import com.techsenger.shellfx.core.registries.StylesheetRegistry;
import com.techsenger.shellfx.demo.i18n.DemoBundle;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/**
 *
 * @author Pavel Castornii
 */
public class DemoPopupView<VM extends DemoPopupViewModel<?>> extends AbstractPopupView<VM> {

    private final Label label = new Label();

    private final Button closeButton = new Button();

    public DemoPopupView(VM viewModel, StylesheetRegistry stylesheetRegistry) {
        super(viewModel, stylesheetRegistry, null);
    }

    @Override
    public void requestFocus() {

    }

    @Override
    protected void build() {
        super.build();
        var registry = getViewModel().getBundleRegistry();
        label.setText(I18nUtils.getText(registry, DemoBundle.Popup.TITLE));
        closeButton.setText(I18nUtils.getText(registry, StorageUiBundle.CLOSE));
        getContentBox().getChildren().addAll(label, closeButton);
        getContentBox().setSpacing(20);
        getContentBox().setStyle("-fx-padding: 20;");
    }

    @Override
    protected void addHandlers() {
        super.addHandlers();
        closeButton.setOnAction(e -> getViewModel().closeSafely());
    }
}
