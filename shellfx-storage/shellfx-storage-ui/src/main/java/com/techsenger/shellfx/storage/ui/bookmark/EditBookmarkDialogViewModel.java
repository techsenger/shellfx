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
import com.techsenger.annotations.Unmodifiable;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.core.window.WindowComposer;
import com.techsenger.shellfx.material.RequestSetter;
import com.techsenger.shellfx.material.UiExecutor;
import com.techsenger.shellfx.material.button.ResultButtonName;
import com.techsenger.shellfx.storage.base.FileOperations;
import com.techsenger.shellfx.storage.base.OperationType;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.base.StorageListener;
import com.techsenger.shellfx.storage.base.UriUtils;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import com.techsenger.toolkit.fx.value.ObservableSource;
import com.techsenger.toolkit.fx.value.SimpleObservableSource;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Edits the bookmarks a directory has when the dialog opens, one at a time: choosing another group moves the edited
 * bookmark, a new name renames it and a new location retargets it, all in the storage at once, and {@code REMOVE}
 * removes it. A retargeted bookmark stays in the list, though it no longer leads to the directory.
 *
 * @author Pavel Castornii
 */
public class EditBookmarkDialogViewModel<C extends WindowComposer> extends AbstractBookmarkDialogViewModel<C>
        implements EditBookmarkDialogPort {

    private static final Logger logger = LoggerFactory.getLogger(EditBookmarkDialogViewModel.class);

    private static @Nullable StorageFile findByUri(List<StorageFile> files, @Nullable URI uri) {
        for (var file : files) {
            if (file.getUri().equals(uri)) {
                return file;
            }
        }
        return null;
    }

    private final ObservableList<StorageFile> modifiableBookmarks = FXCollections.observableArrayList();

    private final ObservableList<StorageFile> bookmarks =
            FXCollections.unmodifiableObservableList(modifiableBookmarks);

    private final ReadOnlyObjectWrapper<@Nullable StorageFile> bookmark = new ReadOnlyObjectWrapper<>();

    private final ObservableSource<@Nullable StorageFile> bookmarkSource = new SimpleObservableSource<>();

    /**
     * The URIs of the bookmarks in their order, which follow them as they are moved and renamed; the bookmarks are read
     * by them.
     */
    private final List<URI> bookmarkUris = new ArrayList<>();

    /**
     * Reads the bookmarks again after a change made elsewhere; the listings are not changes.
     */
    private final StorageListener storageListener = (changedUri, operation, operationType) -> {
        if (operation != FileOperations.LIST) {
            UiExecutor.execute(this::refresh);
        }
    };

    /**
     * Set while the dialog itself puts values into the properties, so that showing a bookmark changes nothing in the
     * storage.
     */
    private boolean loading;

    /**
     * Set once the dialog has given its result, after which a late refresh must not give another one.
     */
    private boolean finished;

    public EditBookmarkDialogViewModel(BookmarkDialogParams params) {
        super(params);
    }

    @Override
    public @Unmodifiable ObservableList<StorageFile> getBookmarks() {
        return bookmarks;
    }

    @Override
    public @Nullable StorageFile getBookmark() {
        return bookmark.get();
    }

    @Override
    @RequestSetter
    public void setBookmark(@Nullable StorageFile bookmark) {
        bookmarkSource.next(bookmark);
    }

    @Override
    public ReadOnlyObjectProperty<@Nullable StorageFile> bookmarkProperty() {
        return bookmark.getReadOnlyProperty();
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        setTitle(I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Bookmark.EDIT_TITLE));
        setRightButtons(EditBookmarkDialogButtons.REMOVE, EditBookmarkDialogButtons.CLOSE);
        setButtonDefault(EditBookmarkDialogButtons.CLOSE, true);
        bookmark.addListener((ov, oldV, newV) -> {
            if (!loading && newV != null) {
                showBookmark(newV);
            }
        });
        groupProperty().addListener((ov, oldV, newV) -> {
            if (!loading) {
                moveBookmark(oldV, newV);
            }
        });
        var links = getStorage().getLinks(getDirectory().getUri());
        links.forEach(link -> bookmarkUris.add(link.getUri()));
        modifiableBookmarks.setAll(links);
        // the view selects the bookmark, so it is chosen once the view listens
        select(links.isEmpty() ? null : links.get(0));
        getStorage().addListener(storageListener);
    }

    @Override
    protected void postDeinitialize() {
        super.postDeinitialize();
        getStorage().removeListener(storageListener);
    }

    @Override
    protected void onResult(ResultButtonName buttonName) {
        if (buttonName == EditBookmarkDialogButtons.REMOVE && !removeBookmark()) {
            return;
        }
        finished = true;
        super.onResult(buttonName);
    }

    @Override
    protected boolean isGroupAccepted(StorageFile selected) {
        // the own group of the bookmark, or one that has neither a bookmark with its name nor one of its location
        var current = bookmark.get();
        if (current == null || BookmarkUris.groupNameOf(current).equals(selected.getName())) {
            return true;
        }
        var link = current.getLink();
        return !isNameTaken(selected, current.getName())
                && (link == null || !isTargetTaken(selected, link.getTargetUri()));
    }

    @Override
    protected boolean isEdited(StorageFile file) {
        var current = bookmark.get();
        return current != null && file.getUri().equals(current.getUri());
    }

    /**
     * Framework contract: written directly by the view to report the bookmark the combo box has selected. Direct
     * invocation by user code results in undefined behavior.
     */
    ReadOnlyObjectWrapper<@Nullable StorageFile> bookmarkWrapper() {
        return bookmark;
    }

    ObservableSource<@Nullable StorageFile> bookmarkSource() {
        return bookmarkSource;
    }

    /**
     * Returns how a bookmark is shown in the list of the bookmarks of the directory: its group and its name.
     */
    String getBookmarkLabel(StorageFile link) {
        return BookmarkUris.groupNameOf(link) + " / " + link.getName();
    }

    /**
     * Reads the groups and the bookmarks again when the list of the bookmarks is about to be shown.
     */
    void onBookmarksShowing() {
        refresh();
    }

    /**
     * Renames the edited bookmark to the name the user has entered, unless it is the same or can't be a name in the
     * group.
     */
    void onCommitName() {
        var current = bookmark.get();
        var currentGroup = getGroup();
        if (loading || current == null || currentGroup == null || isGroupInvalid()) {
            return;
        }
        var trimmed = getName().trim();
        if (trimmed.equals(current.getName()) || isNameInvalid()) {
            return;
        }
        var target = UriUtils.resolvePath(currentGroup.getUri(), trimmed, false);
        try {
            getStorage().renameFile(current.getUri(), trimmed, OperationType.PRIMARY);
            replaceBookmarkUri(current.getUri(), target);
            reload(target, 0);
        } catch (IOException | IllegalArgumentException | UnsupportedOperationException ex) {
            logger.warn("{} Couldn't rename the bookmark {}", getDescriptor().getLogPrefix(), current.getUri(), ex);
        }
    }

    /**
     * Makes the edited bookmark lead to the location the user has entered, unless it is the same or can't be a location
     * of a bookmark of the group.
     */
    void onCommitUri() {
        var current = bookmark.get();
        var target = BookmarkUris.parse(getUri());
        if (loading || current == null || target == null || isUriInvalid() || isGroupInvalid()) {
            return;
        }
        var link = current.getLink();
        if (link != null && target.equals(link.getTargetUri())) {
            return;
        }
        try {
            getStorage().updateLinkTarget(current.getUri(), target, OperationType.PRIMARY);
            reload(current.getUri(), 0);
        } catch (IOException | IllegalArgumentException | UnsupportedOperationException ex) {
            logger.warn("{} Couldn't change the location of the bookmark {}", getDescriptor().getLogPrefix(),
                    current.getUri(), ex);
        }
    }

    /**
     * Moves the edited bookmark to the group the user has chosen, unless the group is invalid; it stays chosen then,
     * shown as invalid. If the storage fails, the former group is chosen again.
     */
    private void moveBookmark(@Nullable StorageFile oldGroup, @Nullable StorageFile newGroup) {
        var current = bookmark.get();
        if (current == null || newGroup == null || isGroupInvalid()
                || BookmarkUris.groupNameOf(current).equals(newGroup.getName())) {
            return;
        }
        var target = UriUtils.resolvePath(newGroup.getUri(), current.getName(), false);
        try {
            getStorage().move(current.getUri(), target, OperationType.PRIMARY);
            replaceBookmarkUri(current.getUri(), target);
            reload(target, 0);
        } catch (IOException | IllegalArgumentException | UnsupportedOperationException ex) {
            logger.warn("{} Couldn't move the bookmark {}", getDescriptor().getLogPrefix(), current.getUri(), ex);
            loading = true;
            try {
                setGroup(oldGroup);
            } finally {
                loading = false;
            }
            updateGroupInvalid();
            updateNameInvalid();
            updateUriInvalid();
        }
    }

    /**
     * Removes the edited bookmark and shows the next one.
     *
     * @return {@code true} if no bookmark of the directory is left, so the dialog is done
     */
    private boolean removeBookmark() {
        var current = bookmark.get();
        if (current == null) {
            return bookmarks.isEmpty();
        }
        var index = bookmarks.indexOf(current);
        try {
            getStorage().delete(current.getUri(), OperationType.PRIMARY);
        } catch (IOException | IllegalArgumentException | UnsupportedOperationException ex) {
            logger.warn("{} Couldn't remove the bookmark {}", getDescriptor().getLogPrefix(), current.getUri(), ex);
            return false;
        }
        bookmarkUris.remove(current.getUri());
        return !reload(null, index);
    }

    /**
     * Reads the groups and the bookmarks again and keeps the edited bookmark if it is still there; if it is gone, the
     * bookmark that took its place is shown, and once none is left the dialog is closed.
     */
    private void refresh() {
        if (finished) {
            return;
        }
        var current = bookmark.get();
        var index = current == null ? 0 : Math.max(0, bookmarks.indexOf(current));
        if (!reload(current == null ? null : current.getUri(), index)) {
            onResult(EditBookmarkDialogButtons.CLOSE);
        }
    }

    /**
     * Reads the groups and the bookmarks again and shows the bookmark with the URI or, if there is none, the one at
     * the index.
     *
     * @return {@code false} if the directory has no bookmark left
     */
    private boolean reload(@Nullable URI selectedUri, int index) {
        var links = readBookmarks();
        loading = true;
        try {
            refreshGroups();
            modifiableBookmarks.setAll(links);
        } finally {
            loading = false;
        }
        if (links.isEmpty()) {
            select(null);
            return false;
        }
        var found = findByUri(links, selectedUri);
        select(found != null ? found : links.get(Math.min(index, links.size() - 1)));
        return true;
    }

    /**
     * Makes the bookmark the edited one and shows its group and name.
     */
    private void select(@Nullable StorageFile selected) {
        loading = true;
        try {
            setBookmark(selected);
        } finally {
            loading = false;
        }
        if (selected != null) {
            showBookmark(selected);
        }
    }

    private void showBookmark(StorageFile shown) {
        var groupName = BookmarkUris.groupNameOf(shown);
        var link = shown.getLink();
        loading = true;
        try {
            setGroup(getGroups().stream().filter(g -> g.getName().equals(groupName)).findFirst().orElse(null));
            setName(shown.getName());
            setUri(link != null ? link.getTargetUri().toString() : "");
        } finally {
            loading = false;
        }
        updateGroupInvalid();
        updateNameInvalid();
        updateUriInvalid();
    }

    /**
     * Reads the bookmarks again by their URIs; a bookmark that is gone, removed or renamed elsewhere, is dropped.
     */
    private List<StorageFile> readBookmarks() {
        var result = new ArrayList<StorageFile>();
        var iterator = bookmarkUris.iterator();
        while (iterator.hasNext()) {
            var bookmarkUri = iterator.next();
            try {
                result.add(getStorage().getFile(bookmarkUri, OperationType.SECONDARY));
            } catch (IOException ex) {
                iterator.remove();
            }
        }
        return result;
    }

    private void replaceBookmarkUri(URI oldUri, URI newUri) {
        var index = bookmarkUris.indexOf(oldUri);
        if (index >= 0) {
            bookmarkUris.set(index, newUri);
        }
    }
}
