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

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.core.ShellContextAccess;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.dialogs.alert.AlertDialogButtons;
import com.techsenger.shellfx.dialogs.alert.AlertDialogParams;
import com.techsenger.shellfx.dialogs.alert.AlertDialogType;
import com.techsenger.shellfx.storage.base.BookmarkStorage;
import com.techsenger.shellfx.storage.base.LinkType;
import com.techsenger.shellfx.storage.base.OperationType;
import com.techsenger.shellfx.storage.base.PersonalDirectories;
import com.techsenger.shellfx.storage.base.StorageCategory;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.base.UriUtils;
import com.techsenger.shellfx.storage.base.registries.FileStorageRegistry;
import com.techsenger.shellfx.storage.ui.StorageErrors;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import java.io.IOException;
import java.net.URI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Bookmarks a directory for a component that offers it, such as a bookmark button: it asks the user for the group and
 * the name, offers to create a group first if there is none, and opens the editing of the bookmarks of a directory
 * that has them.
 *
 * @author Pavel Castornii
 */
public class BookmarkSupport {

    private static final Logger logger = LoggerFactory.getLogger(BookmarkSupport.class);

    /**
     * Tells whether a bookmark of the directory makes sense: the roots of the storages and the personal directories
     * are always among the places, and the entries of the recent and the bookmark storages are not directories of
     * their own.
     *
     * @param dir the directory
     * @return {@code true} if the directory can be bookmarked
     */
    public static boolean isBookmarkable(StorageFile dir) {
        var category = dir.getStorage().getCategory();
        return category != StorageCategory.RECENT
                && category != StorageCategory.BOOKMARK
                && !dir.isRoot()
                && !PersonalDirectories.isPersonalDirectory(dir.getUri());
    }

    private final BookmarkDialogOpener opener;

    private final FileStorageRegistry storageRegistry;

    private final ShellContextAccess contextAccess;

    private final WindowType windowType;

    /**
     * Creates the support.
     *
     * @param opener the opener of the dialogs
     * @param storageRegistry the registry whose bookmark storage keeps the bookmarks
     * @param contextAccess the access to the context of the shell
     * @param windowType the type of the windows of the dialogs
     */
    public BookmarkSupport(BookmarkDialogOpener opener, FileStorageRegistry storageRegistry,
            ShellContextAccess contextAccess, WindowType windowType) {
        this.opener = opener;
        this.storageRegistry = storageRegistry;
        this.contextAccess = contextAccess;
        this.windowType = windowType;
    }

    /**
     * Tells whether the directory has at least one bookmark; {@code false} if the registry has no bookmark storage.
     *
     * @param dir the directory
     * @return {@code true} if the directory is bookmarked
     */
    public boolean isBookmarked(StorageFile dir) {
        var storage = storageRegistry.getBookmarkStorage().orElse(null);
        return storage != null && !storage.getLinks(dir.getUri()).isEmpty();
    }

    /**
     * Bookmarks the directory, asking the user for the group and the name, or opens the editing of its bookmarks if
     * it is bookmarked already. Does nothing if the directory can't be bookmarked or there is no bookmark storage.
     *
     * @param dir the directory
     */
    public void toggle(StorageFile dir) {
        var storage = storageRegistry.getBookmarkStorage().orElse(null);
        if (storage == null || !isBookmarkable(dir)) {
            return;
        }
        if (!storage.getLinks(dir.getUri()).isEmpty()) {
            showEditBookmarkDialog(storage, dir);
        } else if (hasGroups(storage)) {
            showAddBookmarkDialog(storage, dir);
        } else {
            confirmGroupCreation(storage, dir);
        }
    }

