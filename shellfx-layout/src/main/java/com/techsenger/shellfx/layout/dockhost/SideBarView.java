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

package com.techsenger.shellfx.layout.dockhost;

import atlantafx.base.theme.Styles;
import com.techsenger.annotations.Nullable;
import com.techsenger.annotations.Unmodifiable;
import com.techsenger.shellfx.base.icon.Icon;
import com.techsenger.shellfx.core.area.AbstractAreaView;
import com.techsenger.shellfx.core.tab.TabView;
import com.techsenger.shellfx.layout.LayoutComponentFactory;
import com.techsenger.shellfx.layout.style.LayoutIcons;
import com.techsenger.shellfx.material.icon.FontIconView;
import com.techsenger.shellfx.material.icon.IconViewBox;
import com.techsenger.shellfx.material.style.StyleClasses;
import com.techsenger.tabpanepro.core.TabPanePro;
import com.techsenger.tabpanepro.core.skin.TabHeaderAreaPolicy;
import com.techsenger.tabpanepro.core.skin.TabPaneProSkin;
import com.techsenger.toolkit.fx.value.ValueUtils;
import java.util.List;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import static javafx.geometry.Side.BOTTOM;
import static javafx.geometry.Side.LEFT;
import static javafx.geometry.Side.RIGHT;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;

/**
 *
 * @author Pavel Castornii
 */
public class SideBarView<VM extends SideBarViewModel<?>> extends AbstractAreaView<VM> {

    private static final class RestoreTab extends Tab {

        private final TabDockView<?> tabDock;

        RestoreTab(TabDockView<?> tabDock) {
            this.tabDock = tabDock;
        }

        public TabDockView<?> getTabDock() {
            return tabDock;
        }
    }

    /**
     * The form a minimized tab takes in the bar: its title and icon without the content. The original tab is the
     * tab that was minimized.
     */
    private static final class MinimizedTab extends Tab {

        private final TabView<?> originalTab;

        private final IconViewBox iconViewBox = new IconViewBox();

        private final ChangeListener<Icon<?>> iconListener;

        MinimizedTab(TabView<?> originalTab) {
            this.originalTab = originalTab;
            originalTab.getNode().getProperties().put(MINIMIZED_TAB_KEY, this);
            textProperty().bind(originalTab.getViewModel().titleProperty());
            this.iconListener = (ov, oldV, newV) -> updateIcon(newV);
            ValueUtils.callAndAddListener(originalTab.getViewModel().iconProperty(), this.iconListener);
        }

        public TabView<?> getOriginalTab() {
            return originalTab;
        }

        private void updateIcon(@Nullable Icon<?> icon) {
            this.iconViewBox.setIcon(icon);
            // an empty icon box would still add the gap between the graphic and the text
            setGraphic(icon == null ? null : this.iconViewBox);
        }

        public void deinit() {
            textProperty().unbind();
            getOriginalTab().getViewModel().iconProperty().removeListener(this.iconListener);
            getOriginalTab().getNode().getProperties().remove(MINIMIZED_TAB_KEY);
        }
    }

    private final class RestoreTabHeaderSkin extends TabPaneProSkin.TabHeaderSkin {

        RestoreTabHeaderSkin(TabPaneProSkin.TabHeaderContext context) {
            super(context);
        }
    }

    private final class MinimizedTabHeaderSkin extends TabPaneProSkin.TabHeaderSkin {

        MinimizedTabHeaderSkin(TabPaneProSkin.TabHeaderContext context) {
            super(context);
            addEventHandler(MouseEvent.MOUSE_ENTERED, (e) -> {
                if (isReady()) {
                    var minimizedTab = ((MinimizedTab) context.getTab());
                    if (!getComposer().isShownInPopup(minimizedTab)) {
                        if (getComposer().getPopup() == null) {
                            getComposer().openPopup();
                        }
                        getComposer().addTabToPopup(minimizedTab);
                    }
                }
            });
            addEventHandler(MouseEvent.MOUSE_EXITED, (e) -> {
                var popup = getComposer().getPopup();
                if (isReady() && popup != null && popup.getComposer().getTabs().size() > 1) {
                    getComposer().removeLastTabFromPopup();
                }
            });
            addEventFilter(MouseEvent.MOUSE_PRESSED, (e) -> {
                MinimizedTab minimizedTab = (MinimizedTab) getContext().getTab();
                if (minimizedTab.isSelected()) {
                    // there is one open tabs
                    tabPane.getSelectionModel().selectFirst();
                    e.consume();
                } else {
                    if (getComposer().getPopup() == null) {
                        getComposer().openPopup();
                        getComposer().addTabToPopup(minimizedTab);
                    } else {
                        // there are two open tabs
                        getComposer().removeOtherTabFromPopup(minimizedTab.getOriginalTab());
                    }
                }
            });
        }

        private boolean isReady() {
            return this.getAnimationState() == TabPaneProSkin.TabAnimationState.NONE;
        }
    }

