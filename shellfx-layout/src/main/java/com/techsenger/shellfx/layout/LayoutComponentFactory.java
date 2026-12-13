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

package com.techsenger.shellfx.layout;

import com.techsenger.shellfx.core.page.PageDescriptor;
import com.techsenger.shellfx.core.page.TreePageDescriptor;
import com.techsenger.shellfx.layout.dockhost.DockHostParams;
import com.techsenger.shellfx.layout.dockhost.DockHostView;
import com.techsenger.shellfx.layout.dockhost.DockHostViewModel;
import com.techsenger.shellfx.layout.dockhost.SideBarParams;
import com.techsenger.shellfx.layout.dockhost.SideBarView;
import com.techsenger.shellfx.layout.dockhost.SideBarViewModel;
import com.techsenger.shellfx.layout.dockhost.TabPopupParams;
import com.techsenger.shellfx.layout.dockhost.TabPopupView;
import com.techsenger.shellfx.layout.dockhost.TabPopupViewModel;
import com.techsenger.shellfx.layout.pagehost.FindPanelParams;
import com.techsenger.shellfx.layout.pagehost.FindPanelView;
import com.techsenger.shellfx.layout.pagehost.FindPanelViewModel;
import com.techsenger.shellfx.layout.pagehost.PageHostParams;
import com.techsenger.shellfx.layout.pagehost.PageHostView;
import com.techsenger.shellfx.layout.pagehost.PageHostViewModel;
import com.techsenger.shellfx.layout.pagehost.TreePageHostParams;
import com.techsenger.shellfx.layout.pagehost.TreePageHostView;
import com.techsenger.shellfx.layout.pagehost.TreePageHostViewModel;
import com.techsenger.shellfx.layout.tabhost.TabHostParams;
import com.techsenger.shellfx.layout.tabhost.TabHostView;
import com.techsenger.shellfx.layout.tabhost.TabHostViewModel;
import com.techsenger.tabpanepro.core.TabPanePro;
import java.util.function.Supplier;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeView;
import javafx.util.Callback;

/**
 * Creates the components of this module with their default view models and views, already initialized, so that the
 * caller doesn't need to know how every view is built. A composer may use it in its {@code create*} methods.
 *
 * @author Pavel Castornii
 */
public final class LayoutComponentFactory {

    /**
     * Creates the host of tabs with the regular tab pane.
     *
     * @param params the params of the host
     * @return the initialized view
     */
    public static TabHostView<?> createTabHost(TabHostParams params) {
        var viewModel = new TabHostViewModel<>(params);
        var view = new TabHostView<>(viewModel);
        view.initialize();
        return view;
    }

    /**
     * Creates the host of tabs whose tab pane is created by the given factory, which chooses the look of the tabs.
     *
     * @param tabPaneFactory the factory of the tab pane of the host
     * @param params the params of the host
     * @return the initialized view
     */
    public static TabHostView<?> createTabHost(Supplier<? extends TabPanePro> tabPaneFactory, TabHostParams params) {
        var viewModel = new TabHostViewModel<>(params);
        var view = new TabHostView<>(viewModel, tabPaneFactory);
        view.initialize();
        return view;
    }

    /**
     * Creates the docking layout, which arranges tab docks and an optional main area and keeps the side bars.
     *
     * @param params the params of the dock host
     * @return the initialized view
     */
    public static DockHostView<?> createDockHost(DockHostParams params) {
        var viewModel = new DockHostViewModel<>(params);
        var view = new DockHostView<>(viewModel);
        view.initialize();
        return view;
    }

    /**
     * Creates the side bar of a dock host, which shows the tab docks that are minimized to one of its sides.
     *
     * @param dockHost the dock host the bar belongs to
     * @param params the params of the bar
     * @return the initialized view
     */
    public static SideBarView<?> createSideBar(DockHostView<?> dockHost, SideBarParams params) {
        var viewModel = new SideBarViewModel<>(params);
        var view = new SideBarView<>(viewModel, dockHost);
        view.initialize();
        return view;
    }

    /**
     * Creates the popup of a side bar, which previews a tab of a minimized tab dock and lets its size be changed.
     *
     * @param sideBar the side bar the popup belongs to
     * @param params the params of the popup
     * @return the initialized view
     */
    public static TabPopupView<?> createTabPopup(SideBarView<?> sideBar, TabPopupParams params) {
        var viewModel = new TabPopupViewModel<>(params);
        var view = new TabPopupView<>(viewModel, sideBar);
        view.initialize();
        return view;
    }

    /**
     * Creates the host of pages with a flat menu, whose cells are the default ones.
     *
     * @param params the params of the host
     * @return the initialized view
     */
    public static PageHostView<?> createPageHost(PageHostParams params) {
        var viewModel = new PageHostViewModel<>(params);
        var view = new PageHostView<>(viewModel);
        view.initialize();
        return view;
    }

    /**
     * Creates the host of pages with a flat menu, whose cells are created by the given factory.
     *
     * @param cellFactory the factory of the cells of the menu
     * @param params the params of the host
     * @return the initialized view
     */
    public static PageHostView<?> createPageHost(
            Callback<ListView<PageDescriptor>, ListCell<PageDescriptor>> cellFactory, PageHostParams params) {
        var viewModel = new PageHostViewModel<>(params);
        var view = new PageHostView<>(viewModel, cellFactory);
        view.initialize();
        return view;
    }

    /**
     * Creates the host of pages with a hierarchical menu, whose cells are the default ones.
     *
     * @param params the params of the host
     * @return the initialized view
     */
    public static TreePageHostView<?> createTreePageHost(TreePageHostParams params) {
        var viewModel = new TreePageHostViewModel<>(params);
        var view = new TreePageHostView<>(viewModel);
        view.initialize();
        return view;
    }

    /**
     * Creates the host of pages with a hierarchical menu, whose cells are created by the given factory.
     *
     * @param cellFactory the factory of the cells of the menu
     * @param params the params of the host
     * @return the initialized view
     */
    public static TreePageHostView<?> createTreePageHost(
            Callback<TreeView<TreePageDescriptor>, TreeCell<TreePageDescriptor>> cellFactory,
            TreePageHostParams params) {
        var viewModel = new TreePageHostViewModel<>(params);
        var view = new TreePageHostView<>(viewModel, cellFactory);
        view.initialize();
        return view;
    }

    /**
     * Creates the panel that finds a text in the pages of a page host and is placed at the bottom of the host.
     *
     * @param params the params of the panel
     * @return the initialized view
     */
    public static FindPanelView<?> createFindPanel(FindPanelParams params) {
        var viewModel = new FindPanelViewModel<>(params);
        var view = new FindPanelView<>(viewModel);
        view.initialize();
        return view;
    }

    private LayoutComponentFactory() {
        // empty
    }
}
