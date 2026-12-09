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

package com.techsenger.shellfx.devtools;

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.core.ShellView;
import com.techsenger.shellfx.core.registries.StylesheetRegistry;
import com.techsenger.shellfx.core.window.WindowContainerView;
import com.techsenger.shellfx.devtools.component.ComponentTabParams;
import com.techsenger.shellfx.devtools.component.ComponentTabView;
import com.techsenger.shellfx.devtools.component.ComponentTabViewModel;
import com.techsenger.shellfx.devtools.environment.EnvironmentTabParams;
import com.techsenger.shellfx.devtools.environment.EnvironmentTabView;
import com.techsenger.shellfx.devtools.environment.EnvironmentTabViewModel;
import com.techsenger.shellfx.devtools.event.EventTabParams;
import com.techsenger.shellfx.devtools.event.EventTabView;
import com.techsenger.shellfx.devtools.event.EventTabViewModel;
import com.techsenger.shellfx.devtools.event.EventToolBarParams;
import com.techsenger.shellfx.devtools.event.EventToolBarView;
import com.techsenger.shellfx.devtools.event.EventToolBarViewModel;
import com.techsenger.shellfx.devtools.node.EditorDialogParams;
import com.techsenger.shellfx.devtools.node.EnumEditorDialogView;
import com.techsenger.shellfx.devtools.node.EnumEditorDialogViewModel;
import com.techsenger.shellfx.devtools.node.InsetEditorDialogView;
import com.techsenger.shellfx.devtools.node.InsetEditorDialogViewModel;
import com.techsenger.shellfx.devtools.node.NodeTabParams;
import com.techsenger.shellfx.devtools.node.NodeTabView;
import com.techsenger.shellfx.devtools.node.NodeTabViewModel;
import com.techsenger.shellfx.devtools.node.TextEditorDialogView;
import com.techsenger.shellfx.devtools.node.TextEditorDialogViewModel;
import com.techsenger.shellfx.devtools.node.ViewerDialogParams;
import com.techsenger.shellfx.devtools.node.ViewerDialogView;
import com.techsenger.shellfx.devtools.node.ViewerDialogViewModel;
import com.techsenger.shellfx.devtools.stylesheet.StylesheetTabParams;
import com.techsenger.shellfx.devtools.stylesheet.StylesheetTabView;
import com.techsenger.shellfx.devtools.stylesheet.StylesheetTabViewModel;

/**
 * Creates the components of this module with their default view models and views, already initialized, so that the
 * caller doesn't need to know how every view is built. A composer may use it in its {@code create*} methods.
 *
 * @author Pavel Castornii
 */
public final class DevToolsComponentFactory {

    /**
     * Creates the tab dock that holds the tabs of the devtools and can be placed in any layout.
     *
     * @param shell the shell whose components and nodes are inspected
     * @param windowContainer the container of the dialogs of the tabs, or {@code null} if the dock opens none
     * @param params the params of the dock
     * @return the initialized view
     */
    public static DevToolsTabDockView<?> createDevToolsTabDock(ShellView<?> shell,
            @Nullable WindowContainerView<?> windowContainer, DevToolsTabDockParams params) {
        var viewModel = new DevToolsTabDockViewModel<>(params);
        var view = new DevToolsTabDockView<>(viewModel, shell, windowContainer);
        view.initialize();
        return view;
    }

    /**
     * Creates the top-level window of the devtools, which inspects the given shell in a separate stage.
     *
     * @param shell the shell whose components and nodes are inspected
     * @param params the params of the window
     * @return the initialized view
     */
    public static DevToolsWindowView<?> createDevToolsWindow(ShellView<?> shell, DevToolsWindowParams params) {
        var viewModel = new DevToolsWindowViewModel<>(params);
        var view = new DevToolsWindowView<>(viewModel, shell);
        view.initialize();
        return view;
    }