    private static final Object MINIMIZED_TAB_KEY = new Object();

    public class Composer extends AbstractAreaView<VM>.Composer implements SideBarComposer {

        private final SideBarView<VM> view = SideBarView.this;

        private DockHostView<?> dockHost;

        private final ObservableList<TabDockView<?>> modifiableTabDocks = FXCollections.observableArrayList();

        private final @Unmodifiable ObservableList<TabDockView<?>> tabDocks =
                FXCollections.unmodifiableObservableList(modifiableTabDocks);

        /**
         * Returns an unmodifiable list of minimized tab docks.
         *
         * @return
         */
        @Override
        public @Unmodifiable List<TabDockPort> getTabDockPorts() {
            return getTabDocks().stream()
                    .map(t -> (TabDockPort) t.getViewModel())
                    .toList();
        }

        public TabPopupPort getPopupPort() {
            var popup = getPopup();
            if (popup != null) {
                return popup.getViewModel();
            } else {
                return null;
            }
        }

        public DockHostPort getLayoutPort() {
            return this.dockHost == null ? null : this.dockHost.getViewModel();
        }

        public @Unmodifiable ObservableList<TabDockView<?>> getTabDocks() {
            return tabDocks;
        }

        protected DockHostView<?> getDockHost() {
            return dockHost;
        }

        protected void openPopup() {
            var side = view.getViewModel().getSide();
            var config = view.getViewModel().getConfig();
            var params = new TabPopupParams(config.getPopup(), side, dockHost.getViewModel());
            var v = LayoutComponentFactory.createTabPopup(view, params);
            dockHost.getComposer().addTabPopup(v);
        }

        /**
         * Removes all tabs from the popup, closes it and resets the selection of the bar. Does nothing if there is
         * no popup.
         */
        protected void closePopup() {
            var popup = getPopup();
            if (popup != null) {
                var popupComposer = popup.getComposer();
                List.copyOf(popupComposer.getTabs()).forEach(popupComposer::removeTab);
                dockHost.getComposer().closeTabPopup(view.getViewModel().getSide());
                view.tabPane.getSelectionModel().selectFirst(); // resetting selection
            }
        }

        /**
         * Adds the tab to the open popup. The popup shows at most two tabs: the pinned one and one more, so the tab
         * that is not pinned is removed from it first.
         *
         * @param minimizedTab the tab of the bar whose original tab is added
         */
        protected void addTabToPopup(MinimizedTab minimizedTab) {
            var popupComposer = getPopup().getComposer();
            var tabs = popupComposer.getTabs();
            if (tabs.size() == 1) {
                var otherTab = tabs.get(0);
                if (!getMinimizedTab(otherTab).isSelected()) {
                    popupComposer.removeTab(otherTab);
                }
            } else if (tabs.size() == 2) {
                popupComposer.removeTab(tabs.get(1));
            }
            popupComposer.addTab(minimizedTab.getOriginalTab());
        }

        protected void removeLastTabFromPopup() {
            var popupComposer = getPopup().getComposer();
            var tabs = popupComposer.getTabs();
            if (!tabs.isEmpty()) {
                popupComposer.removeTab(tabs.get(tabs.size() - 1));
            }
        }

        /**
         * Leaves the given tab in the popup if there are two tabs in it.
         *
         * @param tab the tab to keep
         */
        protected void removeOtherTabFromPopup(TabView<?> tab) {
            var popupComposer = getPopup().getComposer();
            var tabs = popupComposer.getTabs();
            if (tabs.size() > 1) {
                var tab0 = tabs.get(0);
                popupComposer.removeTab(tab0 != tab ? tab0 : tabs.get(1));
            }
        }

        /**
         * Closes the popup and restores the minimized tab dock in the layout. The tab dock leaves the bar, and the
         * layout may hide the bar then.
         *
         * @param tabDock the tab dock to restore
         */
        protected void restoreTabDock(TabDockView<?> tabDock) {
            closePopup();
            dockHost.getComposer().restoreTabDock(tabDock);
        }

        protected void addTabDock(TabDockView<?> tabDock) {
            getModifiableChildren().add(tabDock);
            modifiableTabDocks.add(tabDock);
            view.addBarTabs(tabDock);
        }

        protected void removeTabDock(TabDockView<?> tabDock) {
            view.removeBarTabs(tabDock);
            modifiableTabDocks.remove(tabDock);
            getModifiableChildren().remove(tabDock);
        }

        private TabPopupView<?> getPopup() {
            return dockHost.getComposer().getPopup(getViewModel().getSide());
        }

        private boolean isShownInPopup(MinimizedTab minimizedTab) {
            var popup = getPopup();
            return popup != null && popup.getComposer().getTabs().contains(minimizedTab.getOriginalTab());
        }
    }

    private final TabPanePro tabPane = new TabPanePro();

