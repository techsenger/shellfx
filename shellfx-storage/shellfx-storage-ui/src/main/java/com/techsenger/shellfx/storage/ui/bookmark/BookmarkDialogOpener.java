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

import com.techsenger.shellfx.dialogs.alert.AlertDialogParams;
import com.techsenger.shellfx.dialogs.alert.AlertDialogPort;

/**
 * Opens the dialogs that the bookmarking of a directory needs, in the place its owner chooses: in a window of its own
 * or above a component. Every dialog is returned not visible yet, so the caller sets it up first.
 *
 * @author Pavel Castornii
 */
public interface BookmarkDialogOpener {

    /**
     * Creates an alert dialog.
     *
     * @param params the parameters of the alert dialog
     * @return the port of the alert dialog, which is not visible yet
     */
    AlertDialogPort openAlertDialog(AlertDialogParams params);

    /**
     * Opens the dialog that edits the bookmarks and their groups.
     *
     * @param params the parameters of the dialog
     * @return the port of the new dialog
     */
    BookmarksDialogPort openBookmarksDialog(BookmarksDialogParams params);

    /**
     * Opens the dialog that adds a bookmark of a directory.
     *
     * @param params the parameters of the dialog
     * @return the port of the new dialog
     */
    BookmarkDialogPort openAddBookmarkDialog(BookmarkDialogParams params);

    /**
     * Opens the dialog that edits the bookmarks of a directory, which must have at least one.
     *
     * @param params the parameters of the dialog
     * @return the port of the new dialog
     */
    EditBookmarkDialogPort openEditBookmarkDialog(BookmarkDialogParams params);
}
