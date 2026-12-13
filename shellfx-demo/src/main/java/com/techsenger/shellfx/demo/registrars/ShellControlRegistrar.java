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

import com.techsenger.annotations.Nullable;
import com.techsenger.patternfx.mvvm.ChildView;
import com.techsenger.patternfx.mvvm.ParentView;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.i18n.TextKey;
import com.techsenger.shellfx.core.ShellView;
import com.techsenger.shellfx.core.registrars.AbstractControlRegistrar;
import com.techsenger.shellfx.core.registries.SimpleControlProvider;
import com.techsenger.shellfx.core.registries.SimpleGroupProvider;
import com.techsenger.shellfx.core.window.WindowArrangement;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.core.window.WindowView;
import com.techsenger.shellfx.demo.ApplicationType;
import com.techsenger.shellfx.demo.area.DemoAreaPort;
import com.techsenger.shellfx.demo.i18n.DemoBundle;
import com.techsenger.shellfx.demo.page.PageMenuType;
import com.techsenger.shellfx.demo.slots.ShellSlots;
import com.techsenger.shellfx.material.menu.DynamicMenu;
import com.techsenger.shellfx.storage.base.registries.FileStorageRegistry;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;

/**
 * Registers the control of every menu and item the demo application contributes, gated by
 * {@link ApplicationType}; where the menus and groups sit is set by {@link ShellSlotRegistrar}.
 *
 * @author Pavel Castornii
 */
public class ShellControlRegistrar extends AbstractControlRegistrar {

    /**
     * Returns the area port of the component that has focus or of its nearest ancestor that has one, {@code null} if
     * there is none, for example while the focus is in the main menu.
     */
    private static ObservableValue<@Nullable DemoAreaPort> observeAreaPort(ShellView<?> view) {
        return view.getComposer().focusedProperty().map(focused -> {
            ParentView<?> current = focused;
            while (current != null) {
                if (current.getViewModel() instanceof DemoAreaPort port) {
                    return port;
                }
                if (current instanceof WindowView<?> window
                        && window.getViewModel().getWindowType() == WindowType.TOP_LEVEL) {
                    return null; // a top-level window has no parent in the tree
                }
                current = current instanceof ChildView<?> child ? child.getComposer().getParent() : null;
            }
            return null;
        });
    }

    private final ApplicationType appType;

    private final ShellView<?> shell;

    private final FileStorageRegistry storageRegistry;

    public ShellControlRegistrar(ApplicationType appType, ShellView<?> shell, FileStorageRegistry storageRegistry) {
        super(shell.getContext().getControlRegistry());
        this.storageRegistry = storageRegistry;

        this.appType = appType;
        this.shell = shell;
    }

    @Override
    public void register() {
        registerMainMenu();
        if (appType != ApplicationType.STYLES_ONLY) {
            registerFileMenu();
            if (appType != ApplicationType.MDI) {
                registerMainTabItem();
                registerPageTabItem();
                registerTreePageTabItem();
            }
            registerDialogsItem();
            registerDevToolsItem();
            registerSettingsItem();
            registerExitItem();
        }
        if (appType == ApplicationType.BROWSER || appType == ApplicationType.IDE) {
            registerExtraMenu();
            registerFooItem();
            registerBarItem();
        }
        if (appType == ApplicationType.MDI) {
            registerWindowMenu();
            registerWindowsItem();
            registerCascadeItem();
            registerTileVerticalItem();
            registerTileHorizontalItem();
            registerTileGridItem();
        }
    }

    protected void registerFileMenu() {
        register(ShellSlots.FileMenu.MENU,
                () -> new SimpleControlProvider<>(new DynamicMenu(getText(DemoBundle.Registrars.FILE))));
        register(ShellSlots.FileMenu.DEMO_GROUP, SimpleGroupProvider::new);
        register(ShellSlots.FileMenu.APPEARANCE_GROUP, SimpleGroupProvider::new);
        register(ShellSlots.FileMenu.LAST_GROUP, SimpleGroupProvider::new);
    }

    protected void registerMainTabItem() {
        register(ShellSlots.FileMenu.DEMO_GROUP, 100,
                () -> new SimpleControlProvider<>(new MenuItem(getText(DemoBundle.Registrars.MAIN_TAB))) {

            @Override
            public void initialize(ShellView<?> v) {
                super.initialize(v);
                getControl().setOnAction(new MainTabItemHandler(shell));
            }
        });
    }