    public SideBarView(VM viewModel, DockHostView<?> dockHost) {
        super(viewModel);
        getComposer().dockHost = dockHost;
    }

    @Override
    public void requestFocus() {

    }

    @Override
    public TabPanePro getNode() {
        return tabPane;
    }

    /**
     * Returns the last area from {@link TabPanePro}.
     *
     * @return
     */
    public StackPane getLastArea() {
        TabPaneProSkin tabPaneSkin = (TabPaneProSkin) tabPane.getSkin();
        return tabPaneSkin.getTabHeaderArea().getLastArea();
    }

    @Override
    public Composer getComposer() {
        return (Composer) super.getComposer();
    }

    @Override
    protected Composer createComposer() {
        return new Composer();
    }

    @Override
    protected void build() {
        super.build();
        tabPane.setSide(getViewModel().getSide());
        tabPane.setRotateGraphic(true);
        tabPane.getStyleClass().addAll(TabPanePro.STYLE_CLASS_FLOATING, "side-bar", StyleClasses.SIZE_S);
        TabPaneProSkin tabPaneSkin = (TabPaneProSkin) tabPane.getSkin();
        tabPaneSkin.getTabHeaderArea().setTabHeaderFactory((c) -> {
            if (c.getTab().getClass() == RestoreTab.class) {
                return new RestoreTabHeaderSkin(c);
            } else {
                return new MinimizedTabHeaderSkin(c);
            }
        });
        tabPaneSkin.getTabHeaderArea().setPolicy(TabHeaderAreaPolicy.ALWAYS_VISIBLE);

        var css = SideBarView.class.getResource("side-bar.css").toExternalForm();
        this.getNode().getStylesheets().add(css);
    }

    @Override
    protected void addHandlers() {
        super.addHandlers();
        tabPane.addEventHandler(MouseEvent.MOUSE_EXITED, (e) -> {
            if (getComposer().getPopupPort() != null && !hasMouseMovedToPopup(e) && !containsSelectedTab()) {
                getComposer().closePopup();
            }
        });
    }

    protected Tab createRestoreTab(TabDockView<?> tabDock) {
        var tab = new RestoreTab(tabDock);
        var button = new Button(null, new FontIconView(LayoutIcons.RESTORE_WINDOW));
        button.getStyleClass().addAll(StyleClasses.SQUARE, StyleClasses.SIZE_S, Styles.FLAT);
        button.setOnAction(e -> getComposer().restoreTabDock(tab.getTabDock()));
        tab.setGraphic(button);
        tab.setClosable(false);
        tab.getStyleClass().add("restore");
        return tab;
    }

    protected MinimizedTab createMinimizedTab(TabView<?> tabView) {
        var t = new MinimizedTab(tabView);
        t.setClosable(false);
        return t;
    }

    boolean containsSelectedTab() {
        var index = this.tabPane.getSelectionModel().getSelectedIndex();
        return index > 0;
    }

    private void addBarTabs(TabDockView<?> tabDock) {
        this.tabPane.getTabs().add(createRestoreTab(tabDock));
        for (var tab : tabDock.getComposer().getDetachedTabs()) {
            var t = createMinimizedTab(tab);
            this.tabPane.getTabs().add(t);
        }
    }

    private void removeBarTabs(TabDockView<?> tabDock) {
        var restoreTabIndex = findRestoreTabIndex(tabDock);
        // removing restoreTab and dock tabs from side bar
        var list = tabPane.getTabs().subList(restoreTabIndex,
                restoreTabIndex + tabDock.getComposer().getDetachedTabs().size() + 1);
        for (var i = 1; i < list.size(); i++) { // excluding restore tab
            MinimizedTab minimizedTab = (MinimizedTab) list.get(i);
            minimizedTab.deinit();
        }
        list.clear();
    }

    private MinimizedTab getMinimizedTab(TabView<?> originalTab) {
        MinimizedTab minimizedTab = (MinimizedTab) originalTab.getNode().getProperties().get(MINIMIZED_TAB_KEY);
        return minimizedTab;
    }

    private int findRestoreTabIndex(TabDockView<?> tabDock) {
        var tabs = tabPane.getTabs();
        for (var i = 0; i < tabs.size(); i++) {
            if (tabs.get(i) instanceof RestoreTab restoreTab && restoreTab.getTabDock() == tabDock) {
                return i;
            }
        }
        throw new AssertionError();
    }

    private boolean hasMouseMovedToPopup(MouseEvent e) {
        switch (getViewModel().getSide()) {
            case RIGHT:
                return (e.getX() <= 0 && e.getY() <= this.tabPane.getHeight() && e.getY() >= 0);
            case BOTTOM:
                return (e.getY() <= 0 && e.getX() <= this.tabPane.getWidth() && e.getX() >= 0);
            case LEFT:
                return (e.getX() >= this.tabPane.getWidth() && e.getY() <= this.tabPane.getHeight() && e.getY() >= 0);
            default:
                throw new AssertionError();
        }
    }
}