    /**
     * Opens the dialog that edits the bookmarks and calls the action once it is closed. Does nothing if there is no
     * bookmark storage.
     *
     * @param group the directory of the group the dialog shows first, or {@code null} for the first group
     * @param onClosed the action called once the dialog is closed
     */
    public void showBookmarksDialog(@Nullable StorageFile group, Runnable onClosed) {
        if (storageRegistry.getBookmarkStorage().isEmpty()) {
            return;
        }
        var config = contextAccess.getConfigManager().getOrCreateConfig(BookmarksDialogConfig.class,
                BookmarksDialogConfig::new);
        var params = new BookmarksDialogParams(config, windowType, contextAccess, storageRegistry);
        var dialog = opener.openBookmarksDialog(params);
        if (group != null) {
            dialog.setGroup(group);
        }
        dialog.setOnResult(buttonName -> {
            dialog.closeSafely();
            onClosed.run();
        });
        dialog.setVisible(true);
    }

    private boolean hasGroups(BookmarkStorage storage) {
        try {
            return !storage.getDirectories(storage.getUri(), OperationType.SECONDARY).isEmpty();
        } catch (IOException ex) {
            logger.warn("Couldn't read the bookmark groups", ex);
            return false;
        }
    }

    /**
     * Tells the user that there is no group to put a bookmark into and offers to create one in the dialog that edits
     * the bookmarks; once a group exists there, the bookmark of the directory is added as was asked.
     */
    private void confirmGroupCreation(BookmarkStorage storage, StorageFile dir) {
        var dialog = opener.openAlertDialog(new AlertDialogParams(windowType, contextAccess.getSettings(),
                contextAccess.getBundleRegistry(), AlertDialogType.CONFIRMATION));
        dialog.setMessage(I18nUtils.getText(contextAccess.getBundleRegistry(), StorageUiBundle.Bookmark.NO_GROUPS));
        dialog.setOnResult(buttonName -> {
            dialog.closeSafely();
            if (buttonName == AlertDialogButtons.YES) {
                showBookmarksDialog(null, () -> {
                    if (hasGroups(storage)) {
                        showAddBookmarkDialog(storage, dir);
                    }
                });
            }
        });
        dialog.setVisible(true);
    }

    /**
     * Opens the dialog that adds a bookmark of the directory, which is created on Add.
     */
    private void showAddBookmarkDialog(BookmarkStorage storage, StorageFile dir) {
        var dialog = opener.openAddBookmarkDialog(createBookmarkDialogParams(storage, dir));
        dialog.setOnResult(buttonName -> {
            if (buttonName == AddBookmarkDialogButtons.ADD) {
                var group = dialog.getGroup();
                if (group != null) {
                    try {
                        var name = dialog.getName().trim();
                        storage.createLink(UriUtils.resolvePath(group.getUri(), name, false), LinkType.SOFT, name,
                                URI.create(dialog.getUri().trim()), OperationType.PRIMARY);
                    } catch (IOException ex) {
                        logger.warn("Couldn't add the bookmark", ex);
                        var text = I18nUtils.getText(contextAccess.getBundleRegistry(),
                                StorageUiBundle.Bookmark.ADD_FAILED);
                        showWarning(text.formatted(StorageErrors.describe(contextAccess.getBundleRegistry(), ex)));
                    }
                }
            }
            dialog.closeSafely();
        });
        dialog.setVisible(true);
    }

    /**
     * Opens the dialog that edits the bookmarks of the directory, which it changes itself.
     */
    private void showEditBookmarkDialog(BookmarkStorage storage, StorageFile dir) {
        var dialog = opener.openEditBookmarkDialog(createBookmarkDialogParams(storage, dir));
        dialog.setOnResult(buttonName -> dialog.closeSafely());
        dialog.setVisible(true);
    }

    private BookmarkDialogParams createBookmarkDialogParams(BookmarkStorage storage, StorageFile dir) {
        var config = contextAccess.getConfigManager().getOrCreateConfig(BookmarkDialogConfig.class,
                BookmarkDialogConfig::new);
        return new BookmarkDialogParams(config, windowType, contextAccess.getSettings(),
                contextAccess.getBundleRegistry(), storage, dir);
    }

    private void showWarning(String text) {
        var dialog = opener.openAlertDialog(new AlertDialogParams(windowType, contextAccess.getSettings(),
                contextAccess.getBundleRegistry(), AlertDialogType.WARNING));
        dialog.setMessage(text);
        dialog.setVisible(true);
    }
}