    protected void registerPageTabItem() {
        register(ShellSlots.FileMenu.DEMO_GROUP, 200,
                () -> new SimpleControlProvider<>(new MenuItem(getText(DemoBundle.Registrars.PAGE_TAB))) {

            @Override
            public void initialize(ShellView<?> v) {
                super.initialize(v);
                getControl().setOnAction(new PageItemHandler(shell, PageMenuType.FLAT));
            }
        });
    }

    protected void registerTreePageTabItem() {
        register(ShellSlots.FileMenu.DEMO_GROUP, 250,
                () -> new SimpleControlProvider<>(new MenuItem(getText(DemoBundle.Registrars.TREE_PAGE_TAB))) {

            @Override
            public void initialize(ShellView<?> v) {
                super.initialize(v);
                getControl().setOnAction(new PageItemHandler(shell, PageMenuType.TREE));
            }
        });
    }

    protected void registerDialogsItem() {
        register(ShellSlots.FileMenu.DEMO_GROUP, 300,
                () -> new SimpleControlProvider<>(new MenuItem(getText(DemoBundle.Registrars.DIALOGS))) {

            @Override
            public void initialize(ShellView<?> v) {
                super.initialize(v);
                getControl().setOnAction(new DialogsItemHandler(shell, storageRegistry));
            }
        });
    }

    protected void registerDevToolsItem() {
        register(ShellSlots.FileMenu.DEMO_GROUP, 400, () -> new SimpleControlProvider<>(new MenuItem("DevTools")) {

            @Override
            public void initialize(ShellView<?> v) {
                super.initialize(v);
                getControl().setOnAction(new DevToolsItemHandler(shell));
            }
        });
    }

    protected void registerMainMenu() {
        register(ShellSlots.MAIN_MENU, () -> new SimpleControlProvider<>(new MenuBar()));
    }

    protected void registerSettingsItem() {
        register(ShellSlots.FileMenu.APPEARANCE_GROUP, 100,
                () -> new SimpleControlProvider<>(new MenuItem(getText(DemoBundle.Registrars.SETTINGS))) {

            @Override
            public void initialize(ShellView<?> v) {
                super.initialize(v);
                getControl().setOnAction(new SettingsItemHandler(shell));
            }
        });
    }

    protected void registerExitItem() {
        register(ShellSlots.FileMenu.LAST_GROUP, 100,
                () -> new SimpleControlProvider<>(new MenuItem(getText(DemoBundle.Registrars.EXIT))) {

            @Override
            public void initialize(ShellView<?> v) {
                super.initialize(v);
                getControl().setAccelerator(new KeyCodeCombination(KeyCode.Q, KeyCombination.CONTROL_DOWN));
                getControl().setOnAction(new ExitItemHandler(shell));
            }
        });
    }

    protected void registerExtraMenu() {
        // the extra menu is shown while a demo component has focus and at least one of its items is visible
        register(ShellSlots.ExtraMenu.MENU, () -> new SimpleControlProvider<ShellView<?>, DynamicMenu>(
                new DynamicMenu(getText(DemoBundle.Registrars.EXTRA))) {

            private ObservableValue<Boolean> demoPort;

            @Override
            public void initialize(ShellView<?> v) {
                super.initialize(v);
                demoPort = observeAreaPort(v).map(port -> true).orElse(false);
                getControl().addVisibleCondition(demoPort);
            }

            @Override
            public void deinitialize(ShellView<?> v) {
                super.deinitialize(v);
                getControl().removeVisibleCondition(demoPort);
            }
        });
        register(ShellSlots.ExtraMenu.FOO_GROUP, SimpleGroupProvider::new);
        register(ShellSlots.ExtraMenu.BAR_GROUP, SimpleGroupProvider::new);
    }

    /**
     * Foo item will be in the foo group.
     */
    protected void registerFooItem() {
        register(ShellSlots.ExtraMenu.FOO_GROUP, 100, () -> new SimpleControlProvider<>(new MenuItem("_Foo")) {

            @Override
            public void initialize(ShellView<?> v) {
                super.initialize(v);
                getControl().setAccelerator(new KeyCodeCombination(KeyCode.A, KeyCombination.CONTROL_DOWN));
                getControl().disableProperty().bind(observeAreaPort(v).flatMap(DemoAreaPort::fooDisabledProperty));
                getControl().setOnAction(e -> System.out.println("Foo Item"));
            }

            @Override
            public void deinitialize(ShellView<?> v) {
                super.deinitialize(v);
                getControl().disableProperty().unbind();
            }
        });
    }

