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

package com.techsenger.shellfx.demo;

import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.ShellContext;
import com.techsenger.shellfx.core.ShellView;
import com.techsenger.shellfx.core.page.PageParams;
import com.techsenger.shellfx.core.registries.StylesheetRegistry;
import com.techsenger.shellfx.core.tab.TabPort;
import com.techsenger.shellfx.core.window.FrameWindowParams;
import com.techsenger.shellfx.core.window.WindowContainerView;
import com.techsenger.shellfx.demo.area.DemoAreaParams;
import com.techsenger.shellfx.demo.area.DemoAreaView;
import com.techsenger.shellfx.demo.area.DemoAreaViewModel;
import com.techsenger.shellfx.demo.browser.BrowserMainTabParams;
import com.techsenger.shellfx.demo.browser.BrowserMainTabView;
import com.techsenger.shellfx.demo.browser.BrowserMainTabViewModel;
import com.techsenger.shellfx.demo.dialog.DemoDialogParams;
import com.techsenger.shellfx.demo.dialog.DemoDialogView;
import com.techsenger.shellfx.demo.dialog.DemoDialogViewModel;
import com.techsenger.shellfx.demo.dialogs.DialogsDialogParams;
import com.techsenger.shellfx.demo.dialogs.DialogsDialogView;
import com.techsenger.shellfx.demo.dialogs.DialogsDialogViewModel;
import com.techsenger.shellfx.demo.ide.IdeMainTabView;
import com.techsenger.shellfx.demo.ide.IdeMainTabViewModel;
import com.techsenger.shellfx.demo.mdi.DemoWindowView;
import com.techsenger.shellfx.demo.mdi.DemoWindowViewModel;
import com.techsenger.shellfx.demo.page.DemoPageView;
import com.techsenger.shellfx.demo.page.DemoPageViewModel;
import com.techsenger.shellfx.demo.page.PageDialogParams;
import com.techsenger.shellfx.demo.page.PageDialogView;
import com.techsenger.shellfx.demo.page.PageDialogViewModel;
import com.techsenger.shellfx.demo.page.PageTabParams;
import com.techsenger.shellfx.demo.page.PageTabView;
import com.techsenger.shellfx.demo.page.PageTabViewModel;
import com.techsenger.shellfx.demo.popup.DemoPopupParams;
import com.techsenger.shellfx.demo.popup.DemoPopupView;
import com.techsenger.shellfx.demo.popup.DemoPopupViewModel;
import com.techsenger.shellfx.demo.settings.SettingsDialogParams;
import com.techsenger.shellfx.demo.settings.SettingsDialogView;
import com.techsenger.shellfx.demo.settings.SettingsDialogViewModel;
import com.techsenger.shellfx.demo.shared.DockableTabParams;
import com.techsenger.shellfx.demo.shared.DockableTabView;
import com.techsenger.shellfx.demo.shared.DockableTabViewModel;
import com.techsenger.shellfx.demo.storage.DemoFileChooserDialogView;
import com.techsenger.shellfx.demo.storage.DemoFileChooserDialogViewModel;
import com.techsenger.shellfx.demo.storage.DemoFileStorage;
import com.techsenger.shellfx.demo.styles.DemoIcons;
import com.techsenger.shellfx.demo.styles.SetPageView;
import com.techsenger.shellfx.demo.styles.SetPageViewModel;
import com.techsenger.shellfx.demo.styles.StylesTabView;
import com.techsenger.shellfx.demo.styles.StylesTabViewModel;
import com.techsenger.shellfx.demo.styles.VariantPageView;
import com.techsenger.shellfx.demo.styles.VariantPageViewModel;
import com.techsenger.shellfx.layout.dockhost.DockHostConfig;
import com.techsenger.shellfx.layout.dockhost.DockHostParams;
import com.techsenger.shellfx.layout.dockhost.DockHostPort;
import com.techsenger.shellfx.layout.dockhost.DockHostView;
import com.techsenger.shellfx.layout.dockhost.DockHostViewModel;
import com.techsenger.shellfx.layout.dockhost.SideBarPolicy;
import com.techsenger.shellfx.layout.dockhost.TabDockPort;
import com.techsenger.shellfx.layout.dockhost.TabDockView;
import com.techsenger.shellfx.layout.tabhost.TabHostParams;
import com.techsenger.shellfx.layout.tabhost.TabHostView;
import com.techsenger.shellfx.layout.tabhost.TabHostViewModel;
import com.techsenger.shellfx.material.style.StyleClasses;
import com.techsenger.shellfx.material.tabpane.SlantedTabPanePro;
import com.techsenger.shellfx.storage.ui.StorageShellContext;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogParams;
import com.techsenger.tabpanepro.core.skin.DragAndDropContext;
import javafx.geometry.Insets;

/**
 * Creates the components of the demo, already initialized, so that the caller doesn't need to know how every view is
 * built: the components of the demo itself and the hosts of the platform configured for the demo.
 *
 * @author Pavel Castornii
 */
public final class DemoComponentFactory {

