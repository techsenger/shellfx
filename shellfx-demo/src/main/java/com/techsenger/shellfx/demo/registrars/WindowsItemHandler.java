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

package com.techsenger.shellfx.demo.registrars;

import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.core.ShellView;
import com.techsenger.shellfx.core.window.FrameWindowParams;
import com.techsenger.shellfx.core.window.FrameWindowPort;
import com.techsenger.shellfx.core.window.WindowArrangement;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.demo.DemoComponentFactory;
import com.techsenger.shellfx.demo.i18n.DemoBundle;
import com.techsenger.shellfx.demo.mdi.DemoWindowView;
import com.techsenger.toolkit.fx.utils.NodeUtils;
import javafx.event.ActionEvent;

/**
 *
 * @author Pavel Castornii
 */
public class WindowsItemHandler extends AbstractItemHandler {

    public WindowsItemHandler(ShellView<?> component) {
        super(component);
    }

    @Override
    public void handle(ActionEvent event) {
        DemoWindowView<?> view = null;
        for (var i = 0; i < 6; i++) {
            var settings = getComponent().getContext().getSettings();
            var params = new FrameWindowParams(null, WindowType.NESTED, settings, false);
            var stylesheetRegistry = getComponent().getContext().getStylesheetRegistry();
            var bundleRegistry = getComponent().getContext().getBundleRegistry();
            view = DemoComponentFactory.createDemoWindow(stylesheetRegistry, bundleRegistry, i, params);
            FrameWindowPort port = view.getViewModel();
            port.setTitle(String.format(I18nUtils.getText(bundleRegistry, DemoBundle.Registrars.WINDOW_TITLE), i));
            getComponent().getComposer().addWindow(view);
            port.setVisible(true);
        }
        getComponent().getComposer().arrangeWindows(WindowArrangement.CASCADE);
        NodeUtils.requestFocus(view.getNode());
    }
}
