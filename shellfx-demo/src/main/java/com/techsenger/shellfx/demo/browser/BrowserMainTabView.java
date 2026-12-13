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

package com.techsenger.shellfx.demo.browser;

import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.core.ShellView;
import com.techsenger.shellfx.core.tab.AbstractHostTabView;
import com.techsenger.shellfx.demo.DemoComponentFactory;
import com.techsenger.shellfx.demo.area.DemoAreaParams;
import com.techsenger.shellfx.demo.area.DemoAreaView;
import com.techsenger.shellfx.demo.i18n.DemoBundle;
import com.techsenger.shellfx.layout.dockhost.DockHostView;
import com.techsenger.shellfx.layout.dockhost.ModelNodeBuilder;
import com.techsenger.shellfx.layout.dockhost.TabDockView;
import com.techsenger.shellfx.layout.dockhost.UtilityDockContainerView;
import com.techsenger.shellfx.material.icon.FontIconView;
import com.techsenger.shellfx.material.icon.PlainFontIcon;
import com.techsenger.shellfx.material.style.StyleClasses;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.HBox;

/**
 *
 * @author Pavel Castornii
 */
public class BrowserMainTabView<VM extends BrowserMainTabViewModel<?>> extends AbstractHostTabView<VM>
        implements UtilityDockContainerView<VM> {

    private final class Composer extends AbstractHostTabView<VM>.Composer
            implements UtilityDockContainerView.Composer {

        private final BrowserMainTabView<VM> view = BrowserMainTabView.this;

        private DockHostView<?> dockHost;

        @Override
        public void compose() {
            super.compose();
            this.dockHost = DemoComponentFactory.createDockHost(getShell().getContext().getBundleRegistry(),
                    getViewModel().getConfig().getDockHost());
            getModifiableChildren().add(dockHost);
            view.getContentBox().getChildren().add(dockHost.getNode());
            addFooter();

            var leftTabDock = DemoComponentFactory.createLeftTabDock(getShell(), dockHost);
            var demoArea = createDemoArea();

            var modelRoot = ModelNodeBuilder.root(Orientation.HORIZONTAL, s -> s
                        .area(leftTabDock)
                        .mainArea(demoArea));

            dockHost.getComposer().applyModel(modelRoot);
        }

        @Override
        public void addUtilityDock(TabDockView<?> tabDock) {
            dockHost.getComposer().addTabDock(tabDock, Side.BOTTOM, 250);
        }

        protected DemoAreaView<?> createDemoArea() {
            var context = getShell().getContext();
            var params = new DemoAreaParams(null, context.getSettings(), context.getBundleRegistry(),
                    context.getConfigManager());
            return DemoComponentFactory.createDemoArea(getShell(), view, dockHost.getViewModel(), params);
        }

        private void addFooter() {
            var lastArea = dockHost.getComposer().getBottomBar().getLastArea();
            var labelText = I18nUtils.getText(getShell().getContext().getBundleRegistry(), DemoBundle.Browser.LABEL);
            var hBox = new HBox(new Label(String.format(labelText, 1)), new Separator(Orientation.VERTICAL),
                    new Label(String.format(labelText, 2)));
            hBox.setRotate(-180);
            hBox.setAlignment(Pos.CENTER_LEFT);
            hBox.setPadding(new Insets(0, 10, 0, 0));
            lastArea.getChildren().add(hBox);
        }
    }

    public BrowserMainTabView(VM viewModel, ShellView<?> shell) {
        super(viewModel, shell);
    }

    @Override
    public void requestFocus() {

    }

    @Override
    public Composer getComposer() {
        return (Composer) super.getComposer();
    }

    @Override
    protected Composer createComposer() {
        return new BrowserMainTabView.Composer();
    }

    @Override
    protected void build() {
        super.build();
        var removeButton = new Button(null, new FontIconView(new PlainFontIcon(983924)));
        removeButton.getStyleClass().addAll(StyleClasses.SQUARE, StyleClasses.SIZE_L);
        var addButton = new Button(null, new FontIconView(new PlainFontIcon(984085)));
        addButton.getStyleClass().addAll(StyleClasses.SQUARE, StyleClasses.SIZE_L);
        addButton.setOnAction((e) -> {
            removeButton.setVisible(!removeButton.isVisible());
        });
        var toolbar = new ToolBar(removeButton, addButton);
        toolbar.getStyleClass().add(StyleClasses.BLEND);
        getContentBox().getChildren().add(toolbar);
    }
}