    /**
     * Creates the main tab of the browser-like application, which holds the demo area in a docking layout.
     *
     * @param shell the shell the tab belongs to
     * @param params the params of the tab
     * @return the initialized view
     */
    public static BrowserMainTabView<?> createBrowserMainTab(ShellView<?> shell, BrowserMainTabParams params) {
        var viewModel = new BrowserMainTabViewModel<>(params);
        var view = new BrowserMainTabView<>(viewModel, shell);
        view.initialize();
        return view;
    }

    /**
     * Creates the main tab of the IDE-like application, whose workspace is the dock host the tab is placed in.
     *
     * @param shell the shell the tab belongs to
     * @return the initialized view
     */
    public static IdeMainTabView<?> createIdeMainTab(ShellView<?> shell) {
        var viewModel = new IdeMainTabViewModel<>();
        var view = new IdeMainTabView<>(viewModel, shell);
        view.initialize();
        return view;
    }

    /**
     * Creates the area that showcases the windows, dialogs and popups of the two scopes and the dock host features.
     *
     * @param shell the shell the dialogs and popups of the window scope are opened in
     * @param container the container the dialogs and popups of the tab scope are opened in
     * @param dockHostPort the dock host the area is placed in
     * @param params the params of the area
     * @return the initialized view
     */
    public static DemoAreaView<?> createDemoArea(ShellView<?> shell, WindowContainerView<?> container,
            DockHostPort dockHostPort, DemoAreaParams params) {
        var viewModel = new DemoAreaViewModel<>(params);
        var view = new DemoAreaView<>(viewModel, shell, container, dockHostPort);
        view.initialize();
        return view;
    }

    /**
     * Creates the tab of the demo that can be moved between the tab docks of a docking layout.
     *
     * @param shell the shell the tab belongs to
     * @param params the params of the tab
     * @return the initialized view
     */
    public static DockableTabView createDockableTab(ShellView<?> shell, DockableTabParams params) {
        var viewModel = new DockableTabViewModel<>(params);
        var view = new DockableTabView(viewModel, shell);
        view.initialize();
        return view;
    }

    /**
     * Creates the tab that shows the styles of the controls, used by the application that shows only the styles.
     *
     * @param shell the shell the tab belongs to
     * @return the initialized view
     */
    public static StylesTabView<?> createStylesTab(ShellView<?> shell) {
        var viewModel = new StylesTabViewModel<>();
        var view = new StylesTabView<>(viewModel, shell);
        view.initialize();
        return view;
    }

    /**
     * Creates the page of the styles tab that shows the variants of the controls.
     *
     * @param params the params of the page
     * @param bundleRegistry the registry of the texts
     * @return the initialized view
     */
    public static VariantPageView<?> createVariantPage(PageParams params, BundleRegistry bundleRegistry) {
        var viewModel = new VariantPageViewModel<>(params, bundleRegistry);
        var view = new VariantPageView<>(viewModel);
        view.initialize();
        return view;
    }

    /**
     * Creates the page of the styles tab that shows the controls with the given style.
     *
     * @param styleName the name of the style the controls are shown with
     * @param params the params of the page
     * @param bundleRegistry the registry of the texts
     * @return the initialized view
     */
    public static SetPageView<?> createSetPage(String styleName, PageParams params, BundleRegistry bundleRegistry) {
        var viewModel = new SetPageViewModel<>(params, bundleRegistry);
        var view = new SetPageView<>(viewModel, styleName);
        view.initialize();
        return view;
    }

