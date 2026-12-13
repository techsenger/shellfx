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

package com.techsenger.shellfx.storage.ui.registrars;

import com.techsenger.annotations.Nullable;
import com.techsenger.patternfx.mvvm.ChildView;
import com.techsenger.patternfx.mvvm.ParentView;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.core.ShellContext;
import com.techsenger.shellfx.core.dialog.DialogView;
import com.techsenger.shellfx.core.registrars.AbstractControlRegistrar;
import com.techsenger.shellfx.core.registries.SimpleControlProvider;
import com.techsenger.shellfx.core.registries.SimpleGroupProvider;
import com.techsenger.shellfx.core.window.WindowContainerView;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.core.window.WindowView;
import com.techsenger.shellfx.material.icon.FontIconView;
import com.techsenger.shellfx.material.menu.DynamicContextMenu;
import com.techsenger.shellfx.storage.base.registries.FileStorageRegistry;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarkSupport;
import com.techsenger.shellfx.storage.ui.bookmark.SimpleBookmarkDialogOpener;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import com.techsenger.shellfx.storage.ui.place.PlacesAreaView;
import com.techsenger.shellfx.storage.ui.slots.PlacesAreaSlots.GroupMenu;
import com.techsenger.shellfx.storage.ui.slots.PlacesAreaSlots.PlaceMenu;
import com.techsenger.shellfx.storage.ui.style.StorageIcons;
import javafx.beans.binding.Bindings;
import javafx.scene.control.MenuItem;

/**
 * Registers the context menus of the places area and their groups, and the items that edit the bookmarks. Where the
 * groups sit is set by {@link PlacesAreaSlotRegistrar}.
 *
 * @author Pavel Castornii
 */
public class PlacesAreaControlRegistrar extends AbstractControlRegistrar {

    /**
     * Where the dialogs of an area are shown: added to a window container, or owned by a top-level window.
     */
    private record DialogHost(WindowType windowType, @Nullable WindowContainerView<?> container,
            @Nullable WindowView<?> owner) {

        void addDialog(DialogView<?> dialog) {
            if (container != null) {
                container.getComposer().addDialog(dialog);
            } else if (owner != null) {
                dialog.getWindow().initOwner(owner.getWindow());
            }
        }
    }

    private static MenuItem createEditItem() {
        return new MenuItem(null, new FontIconView(StorageIcons.BOOKMARKS));
    }

    /**
     * Climbs the component tree from the view to the nearest window container, which the dialogs are added to, or to
     * the nearest top-level window, which owns them.
     */
    private static DialogHost findDialogHost(PlacesAreaView view) {
        ParentView<?> current = view.getComposer().getParent();
        while (current != null) {
            if (current instanceof WindowContainerView<?> container) {
                return new DialogHost(WindowType.NESTED, container, null);
            }
            if (current instanceof WindowView<?> window
                    && window.getViewModel().getWindowType() == WindowType.TOP_LEVEL) {
                return new DialogHost(WindowType.TOP_LEVEL, null, window);
            }
            current = current instanceof ChildView<?> child ? child.getComposer().getParent() : null;
        }
        throw new IllegalStateException("The places area is not in a window");
    }

    private final ShellContext context;

    private final FileStorageRegistry storageRegistry;

    /**
     * Creates the registrar.
     *
     * @param context the context of the shell, whose registries the controls and the dialogs use
     * @param storageRegistry the registry whose bookmark storage keeps the bookmarks
     */
    public PlacesAreaControlRegistrar(ShellContext context, FileStorageRegistry storageRegistry) {
        super(context.getControlRegistry());
        this.context = context;
        this.storageRegistry = storageRegistry;
    }

    @Override
    public void register() {
        register(GroupMenu.MENU, () -> new SimpleControlProvider<>(new DynamicContextMenu()));
        register(GroupMenu.DEFAULT_GROUP, SimpleGroupProvider::new);
        register(PlaceMenu.MENU, () -> new SimpleControlProvider<>(new DynamicContextMenu()));
        register(PlaceMenu.DEFAULT_GROUP, SimpleGroupProvider::new);

        register(GroupMenu.DEFAULT_GROUP, 100, () -> new SimpleControlProvider<>(createEditItem()) {

            @Override
            public void initialize(PlacesAreaView view) {
                super.initialize(view);
                var viewModel = view.getViewModel();
                getControl().setText(I18nUtils.getText(context.getBundleRegistry(), StorageUiBundle.Registrars.EDIT));
                // the bookmarks as a whole are edited from the header of their group
                getControl().visibleProperty().bind(
                        viewModel.actionGroupProperty().isEqualTo(viewModel.getBookmarkGroup()));
                getControl().setOnAction(new EditBookmarksItemHandler(() -> createSupport(view), () -> null));
            }

            @Override
            public void deinitialize(PlacesAreaView view) {
                super.deinitialize(view);
                getControl().visibleProperty().unbind();
            }
        });

        register(PlaceMenu.DEFAULT_GROUP, 100, () -> new SimpleControlProvider<>(createEditItem()) {

            @Override
            public void initialize(PlacesAreaView view) {
                super.initialize(view);
                var viewModel = view.getViewModel();
                getControl().setText(I18nUtils.getText(context.getBundleRegistry(), StorageUiBundle.Registrars.EDIT));
                var places = viewModel.getBookmarkGroup().getPlaces();
                // a bookmark group is edited from its row, with the group selected in the dialog
                getControl().visibleProperty().bind(Bindings.createBooleanBinding(
                        () -> places.contains(viewModel.getActionPlace()), viewModel.actionPlaceProperty(), places));
                getControl().setOnAction(new EditBookmarksItemHandler(() -> createSupport(view), () -> {
                    var place = viewModel.getActionPlace();
                    return place == null ? null : place.directory();
                }));
            }

            @Override
            public void deinitialize(PlacesAreaView view) {
                super.deinitialize(view);
                getControl().visibleProperty().unbind();
            }
        });
    }

    /**
     * Creates the support whose dialogs are shown where the area of the view is: in its window container or as
     * top-level windows.
     */
    private BookmarkSupport createSupport(PlacesAreaView view) {
        var host = findDialogHost(view);
        var opener = new SimpleBookmarkDialogOpener(context, host::addDialog);
        return new BookmarkSupport(opener, storageRegistry, context, host.windowType());
    }
}