    /**
     * Bar item will be in the bar group.
     */
    protected void registerBarItem() {
        register(ShellSlots.ExtraMenu.BAR_GROUP, 100, () -> new SimpleControlProvider<>(new MenuItem("_Bar")) {

            @Override
            public void initialize(ShellView<?> v) {
                super.initialize(v);
                getControl().setAccelerator(new KeyCodeCombination(KeyCode.B, KeyCombination.CONTROL_DOWN));
                getControl().visibleProperty().bind(observeAreaPort(v).flatMap(DemoAreaPort::barIncludedProperty));
                getControl().disableProperty().bind(observeAreaPort(v).flatMap(DemoAreaPort::barDisabledProperty));
                getControl().setOnAction(e -> System.out.println("Bar Item"));
            }

            @Override
            public void deinitialize(ShellView<?> v) {
                super.deinitialize(v);
                getControl().visibleProperty().unbind();
                getControl().disableProperty().unbind();
            }
        });
    }

    protected void registerWindowMenu() {
        register(ShellSlots.WindowMenu.MENU,
                () -> new SimpleControlProvider<>(new DynamicMenu(getText(DemoBundle.Registrars.WINDOW))));
        register(ShellSlots.WindowMenu.DEFAULT_GROUP, SimpleGroupProvider::new);
        register(ShellSlots.WindowMenu.ARRANGEMENT_GROUP, SimpleGroupProvider::new);
    }

    protected void registerWindowsItem() {
        register(ShellSlots.WindowMenu.DEFAULT_GROUP, 0,
                () -> new SimpleControlProvider<>(new MenuItem(getText(DemoBundle.Registrars.CREATE_WINDOWS))) {

            @Override
            public void initialize(ShellView<?> v) {
                super.initialize(v);
                getControl().setOnAction(new WindowsItemHandler(shell));
            }
        });
    }

    protected void registerCascadeItem() {
        register(ShellSlots.WindowMenu.ARRANGEMENT_GROUP, 0,
                () -> new SimpleControlProvider<>(new MenuItem(getText(DemoBundle.Registrars.CASCADE))) {

            @Override
            public void initialize(ShellView<?> v) {
                super.initialize(v);
                getControl().setOnAction(e -> shell.getComposer().arrangeWindows(WindowArrangement.CASCADE));
            }
        });
    }

    protected void registerTileVerticalItem() {
        register(ShellSlots.WindowMenu.ARRANGEMENT_GROUP, 100,
                () -> new SimpleControlProvider<>(new MenuItem(getText(DemoBundle.Registrars.TILE_VERTICALLY))) {

            @Override
            public void initialize(ShellView<?> v) {
                super.initialize(v);
                getControl().setOnAction(e -> shell.getComposer().arrangeWindows(WindowArrangement.TILE_VERTICAL));
            }
        });
    }

    protected void registerTileHorizontalItem() {
        register(ShellSlots.WindowMenu.ARRANGEMENT_GROUP, 200,
                () -> new SimpleControlProvider<>(new MenuItem(getText(DemoBundle.Registrars.TILE_HORIZONTALLY))) {

            @Override
            public void initialize(ShellView<?> v) {
                super.initialize(v);
                getControl().setOnAction(e -> shell.getComposer().arrangeWindows(WindowArrangement.TILE_HORIZONTAL));
            }
        });
    }

    protected void registerTileGridItem() {
        register(ShellSlots.WindowMenu.ARRANGEMENT_GROUP, 300,
                () -> new SimpleControlProvider<>(new MenuItem(getText(DemoBundle.Registrars.TILE_GRID))) {

            @Override
            public void initialize(ShellView<?> v) {
                super.initialize(v);
                getControl().setOnAction(e -> shell.getComposer().arrangeWindows(WindowArrangement.TILE_GRID));
            }
        });
    }

    private String getText(TextKey key) {
        return I18nUtils.getText(shell.getContext().getBundleRegistry(), key);
    }
}
