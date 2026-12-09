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

package com.techsenger.shellfx.storage.ui.place;

import com.google.errorprone.annotations.concurrent.LazyInit;
import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.core.ShellContext;
import com.techsenger.shellfx.core.area.AbstractAreaView;
import com.techsenger.shellfx.core.registries.ControlBuilder;
import com.techsenger.shellfx.core.registries.Controls;
import com.techsenger.shellfx.material.icon.FontIconView;
import com.techsenger.shellfx.material.style.StyleClasses;
import com.techsenger.shellfx.storage.ui.DecorationCellUtils;
import com.techsenger.shellfx.storage.ui.slots.PlacesAreaSlots.GroupMenu;
import com.techsenger.shellfx.storage.ui.slots.PlacesAreaSlots.PlaceMenu;
import com.techsenger.shellfx.storage.ui.style.DefaultStorageIconResolver;
import com.techsenger.shellfx.storage.ui.style.DefaultStorageStyleResolver;
import com.techsenger.shellfx.storage.ui.style.StorageDecorator;
import com.techsenger.toolkit.fx.value.ValueUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javafx.collections.ListChangeListener;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Tooltip;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.input.ContextMenuEvent;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * The places grouped in sections, in the order of the groups of the view model. It has no header of its own; the
 * component composing it is responsible for any surrounding chrome.
 *
 * @author Pavel Castornii
 */
public final class PlacesAreaView extends AbstractAreaView<PlacesAreaViewModel<?>> {

    /**
     * Shows a group as a header row and a place as a row with its icon; a place of the storage group is decorated by
     * its storage.
     */
    private static final class PlaceCell extends TreeCell<Object> {

        private final FontIconView iconView = new FontIconView();

        private final StorageDecorator storageDecorator;

        private final PlaceGroup storageGroup;

        private final ContextMenu groupMenu;

        private final ContextMenu placeMenu;

        PlaceCell(StorageDecorator storageDecorator, PlaceGroup storageGroup, ContextMenu groupMenu,
                ContextMenu placeMenu, PlacesAreaViewModel<?> viewModel) {
            this.storageDecorator = storageDecorator;
            this.storageGroup = storageGroup;
            this.groupMenu = groupMenu;
            this.placeMenu = placeMenu;
            // a filter, so the group or the place the menu is asked for is known before the menu is shown
            addEventFilter(ContextMenuEvent.CONTEXT_MENU_REQUESTED, event -> {
                if (getItem() instanceof PlaceGroup group) {
                    viewModel.onGroupContextRequested(group);
                } else if (getItem() instanceof Place place) {
                    viewModel.onPlaceContextRequested(place);
                }
            });
        }

        @Override
        protected void updateItem(@Nullable Object item, boolean empty) {
            super.updateItem(item, empty);
            var treeItem = getTreeItem();
            var parent = treeItem == null ? null : treeItem.getParent();
            if (empty) {
                setContextMenu(null);
            } else {
                setContextMenu(item instanceof PlaceGroup ? groupMenu : placeMenu);
            }
            if (!empty && item instanceof Place place) {
                var directory = place.directory();
                setText(place.label());
                if (parent != null && parent.getValue() == storageGroup) {
                    DecorationCellUtils.updateDecoration(this, iconView,
                            storageDecorator.decorate(directory.getStorage()));
                } else {
                    DecorationCellUtils.updateStyles(this, iconView, null);
                    iconView.setIcon(place.icon());
                }
                setGraphic(iconView);
                setTooltip(new Tooltip(directory.getUri().toString()));
            } else {
                DecorationCellUtils.updateStyles(this, iconView, null);
                setText(!empty && item instanceof PlaceGroup group ? group.getName() : null);
                setGraphic(null);
                setTooltip(null);
            }
        }
    }

    private final VBox node = new VBox();

    private final TreeItem<Object> root = new TreeItem<>();

    /**
     * The items of the headers of the groups shown, kept while a group is shown so that it keeps its state when the
     * groups are reordered.
     */
    private final Map<PlaceGroup, TreeItem<Object>> groupItemsByGroup = new HashMap<>();

    /**
     * The listeners of the places of the groups shown; the groups may belong to the application and outlive this view.
     */
    private final Map<PlaceGroup, ListChangeListener<Place>> listenersByGroup = new HashMap<>();

    private final TreeView<Object> treeView = new TreeView<>(root);

    private final StorageDecorator storageDecorator;

    private final ControlBuilder controlBuilder;

    @LazyInit
    private Controls<PlacesAreaView, ContextMenu> groupMenuControls;

    @LazyInit
    private Controls<PlacesAreaView, ContextMenu> placeMenuControls;

    /**
     * Creates the view whose groups and places have the context menus that are registered for its slots.
     *
     * @param viewModel the view model
     * @param context the context of the shell, whose registries hold the menus of the area
     */
    public PlacesAreaView(PlacesAreaViewModel<?> viewModel, ShellContext context) {
        super(viewModel);
        this.controlBuilder = new ControlBuilder(context.getSlotRegistry(), context.getControlRegistry());
        this.storageDecorator = new StorageDecorator(new DefaultStorageIconResolver(),
                new DefaultStorageStyleResolver(), viewModel::getTheme);
    }

    @Override
    public void requestFocus() {
        treeView.requestFocus();
    }

    @Override
    public VBox getNode() {
        return node;
    }