    /**
     * Creates the tab that shows the tree of the components and the properties and classes of the selected one.
     *
     * @param shell the shell whose components are inspected
     * @param windowContainer the container of the dialogs of the tab, or {@code null} if it opens none
     * @param params the params of the tab
     * @return the initialized view
     */
    public static ComponentTabView<?> createComponentTab(ShellView<?> shell,
            @Nullable WindowContainerView.Composer windowContainer, ComponentTabParams params) {
        var viewModel = new ComponentTabViewModel<>(params);
        var view = new ComponentTabView<>(viewModel, shell, windowContainer);
        view.initialize();
        return view;
    }

    /**
     * Creates the tab that shows the scene graph and the properties of the selected node, which can be edited.
     *
     * @param shell the shell whose nodes are inspected
     * @param windowContainer the container of the dialogs of the tab, or {@code null} if it opens none
     * @param params the params of the tab
     * @return the initialized view
     */
    public static NodeTabView<?> createNodeTab(ShellView<?> shell,
            @Nullable WindowContainerView.Composer windowContainer, NodeTabParams params) {
        var viewModel = new NodeTabViewModel<>(params);
        var view = new NodeTabView<>(viewModel, shell, windowContainer);
        view.initialize();
        return view;
    }

    /**
     * Creates the tab that records the events of the nodes, with or without filters.
     *
     * @param shell the shell whose events are recorded
     * @param params the params of the tab
     * @return the initialized view
     */
    public static EventTabView<?> createEventTab(ShellView<?> shell, EventTabParams params) {
        var viewModel = new EventTabViewModel<>(params);
        var view = new EventTabView<>(viewModel, shell);
        view.initialize();
        return view;
    }

    /**
     * Creates the tool bar of the event tab, which finds the recorded events and sets the filters of the recording.
     *
     * @param params the params of the tool bar
     * @return the initialized view
     */
    public static EventToolBarView<?> createEventToolBar(EventToolBarParams params) {
        var viewModel = new EventToolBarViewModel<>(params);
        var view = new EventToolBarView<>(viewModel);
        view.initialize();
        return view;
    }

    /**
     * Creates the tab that shows which stylesheets are applied to the nodes of the scene.
     *
     * @param shell the shell whose stylesheets are inspected
     * @param params the params of the tab
     * @return the initialized view
     */
    public static StylesheetTabView<?> createStylesheetTab(ShellView<?> shell, StylesheetTabParams params) {
        var viewModel = new StylesheetTabViewModel<>(params);
        var view = new StylesheetTabView<>(viewModel, shell);
        view.initialize();
        return view;
    }

    /**
     * Creates the tab that shows the platform settings, the system properties and the environment variables.
     *
     * @param shell the shell the tab belongs to
     * @param windowContainer the container of the dialogs of the tab, or {@code null} if it opens none
     * @param params the params of the tab
     * @return the initialized view
     */
    public static EnvironmentTabView<?> createEnvironmentTab(ShellView<?> shell,
            @Nullable WindowContainerView.Composer windowContainer, EnvironmentTabParams params) {
        var viewModel = new EnvironmentTabViewModel<>(params);
        var view = new EnvironmentTabView<>(viewModel, shell, windowContainer);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that shows the full value of a property, which is too long for the table of the properties.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static ViewerDialogView<?> createViewerDialog(StylesheetRegistry stylesheetRegistry,
            ViewerDialogParams params) {
        var viewModel = new ViewerDialogViewModel<>(params);
        var view = new ViewerDialogView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that edits a property whose value can be represented as a text.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static TextEditorDialogView<?> createTextEditorDialog(StylesheetRegistry stylesheetRegistry,
            EditorDialogParams params) {
        var viewModel = new TextEditorDialogViewModel<>(params);
        var view = new TextEditorDialogView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that edits a property whose value is a constant of an enumeration.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static EnumEditorDialogView<?> createEnumEditorDialog(StylesheetRegistry stylesheetRegistry,
            EditorDialogParams params) {
        var viewModel = new EnumEditorDialogViewModel<>(params);
        var view = new EnumEditorDialogView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that edits a property whose value is the insets of a node.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static InsetEditorDialogView<?> createInsetEditorDialog(StylesheetRegistry stylesheetRegistry,
            EditorDialogParams params) {
        var viewModel = new InsetEditorDialogViewModel<>(params);
        var view = new InsetEditorDialogView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    private DevToolsComponentFactory() {
        // empty
    }
}