    /**
     * Creates the tab that shows the pages of the demo in a page host with a flat or a hierarchical menu.
     *
     * @param shell the shell the tab belongs to
     * @param params the params of the tab
     * @return the initialized view
     */
    public static PageTabView<?> createPageTab(ShellView<?> shell, PageTabParams params) {
        var viewModel = new PageTabViewModel<>(params);
        var view = new PageTabView<>(viewModel, shell);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that shows the pages of the demo in a page host with a flat or a hierarchical menu.
     *
     * @param context the context of the shell
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static PageDialogView<?> createPageDialog(ShellContext context, PageDialogParams params) {
        var viewModel = new PageDialogViewModel<>(params);
        var view = new PageDialogView<>(viewModel, context);
        view.initialize();
        return view;
    }

    /**
     * Creates the page of the demo that is shown by the page tab and the page dialog, with the given padding.
     *
     * @param padding the padding of the content of the page
     * @param params the params of the page
     * @return the initialized view
     */
    public static DemoPageView<?> createDemoPage(Insets padding, PageParams params) {
        var viewModel = new DemoPageViewModel<>(params);
        var view = new DemoPageView<>(viewModel, padding);
        view.initialize();
        return view;
    }

    /**
     * Creates the window of the demo, which shows one of the demo contents chosen by its index.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param bundleRegistry the registry of the texts
     * @param contentIndex the index of the content of the window
     * @param params the params of the window
     * @return the initialized view
     */
    public static DemoWindowView<?> createDemoWindow(StylesheetRegistry stylesheetRegistry,
            BundleRegistry bundleRegistry, int contentIndex, FrameWindowParams params) {
        var viewModel = new DemoWindowViewModel<>(params, contentIndex, bundleRegistry);
        var view = new DemoWindowView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog of the demo that is opened in the window or in the tab scope.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static DemoDialogView<?> createDemoDialog(StylesheetRegistry stylesheetRegistry,
            DemoDialogParams params) {
        var viewModel = new DemoDialogViewModel<>(params);
        var view = new DemoDialogView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    /**
     * Creates the popup of the demo that is opened in the window or in the tab scope.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the popup
     * @return the initialized view
     */
    public static DemoPopupView<?> createDemoPopup(StylesheetRegistry stylesheetRegistry, DemoPopupParams params) {
        var viewModel = new DemoPopupViewModel<>(params);
        var view = new DemoPopupView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that opens every ready-made dialog of the platform, including the storage ones.
     *
     * @param context the context of the shell, whose registries the dialog and the dialogs it opens use
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static DialogsDialogView<?> createDialogsDialog(StorageShellContext context, DialogsDialogParams params) {
        var viewModel = new DialogsDialogViewModel<>(params);
        var view = new DialogsDialogView<>(viewModel, context);
        view.initialize();
        return view;
    }

    /**
     * Creates the file chooser dialog that also shows the files of the given demo storage.
     *
     * @param context the context of the shell, whose registries the dialog and its places area use
     * @param demoStorage the demo storage the dialog shows
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static DemoFileChooserDialogView createDemoFileChooserDialog(StorageShellContext context,
            DemoFileStorage demoStorage, FileChooserDialogParams params) {
        var viewModel = new DemoFileChooserDialogViewModel(params, demoStorage);
        var view = new DemoFileChooserDialogView(viewModel, context);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that changes the settings of the application, such as the theme and the density.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static SettingsDialogView<?> createSettingsDialog(StylesheetRegistry stylesheetRegistry,
            SettingsDialogParams params) {
        var viewModel = new SettingsDialogViewModel<>(params);
        var view = new SettingsDialogView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    /**
     * Creates the workspace of the browser-like application: a host with slanted, draggable tabs whose header is shown
     * only while there are tabs.
     *
     * @param bundleRegistry the registry of the texts
     * @return the initialized view
     */
    public static TabHostView<?> createSlantedTabHost(BundleRegistry bundleRegistry) {
        var params = new TabHostParams(null, bundleRegistry);
        var viewModel = new TabHostViewModel<>(params);
        var view = new TabHostView<>(viewModel, SlantedTabPanePro::new) {
            @Override
            protected void build() {
                super.build();
                getNode().setDragAndDropContext(new DragAndDropContext());
                getNode().setTabDragEnabled(true);
                getNode().setTabDropEnabled(true);
                getNode().getStyleClass().add(StyleClasses.SIZE_L);
            }
        };
        viewModel.getComposer().tabCountProperty().addListener((ov, oldV, newV) ->
                viewModel.setTabHeaderVisible(newV.intValue() > 0));
        view.initialize();
        viewModel.setTabHeaderVisible(false);
        return view;
    }

    /**
     * Creates the dock host of the demo, whose tab docks can be minimized and dragged and whose bottom side bar always
     * exists.
     *
     * @param bundleRegistry the registry of the texts
     * @param config the config of the dock host
     * @return the initialized view
     */
    public static DockHostView<?> createDockHost(BundleRegistry bundleRegistry, DockHostConfig config) {
        var params = new DockHostParams(config, bundleRegistry);
        var viewModel = new DockHostViewModel<>(params);
        var view = new DockHostView<>(viewModel) {
            public class Composer extends DockHostView<?>.Composer {

                @Override
                public TabDockView<?> createTabDock() {
                    var tabDock = super.createTabDock();
                    TabDockPort port = tabDock.getViewModel();
                    port.setMinimizable(true);
                    port.setDraggable(true);
                    return tabDock;
                }
            }

            @Override
            protected DockHostView.Composer createComposer() {
                return new Composer();
            }
        };
        view.initialize();
        view.getComposer().setBottomBarPolicy(SideBarPolicy.EXISTS_ALWAYS);
        return view;
    }

    /**
     * Creates a tab dock of the given dock host, which can be minimized and dragged, and fills it with dockable tabs.
     *
     * @param shell the shell the tabs belong to
     * @param dockHost the dock host that creates the tab dock
     * @return the initialized view
     */
    public static TabDockView<?> createLeftTabDock(ShellView<?> shell, DockHostView<?> dockHost) {
        var leftTabDock = dockHost.getComposer().createTabDock();
        TabDockPort port = leftTabDock.getViewModel();
        port.setDraggable(true);
        port.setMinimizable(true);
        fillTabs(shell, leftTabDock);
        port.selectTab(0);
        return leftTabDock;
    }

    private static void fillTabs(ShellView<?> shell, TabDockView<?> tabDock) {
        for (var i = 0; i < 10; i++) {
            var tabParams = new DockableTabParams(null, i + 1);
            var tabView = createDockableTab(shell, tabParams);
            if (i % 5 == 0) {
                TabPort port = tabView.getViewModel();
                port.setIcon(DemoIcons.ROCKET);
            }
            tabDock.getComposer().addTab(tabView);
        }
    }

    private DemoComponentFactory() {
        // empty
    }
}
