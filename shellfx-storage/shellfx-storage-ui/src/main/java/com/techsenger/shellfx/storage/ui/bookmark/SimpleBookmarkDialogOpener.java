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

package com.techsenger.shellfx.storage.ui.bookmark;

import com.techsenger.shellfx.core.ShellContext;
import com.techsenger.shellfx.core.dialog.DialogView;
import com.techsenger.shellfx.dialogs.alert.AlertDialogParams;
import com.techsenger.shellfx.dialogs.alert.AlertDialogPort;
import com.techsenger.shellfx.dialogs.alert.AlertDialogView;
import com.techsenger.shellfx.dialogs.alert.AlertDialogViewModel;
import com.techsenger.shellfx.storage.ui.StorageComponentFactory;
import java.util.function.Consumer;

/**
 * Opens the dialogs of the bookmarking by creating them and handing them, initialized, to the owner, which shows them
 * where it wants: as nested windows of a container, such as a tab, or as top-level windows of their own.
 *
 * @author Pavel Castornii
 */
public class SimpleBookmarkDialogOpener implements BookmarkDialogOpener {

    private final ShellContext context;

    private final Consumer<DialogView<?>> dialogAdder;

    /**
     * Creates the opener.
     *
     * @param context the context of the shell, whose registries the dialogs use
     * @param dialogAdder adds a dialog that is created and initialized, such as to a window container
     */
    public SimpleBookmarkDialogOpener(ShellContext context, Consumer<DialogView<?>> dialogAdder) {
        this.context = context;
        this.dialogAdder = dialogAdder;
    }

    @Override
    public AlertDialogPort openAlertDialog(AlertDialogParams params) {
        var viewModel = new AlertDialogViewModel<>(params);
        var view = new AlertDialogView<>(viewModel, context.getStylesheetRegistry());
        view.initialize();
        dialogAdder.accept(view);
        return viewModel;
    }

    @Override
    public BookmarksDialogPort openBookmarksDialog(BookmarksDialogParams params) {
        var view = StorageComponentFactory.createBookmarksDialog(context, params);
        dialogAdder.accept(view);
        return view.getViewModel();
    }

    @Override
    public BookmarkDialogPort openAddBookmarkDialog(BookmarkDialogParams params) {
        var view = StorageComponentFactory.createAddBookmarkDialog(context.getStylesheetRegistry(), params);
        dialogAdder.accept(view);
        return view.getViewModel();
    }

    @Override
    public EditBookmarkDialogPort openEditBookmarkDialog(BookmarkDialogParams params) {
        var view = StorageComponentFactory.createEditBookmarkDialog(context.getStylesheetRegistry(), params);
        dialogAdder.accept(view);
        return view.getViewModel();
    }
}
