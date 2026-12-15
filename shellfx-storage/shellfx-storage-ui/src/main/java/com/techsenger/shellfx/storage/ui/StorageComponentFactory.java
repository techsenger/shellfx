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

package com.techsenger.shellfx.storage.ui;

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.core.ShellContext;
import com.techsenger.shellfx.core.registries.ControlBuilder;
import com.techsenger.shellfx.core.registries.StylesheetRegistry;
import com.techsenger.shellfx.storage.ui.bookmark.AddBookmarkDialogView;
import com.techsenger.shellfx.storage.ui.bookmark.AddBookmarkDialogViewModel;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarkDialogParams;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarksDialogParams;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarksDialogView;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarksDialogViewModel;
import com.techsenger.shellfx.storage.ui.bookmark.EditBookmarkDialogView;
import com.techsenger.shellfx.storage.ui.bookmark.EditBookmarkDialogViewModel;
import com.techsenger.shellfx.storage.ui.chooser.DirectoryChooserDialogParams;
import com.techsenger.shellfx.storage.ui.chooser.DirectoryChooserDialogView;
import com.techsenger.shellfx.storage.ui.chooser.DirectoryChooserDialogViewModel;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogParams;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogView;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogViewModel;
import com.techsenger.shellfx.storage.ui.location.FolderPopupParams;
import com.techsenger.shellfx.storage.ui.location.FolderPopupView;
import com.techsenger.shellfx.storage.ui.location.FolderPopupViewModel;
import com.techsenger.shellfx.storage.ui.location.LocationBarParams;
import com.techsenger.shellfx.storage.ui.location.LocationBarView;
import com.techsenger.shellfx.storage.ui.location.LocationBarViewModel;
import com.techsenger.shellfx.storage.ui.place.PlacesAreaParams;
import com.techsenger.shellfx.storage.ui.place.PlacesAreaView;
import com.techsenger.shellfx.storage.ui.place.PlacesAreaViewModel;
import com.techsenger.shellfx.storage.ui.style.FileIconResolver;
import com.techsenger.shellfx.storage.ui.style.FileStyleResolver;
import javafx.stage.Window;

/**
 * Creates the components of this module with their default view models and views, already initialized, so that the
 * caller doesn't need to know how every view is built. A composer may use it in its {@code create*} methods.
 *
 * @author Pavel Castornii
 */
public final class StorageComponentFactory {

    /**
     * Creates the bar that shows the path of a directory as segments and lets the user go to another one.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param controlBuilder the builder of the context menu of a segment, or {@code null} for no menu
     * @param params the params of the bar
     * @return the initialized view
     */
    public static LocationBarView<?> createLocationBar(StylesheetRegistry stylesheetRegistry,
            @Nullable ControlBuilder controlBuilder, LocationBarParams params) {
        var viewModel = new LocationBarViewModel<>(params);
        var view = new LocationBarView<>(viewModel, stylesheetRegistry, controlBuilder);
        view.initialize();
        return view;
    }

    /**
     * Creates the popup that lists the subfolders of a segment of the location bar.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param owner the window the popup belongs to
     * @param params the params of the popup
     * @return the initialized view
     */
    public static FolderPopupView<?> createFolderPopup(StylesheetRegistry stylesheetRegistry, Window owner,
            FolderPopupParams params) {
        var viewModel = new FolderPopupViewModel<>(params);
        var view = new FolderPopupView<>(viewModel, stylesheetRegistry, owner);
        view.initialize();
        return view;
    }

    /**
     * Creates the area of the places of the user, of the storages and of the bookmarks.
     *
     * @param context the context of the shell, whose registries the dialog and its places area use
     * @param params the params of the area
     * @return the initialized view
     */
    public static PlacesAreaView createPlacesArea(ShellContext context, PlacesAreaParams params) {
        var viewModel = new PlacesAreaViewModel<>(params);
        var view = new PlacesAreaView(viewModel, context);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that chooses a file to open or to save.
     *
     * @param context the context of the shell, whose registries the dialog and its places area use
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static FileChooserDialogView<?> createFileChooserDialog(StorageShellContext context,
            FileChooserDialogParams params) {
        var viewModel = new FileChooserDialogViewModel<>(params);
        var view = new FileChooserDialogView<>(viewModel, context);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that chooses a file to open or to save, whose files get their icons and styles from the given
     * resolvers.
     *
     * @param context the context of the shell, whose registries the dialog and its places area use
     * @param fileIconResolver the resolver of the icons of the files
     * @param fileStyleResolver the resolver of the styles of the files
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static FileChooserDialogView<?> createFileChooserDialog(StorageShellContext context,
            FileIconResolver fileIconResolver, FileStyleResolver fileStyleResolver, FileChooserDialogParams params) {
        var viewModel = new FileChooserDialogViewModel<>(params);
        var view = new FileChooserDialogView<>(viewModel, context, fileIconResolver, fileStyleResolver);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that chooses a directory.
     *
     * @param context the context of the shell, whose registries the dialog and its places area use
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static DirectoryChooserDialogView<?> createDirectoryChooserDialog(StorageShellContext context,
            DirectoryChooserDialogParams params) {
        var viewModel = new DirectoryChooserDialogViewModel<>(params);
        var view = new DirectoryChooserDialogView<>(viewModel, context);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that chooses a directory, whose directories get their icons and styles from the given
     * resolvers.
     *
     * @param context the context of the shell, whose registries the dialog and its places area use
     * @param fileIconResolver the resolver of the icons of the files
     * @param fileStyleResolver the resolver of the styles of the files
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static DirectoryChooserDialogView<?> createDirectoryChooserDialog(StorageShellContext context,
            FileIconResolver fileIconResolver, FileStyleResolver fileStyleResolver,
            DirectoryChooserDialogParams params) {
        var viewModel = new DirectoryChooserDialogViewModel<>(params);
        var view = new DirectoryChooserDialogView<>(viewModel, context, fileIconResolver, fileStyleResolver);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that edits the bookmarks and their groups.
     *
     * @param context the context of the shell, whose registries the dialog and its places area use
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static BookmarksDialogView<?> createBookmarksDialog(StorageShellContext context,
            BookmarksDialogParams params) {
        var viewModel = new BookmarksDialogViewModel<>(params);
        var view = new BookmarksDialogView<>(viewModel, context);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that adds a bookmark of a directory.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static AddBookmarkDialogView<?> createAddBookmarkDialog(StylesheetRegistry stylesheetRegistry,
            BookmarkDialogParams params) {
        var viewModel = new AddBookmarkDialogViewModel<>(params);
        var view = new AddBookmarkDialogView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    /**
     * Creates the dialog that edits the bookmarks of a directory, which must have at least one.
     *
     * @param stylesheetRegistry the registry of the stylesheets
     * @param params the params of the dialog
     * @return the initialized view
     */
    public static EditBookmarkDialogView<?> createEditBookmarkDialog(StylesheetRegistry stylesheetRegistry,
            BookmarkDialogParams params) {
        var viewModel = new EditBookmarkDialogViewModel<>(params);
        var view = new EditBookmarkDialogView<>(viewModel, stylesheetRegistry);
        view.initialize();
        return view;
    }

    private StorageComponentFactory() {
        // empty
    }
}