    @Override
    protected void build() {
        super.build();
        treeView.setShowRoot(false);
        var viewModel = getViewModel();
        var storageGroup = viewModel.getStorageGroup();
        this.groupMenuControls = controlBuilder.buildContextMenu(this, GroupMenu.MENU);
        this.placeMenuControls = controlBuilder.buildContextMenu(this, PlaceMenu.MENU);
        var groupMenu = groupMenuControls.root();
        var placeMenu = placeMenuControls.root();
        treeView.setCellFactory(v -> new PlaceCell(storageDecorator, storageGroup, groupMenu, placeMenu, viewModel));
        treeView.getStyleClass().add(StyleClasses.NO_BORDER);
        VBox.setVgrow(treeView, Priority.ALWAYS);
        node.getStyleClass().add("places-area");
        node.getChildren().add(treeView);
        viewModel.getDefaultGroups().forEach(group -> root.getChildren().add(createGroupItem(group)));
        getViewModel().getCustomGroups().forEach(group -> root.getChildren().add(createGroupItem(group)));
    }

    @Override
    protected void unbuild() {
        groupMenuControls.deinitializeAll(this);
        placeMenuControls.deinitializeAll(this);
        super.unbuild();
    }

    @Override
    protected void addListeners() {
        super.addListeners();
        var viewModel = getViewModel();
        viewModel.getCustomGroups().addListener(this::onCustomGroupsChanged);
        viewModel.themeProperty().addListener((ov, oldV, newV) -> treeView.refresh());
        ValueUtils.callAndAddListener(viewModel.placeProperty(), (ov, oldV, newV) ->
                applySelectedPlace(newV));
    }

    @Override
    protected void removeListeners() {
        super.removeListeners();
        listenersByGroup.forEach((group, listener) -> group.getPlaces().removeListener(listener));
        listenersByGroup.clear();
    }

    @Override
    protected void addHandlers() {
        super.addHandlers();
        treeView.setOnMouseClicked(e -> {
            var treeItem = treeView.getSelectionModel().getSelectedItem();
            if (treeItem != null && treeItem.getValue() instanceof Place place) {
                getViewModel().setDirectory(place.directory());
            }
        });
    }

    /**
     * Highlights the row of the place, or clears the highlight when there is no place, as when the current directory
     * is none of the places. The row is looked for in the group of the place.
     */
    private void applySelectedPlace(@Nullable Place place) {
        treeView.getSelectionModel().clearSelection();
        var group = getViewModel().getGroup();
        var groupItem = place == null || group == null ? null : groupItemsByGroup.get(group);
        if (groupItem == null) {
            return;
        }
        for (var child : groupItem.getChildren()) {
            if (child.getValue().equals(place)) {
                treeView.getSelectionModel().select(child);
                return;
            }
        }
    }

    /**
     * Applies the changes of the custom groups to their headers, which follow the headers of the default groups in
     * the order of the list. A moved header keeps its state.
     */
    private void onCustomGroupsChanged(ListChangeListener.Change<? extends CustomPlaceGroup> change) {
        var children = root.getChildren();
        // the headers of the default groups come first
        var offset = getViewModel().getDefaultGroups().size();
        while (change.next()) {
            var from = offset + change.getFrom();
            if (change.wasPermutated()) {
                var to = offset + change.getTo();
                var moved = new ArrayList<>(children.subList(from, to));
                var reordered = new ArrayList<>(moved);
                for (var i = change.getFrom(); i < change.getTo(); i++) {
                    reordered.set(change.getPermutation(i) - change.getFrom(), moved.get(i - change.getFrom()));
                }
                children.remove(from, to);
                children.addAll(from, reordered);
                continue;
            }
            if (change.wasRemoved()) {
                change.getRemoved().forEach(this::removeGroupItem);
                children.remove(from, from + change.getRemovedSize());
            }
            if (change.wasAdded()) {
                var added = change.getAddedSubList();
                for (var i = 0; i < added.size(); i++) {
                    children.add(from + i, createGroupItem(added.get(i)));
                }
            }
        }
        applySelectedPlace(getViewModel().getPlace());
    }

    /**
     * Forgets the header of a group and stops listening to its places.
     */
    private void removeGroupItem(PlaceGroup group) {
        groupItemsByGroup.remove(group);
        var listener = listenersByGroup.remove(group);
        if (listener != null) {
            group.getPlaces().removeListener(listener);
        }
    }

    /**
     * Creates the header of a group, with its places below it, and listens to the changes of the places.
     */
    private TreeItem<Object> createGroupItem(PlaceGroup group) {
        var item = new TreeItem<Object>(group);
        item.setExpanded(true);
        groupItemsByGroup.put(group, item);
        ListChangeListener<Place> listener = change -> updatePlaceItems(group);
        listenersByGroup.put(group, listener);
        group.getPlaces().addListener(listener);
        updatePlaceItems(group);
        return item;
    }

    /**
     * Shows the places of the group below its header. The row of the current place is highlighted again, as the rows
     * are new.
     */
    private void updatePlaceItems(PlaceGroup group) {
        var groupItem = groupItemsByGroup.get(group);
        if (groupItem == null) {
            return;
        }
        var places = group.getPlaces();
        var items = new ArrayList<TreeItem<Object>>(places.size());
        for (var place : places) {
            items.add(new TreeItem<>(place));
        }
        groupItem.getChildren().setAll(items);
        applySelectedPlace(getViewModel().getPlace());
    }
}
