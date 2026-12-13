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
import com.techsenger.shellfx.base.i18n.TextKey;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.close.CloseCheckResult;
import com.techsenger.shellfx.core.close.ClosePreparationResult;
import com.techsenger.shellfx.core.config.ConfigUtils;
import com.techsenger.shellfx.core.dialog.AbstractDialogViewModel;
import com.techsenger.shellfx.dialogs.alert.AlertDialogButtons;
import com.techsenger.shellfx.dialogs.alert.AlertDialogParams;
import com.techsenger.shellfx.dialogs.alert.AlertDialogType;
import com.techsenger.shellfx.material.RequestSetter;
import com.techsenger.shellfx.material.UiExecutor;
import com.techsenger.shellfx.storage.base.BookmarkStorage;
import com.techsenger.shellfx.storage.base.FileOperations;
import com.techsenger.shellfx.storage.base.LinkType;
import com.techsenger.shellfx.storage.base.OperationType;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.base.StorageListener;
import com.techsenger.shellfx.storage.base.registries.FileStorageRegistry;
import com.techsenger.shellfx.storage.ui.chooser.ChooserDialogConfig;
import com.techsenger.shellfx.storage.ui.chooser.ExtensionFilter;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogButtons;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogParams;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogPort;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserType;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import com.techsenger.shellfx.storage.ui.style.StorageIcons;
import com.techsenger.toolkit.fx.value.ObservableSource;
import com.techsenger.toolkit.fx.value.SimpleObservableSource;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The view model of the dialog that manages the bookmarks. It shows the groups and the bookmarks of the selected group
 * as the bookmark storage lists them, changes them through the storage and reads them again after every change, also
 * after the changes made elsewhere.
 *
 * @author Pavel Castornii
 */
public class BookmarksDialogViewModel<C extends BookmarksDialogComposer> extends AbstractDialogViewModel<C>
        implements BookmarksDialogPort {

    /**
     * A change of the storage that can fail.
     */
    @FunctionalInterface
    private interface StorageAction {

        void run() throws IOException;
    }

    /**
     * A reading or writing of the data file of the storage, which can fail.
     */
    @FunctionalInterface
    private interface FileTransfer {

        void run() throws Exception;
    }

    private static final Logger logger = LoggerFactory.getLogger(BookmarksDialogViewModel.class);

    private static final String EXPORT_FILE_NAME = "bookmarks.xml";

    /**
     * Tells whether a name can be a name in the storage: it is a segment of a URI path, so it can't be blank or
     * contain the separator.
     */
    private static boolean isValidName(String trimmed) {
        return !trimmed.isEmpty() && trimmed.indexOf('/') < 0;
    }

    private static boolean isNameTaken(List<StorageFile> files, String name, @Nullable StorageFile except) {
        for (var file : files) {
            if (file != except && file.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static int indexOfName(List<StorageFile> files, @Nullable String name) {
        for (var i = 0; i < files.size(); i++) {
            if (files.get(i).getName().equals(name)) {
                return i;
            }
        }
        return -1;
    }

    private static String uniqueName(List<StorageFile> files, String base) {
        var name = base;
        var number = 1;
        while (isNameTaken(files, name, null)) {
            number++;
            name = base + " " + number;
        }
        return name;
    }

    /**
     * Returns the URI of a file with the name in the directory.
     */
    private static URI childUri(StorageFile directory, String name) {
        var parent = directory.getUri();
        var path = parent.getPath() == null ? "" : parent.getPath();
        if (!path.endsWith("/")) {
            path = path + "/";
        }
        try {
            return new URI(parent.getScheme(), parent.getAuthority(), path + name, null, null);
        } catch (URISyntaxException ex) {
            throw new IllegalArgumentException(name, ex);
        }
    }

    private static @Nullable String targetOf(StorageFile bookmark) {
        var link = bookmark.getLink();
        return link == null ? null : link.getTargetUri().toString();
    }

    /**
     * Tells whether the bookmarks are the same, in the same order and with the same targets.
     */
    private static boolean isSameBookmarks(List<StorageFile> a, List<StorageFile> b) {
        if (a.size() != b.size()) {
            return false;
        }
        for (var i = 0; i < a.size(); i++) {
            if (!a.get(i).equals(b.get(i)) || !Objects.equals(targetOf(a.get(i)), targetOf(b.get(i)))) {
                return false;
            }
        }
        return true;
    }

    private final BookmarkStorage storage;

    private final FileStorageRegistry storageRegistry;

    private final ObservableList<StorageFile> modifiableGroups = FXCollections.observableArrayList();

    private final ObservableList<StorageFile> groups = FXCollections.unmodifiableObservableList(modifiableGroups);

    private final ObservableMap<URI, Integer> modifiableCountsByGroup = FXCollections.observableHashMap();

    private final ObservableMap<URI, Integer> countsByGroup =
            FXCollections.unmodifiableObservableMap(modifiableCountsByGroup);

    private final ObservableList<StorageFile> modifiableBookmarks = FXCollections.observableArrayList();

    private final ObservableList<StorageFile> bookmarks =
            FXCollections.unmodifiableObservableList(modifiableBookmarks);

    private final ReadOnlyObjectWrapper<@Nullable StorageFile> group = new ReadOnlyObjectWrapper<>();

    private final ObservableSource<@Nullable StorageFile> groupSource = new SimpleObservableSource<>();

    private final ReadOnlyObjectWrapper<@Nullable StorageFile> bookmark = new ReadOnlyObjectWrapper<>();

    private final ObservableSource<@Nullable StorageFile> bookmarkSource = new SimpleObservableSource<>();

    private final ReadOnlyDoubleWrapper dividerPosition = new ReadOnlyDoubleWrapper();

    private final ObservableSource<Double> dividerPositionSource = new SimpleObservableSource<>();

    /**
     * Reads the storage again after a change made elsewhere; the listings it makes are not changes.
     */
    private final StorageListener storageListener = (uri, operation, operationType) -> {
        if (operation != FileOperations.LIST) {
            UiExecutor.execute(() -> {
                refreshGroups(null);
                refreshBookmarks(null);
            });
        }
    };

    /**
     * The name of the group that was just added and waits for the name the user gives it.
     */
    private @Nullable String newGroupName;

    /**
     * The name of the bookmark of the selected group that was just added and waits for its name and location.
     */
    private @Nullable String newBookmarkName;

    /**
     * The URI of the group whose bookmarks are shown, which tells a new group from the same one selected again.
     */
    private @Nullable URI shownGroupUri;

    public BookmarksDialogViewModel(BookmarksDialogParams params) {
        super(params);
        this.storageRegistry = params.getStorageRegistry();
        this.storage = storageRegistry.getBookmarkStorage().orElseThrow();
    }

    public BundleRegistry getBundleRegistry() {
        return getParams().getContextAccess().getBundleRegistry();
    }

    @Override
    public CloseCheckResult isReadyToClose() {
        return CloseCheckResult.READY;
    }

    @Override
    public void prepareToClose(Consumer<ClosePreparationResult> resultCallback) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public @Nullable StorageFile getGroup() {
        return group.get();
    }

    @Override
    @RequestSetter
    public void setGroup(@Nullable StorageFile group) {
        groupSource.next(group);
    }

    @Override
    public ReadOnlyObjectProperty<@Nullable StorageFile> groupProperty() {
        return group.getReadOnlyProperty();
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
    public double getDividerPosition() {
        return dividerPosition.get();
    }

    @Override
    @RequestSetter
    public void setDividerPosition(double position) {
        dividerPositionSource.next(position);
    }

    @Override
    public ReadOnlyDoubleProperty dividerPositionProperty() {
        return dividerPosition.getReadOnlyProperty();
    }

    /**
     * Returns the groups in the order the storage keeps them.
     *
     * @return the groups, which change when the storage is read again
     */
    public @Unmodifiable ObservableList<StorageFile> getGroups() {
        return groups;
    }

    /**
     * Returns the number of the bookmarks of every group, by the URI of the group.
     *
     * @return the numbers, which change when the storage is read again
     */
    public @Unmodifiable ObservableMap<URI, Integer> getCountsByGroup() {
        return countsByGroup;
    }

    /**
     * Returns the bookmarks of the selected group in their order.
     *
     * @return the bookmarks, which change with the selected group and when the storage is read again
     */
    public @Unmodifiable ObservableList<StorageFile> getBookmarks() {
        return bookmarks;
    }

    @Override
    protected BookmarksDialogParams getParams() {
        return (BookmarksDialogParams) super.getParams();
    }

    /**
     * Adds a group with a generated name to the end of the groups. The group stays only if the user gives it a name
     * with {@link #onRenameGroup(StorageFile, String)}; {@link #onCancelNewGroup(StorageFile)} removes it.
     *
     * @return the index of the new group, or of the group that was added before and still waits for its name; -1 if
     *     the group can't be added
     */
    protected int onAddGroup() {
        var name = newGroupName;
        if (name == null) {
            var generated = uniqueName(groups,
                    I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Bookmark.NEW_GROUP));
            if (!perform(() -> storage.createDirectory(childUri(storage.getRoot(), generated),
                    OperationType.PRIMARY))) {
                return -1;
            }
            this.newGroupName = generated;
            name = generated;
        }
        refreshGroups(name);
        return indexOfName(groups, name);
    }

    /**
     * Tells whether the name can be the name of the group.
     *
     * @param group the group that is edited
     * @param name the name the user typed
     * @return {@code true} if the name is not blank, has no slash and no other group has it
     */
    protected boolean isGroupNameValid(StorageFile group, String name) {
        var trimmed = name.trim();
        return isValidName(trimmed) && !isNameTaken(groups, trimmed, group);
    }

    /**
     * Gives the group the name the user typed and keeps a group that was just added.
     *
     * @param group the group to rename
     * @param name the new name, which must be valid
     */
    protected void onRenameGroup(StorageFile group, String name) {
        var trimmed = name.trim();
        // the group stops being new before the rename: the rename updates the cell, which cancels its editing
        if (group.getName().equals(newGroupName)) {
            this.newGroupName = null;
        }
        if (!trimmed.equals(group.getName())) {
            perform(() -> storage.renameFile(group.getUri(), trimmed, OperationType.PRIMARY));
        }
        refreshGroups(trimmed);
    }

    /**
     * Removes the group that was just added if the user gave up naming it; does nothing for any other group.
     *
     * @param group the group whose editing was cancelled
     */
    protected void onCancelNewGroup(StorageFile group) {
        if (group.getName().equals(newGroupName)) {
            this.newGroupName = null;
            perform(() -> storage.delete(group.getUri(), OperationType.PRIMARY));
            refreshGroups(null);
        }
    }

    /**
     * Removes the selected group with its bookmarks, after the confirmation of the user if it has any; does nothing
     * if no group is selected.
     */
    protected void onRemoveGroup() {
        var group = getGroup();
        if (group == null) {
            return;
        }
        var count = countsByGroup.getOrDefault(group.getUri(), 0);
        if (count == 0) {
            removeGroup(group);
            return;
        }
        var params = new AlertDialogParams(getWindowType(), getSettings(), getBundleRegistry(),
                AlertDialogType.CONFIRMATION);
        var dialog = getComposer().openAlertDialog(params);
        dialog.setMessage(I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Bookmark.REMOVE_GROUP_MESSAGE)
                .formatted(group.getName(), count));
        dialog.setOnResult((buttonName) -> {
            dialog.closeSafely();
            if (buttonName == AlertDialogButtons.YES) {
                removeGroup(group);
            }
        });
        dialog.setVisible(true);
    }

    /**
     * Moves a group to a new position.
     *
     * @param from the current index of the group
     * @param to the index the group has after the move
     */
    protected void onMoveGroup(int from, int to) {
        var group = groups.get(from);
        perform(() -> storage.reorder(group.getUri(), to, OperationType.PRIMARY));
        refreshGroups(group.getName());
    }

    /**
     * Adds a bookmark with a generated name and no location to the end of the selected group. The bookmark stays
     * only if the user gives it a name and a location; {@link #onCancelNewBookmark()} removes it.
     *
     * @return the index of the new bookmark, or of the bookmark that was added before and still waits for its name
     *     and location; -1 if no group is selected or the bookmark can't be added
     */
    protected int onAddBookmark() {
        var group = getGroup();
        if (group == null) {
            return -1;
        }
        var name = newBookmarkName;
        if (name == null) {
            var generated = uniqueName(bookmarks,
                    I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Bookmark.NEW_BOOKMARK));
            if (!perform(() -> storage.createLink(childUri(group, generated), LinkType.SOFT, generated, URI.create(""),
                    OperationType.PRIMARY))) {
                return -1;
            }
            this.newBookmarkName = generated;
            name = generated;
        }
        refreshGroups(null);
        refreshBookmarks(name);
        return indexOfName(bookmarks, name);
    }

    /**
     * Tells whether the bookmark at the index was just added and waits for its location.
     *
     * @param index the index of the bookmark in the selected group
     * @return {@code true} if the bookmark is the new one
     */
    protected boolean isNewBookmark(int index) {
        return index >= 0 && index < bookmarks.size() && bookmarks.get(index).getName().equals(newBookmarkName);
    }

    /**
     * Removes the bookmark that was just added if the user gave up naming it; does nothing if there is none.
     */
    protected void onCancelNewBookmark() {
        var name = newBookmarkName;
        this.newBookmarkName = null;
        var index = indexOfName(bookmarks, name);
        if (index >= 0) {
            var bookmark = bookmarks.get(index);
            perform(() -> storage.delete(bookmark.getUri(), OperationType.PRIMARY));
            refreshGroups(null);
            refreshBookmarks(null);
        }
    }

    /**
     * Tells whether the text can be the location of the bookmark: it is an absolute URI, and no other bookmark of the
     * selected group leads to it, as a group holds one bookmark of a directory.
     *
     * @param bookmark the bookmark whose location is edited
     * @param text the text the user typed
     * @return {@code true} if the text can be used
     */
    protected boolean isUriValid(StorageFile bookmark, String text) {
        var target = BookmarkUris.parse(text);
        var group = getGroup();
        if (target == null) {
            return false;
        }
        return group == null || storage.getLinks(target).stream()
                .noneMatch(l -> BookmarkUris.groupNameOf(l).equals(group.getName())
                        && !l.getUri().equals(bookmark.getUri()));
    }

    /**
     * Gives a bookmark of the selected group its location; a bookmark that was just added stays with it.
     *
     * @param index the index of the bookmark in the group
     * @param uri the location, which must be valid
     */
    protected void onChangeBookmarkUri(int index, String uri) {
        var target = BookmarkUris.parse(uri);
        if (target == null) {
            return;
        }
        var bookmark = bookmarks.get(index);
        if (isNewBookmark(index)) {
            this.newBookmarkName = null;
        }
        perform(() -> storage.updateLinkTarget(bookmark.getUri(), target, OperationType.PRIMARY));
        refreshBookmarks(bookmark.getName());
    }

    /**
     * Removes the selected bookmark; does nothing if no bookmark is selected.
     */
    protected void onRemoveBookmark() {
        var bookmark = getBookmark();
        if (bookmark != null) {
            perform(() -> storage.delete(bookmark.getUri(), OperationType.PRIMARY));
            refreshGroups(null);
            refreshBookmarks(null);
        }
    }

    /**
     * Tells whether the name can be the name of the bookmark.
     *
     * @param bookmark the bookmark that is edited
     * @param name the name the user typed
     * @return {@code true} if the name is not blank, has no slash and no other bookmark of the group has it
     */
    protected boolean isBookmarkNameValid(StorageFile bookmark, String name) {
        var trimmed = name.trim();
        return isValidName(trimmed) && !isNameTaken(bookmarks, trimmed, bookmark);
    }

    /**
     * Gives a bookmark of the selected group a new name; a bookmark that was just added keeps waiting for its
     * location.
     *
     * @param index the index of the bookmark in the group
     * @param name the new name, which must be valid
     */
    protected void onRenameBookmark(int index, String name) {
        var bookmark = bookmarks.get(index);
        var trimmed = name.trim();
        if (isNewBookmark(index)) {
            this.newBookmarkName = trimmed;
        }
        if (!trimmed.equals(bookmark.getName())) {
            perform(() -> storage.renameFile(bookmark.getUri(), trimmed, OperationType.PRIMARY));
        }
        refreshBookmarks(trimmed);
    }

    /**
     * Moves a bookmark to a new position within the selected group.
     *
     * @param from the current index of the bookmark
     * @param to the index the bookmark has after the move
     */
    protected void onMoveBookmark(int from, int to) {
        var bookmark = bookmarks.get(from);
        perform(() -> storage.reorder(bookmark.getUri(), to, OperationType.PRIMARY));
        refreshBookmarks(bookmark.getName());
    }

    /**
     * Moves a bookmark of the selected group to the end of another group; does nothing if that group has a bookmark
     * with the same name.
     *
     * @param index the index of the bookmark in the selected group
     * @param target the group to move the bookmark to
     */
    protected void onMoveBookmarkToGroup(int index, StorageFile target) {
        var bookmark = bookmarks.get(index);
        if (target.equals(getGroup())) {
            return;
        }
        perform(() -> storage.move(bookmark.getUri(), childUri(target, bookmark.getName()), OperationType.PRIMARY));
        refreshGroups(null);
        refreshBookmarks(null);
    }

    /**
     * Asks the user for a file and, once the user confirms it, replaces all the groups and bookmarks with the ones of
     * the file.
     */
    protected void onImport() {
        var chooser = openFileChooser(FileChooserType.OPEN);
        chooser.setOnResult(buttonName -> {
            var file = buttonName == FileChooserDialogButtons.OPEN ? chooser.getResult() : null;
            chooser.closeSafely();
            var path = file == null ? null : toLocalPath(file);
            if (path != null) {
                confirmImport(path);
            }
        });
        chooser.setVisible(true);
    }

    /**
     * Asks the user for a file and writes all the groups and bookmarks to it.
     */
    protected void onExport() {
        var chooser = openFileChooser(FileChooserType.SAVE_AS);
        chooser.setFileName(EXPORT_FILE_NAME);
        chooser.setOnResult(buttonName -> {
            var file = buttonName == FileChooserDialogButtons.SAVE ? chooser.getResult() : null;
            chooser.closeSafely();
            var path = file == null ? null : toLocalPath(file);
            if (path != null) {
                transfer(() -> storage.save(path), StorageUiBundle.Bookmark.EXPORT_FAILED);
            }
        });
        chooser.setVisible(true);
    }

    @Override
    protected BookmarksDialogConfig getConfig() {
        return (BookmarksDialogConfig) super.getConfig();
    }

    @Override
    protected void loadStateFromConfig() {
        super.loadStateFromConfig();
        setDividerPosition(getConfig().getDividerPosition());
    }

    @Override
    protected void observeStateForConfig() {
        super.observeStateForConfig();
        ConfigUtils.observe(dividerPosition, getConfig(), BookmarksDialogConfig::setDividerPosition);
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        setTitle(I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Bookmark.TITLE));
        setIcon(StorageIcons.BOOKMARKS);
        setRightButtons(BookmarksDialogButtons.CLOSE);
        group.addListener((ov, oldV, newV) -> onGroupChanged(newV));
        storage.addListener(storageListener);
        refreshGroups(null);
        if (!groups.isEmpty()) {
            setGroup(groups.get(0));
        }
    }

    @Override
    protected void postDeinitialize() {
        super.postDeinitialize();
        storage.removeListener(storageListener);
    }

    /**
     * Written directly by the View; direct invocation by user code results in undefined behavior.
     */
    ReadOnlyObjectWrapper<@Nullable StorageFile> groupWrapper() {
        return group;
    }

    ObservableSource<@Nullable StorageFile> groupSource() {
        return groupSource;
    }

    /**
     * Written directly by the View; direct invocation by user code results in undefined behavior.
     */
    ReadOnlyObjectWrapper<@Nullable StorageFile> bookmarkWrapper() {
        return bookmark;
    }

    ObservableSource<@Nullable StorageFile> bookmarkSource() {
        return bookmarkSource;
    }

    /**
     * Written directly by the View; direct invocation by user code results in undefined behavior.
     */
    ReadOnlyDoubleWrapper dividerPositionWrapper() {
        return dividerPosition;
    }

    ObservableSource<Double> dividerPositionSource() {
        return dividerPositionSource;
    }

    /**
     * Shows the bookmarks of the newly selected group. While the groups are read again, the selection is cleared for
     * a moment, which changes nothing.
     */
    private void onGroupChanged(@Nullable StorageFile selected) {
        if (selected == null) {
            return;
        }
        if (!selected.getUri().equals(shownGroupUri)) {
            onCancelNewBookmark();
            this.shownGroupUri = selected.getUri();
        }
        refreshBookmarks(null);
    }

    private void removeGroup(StorageFile group) {
        perform(() -> storage.delete(group.getUri(), OperationType.PRIMARY));
        refreshGroups(null);
    }

    /**
     * Reads the groups and the numbers of their bookmarks again. When the groups have changed, the group with the
     * name, or else the one selected before, is selected again.
     */
    private void refreshGroups(@Nullable String selectName) {
        List<StorageFile> fresh;
        var counts = new HashMap<URI, Integer>();
        try {
            fresh = storage.getDirectories(storage.getUri(), OperationType.SECONDARY);
            for (var group : fresh) {
                counts.put(group.getUri(), storage.getFiles(group.getUri(), OperationType.SECONDARY).size());
            }
        } catch (IOException ex) {
            logger.warn("{} Couldn't read the bookmark groups", getDescriptor().getLogPrefix(), ex);
            return;
        }
        modifiableCountsByGroup.keySet().retainAll(counts.keySet());
        modifiableCountsByGroup.putAll(counts);
        var selected = getGroup();
        var name = selectName != null ? selectName : (selected == null ? null : selected.getName());
        if (!fresh.equals(modifiableGroups)) {
            modifiableGroups.setAll(fresh);
            var index = indexOfName(groups, name);
            if (index >= 0) {
                setGroup(groups.get(index));
            }
        } else if (selectName != null) {
            var index = indexOfName(groups, selectName);
            if (index >= 0 && !groups.get(index).equals(selected)) {
                setGroup(groups.get(index));
            }
        }
    }

    /**
     * Reads the bookmarks of the selected group again. When they have changed, the bookmark with the name, or else
     * the one selected before, is selected again.
     */
    private void refreshBookmarks(@Nullable String selectName) {
        var group = getGroup();
        List<StorageFile> fresh = List.of();
        if (group != null) {
            try {
                fresh = storage.getFiles(group.getUri(), OperationType.SECONDARY);
            } catch (IOException ex) {
                logger.warn("{} Couldn't read the bookmarks of {}", getDescriptor().getLogPrefix(), group.getUri(),
                        ex);
            }
        }
        var selected = getBookmark();
        var name = selectName != null ? selectName : (selected == null ? null : selected.getName());
        if (!isSameBookmarks(fresh, modifiableBookmarks)) {
            modifiableBookmarks.setAll(fresh);
            var index = indexOfName(bookmarks, name);
            if (index >= 0) {
                setBookmark(bookmarks.get(index));
            }
        } else if (selectName != null) {
            var index = indexOfName(bookmarks, selectName);
            if (index >= 0 && !bookmarks.get(index).equals(selected)) {
                setBookmark(bookmarks.get(index));
            }
        }
    }

    private FileChooserDialogPort openFileChooser(FileChooserType type) {
        var contextAccess = getParams().getContextAccess();
        var chooserConfig = contextAccess.getConfigManager().getOrCreateConfig(ChooserDialogConfig.class,
                ChooserDialogConfig::new);
        var params = new FileChooserDialogParams(chooserConfig, getWindowType(), contextAccess, storageRegistry,
                type);
        var chooser = getComposer().openFileChooser(params);
        var bookmarkFilter = new ExtensionFilter(I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Bookmark.FILES),
                false, "*.xml");
        chooser.setExtensionFilters(List.of(bookmarkFilter, new ExtensionFilter(
                I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Bookmark.ALL_FILES), false, "*.*")));
        chooser.setExtensionFilter(bookmarkFilter);
        return chooser;
    }

    /**
     * Returns the path of a file of a local disk, the only kind of file the data of the storage is read from and
     * written to, or tells the user that the file can't be used.
     */
    private @Nullable Path toLocalPath(StorageFile file) {
        var uri = file.getUri();
        if ("file".equals(uri.getScheme())) {
            return Path.of(uri);
        }
        showWarning(I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Bookmark.LOCAL_ONLY));
        return null;
    }

    private void confirmImport(Path path) {
        var params = new AlertDialogParams(getWindowType(), getSettings(), getBundleRegistry(),
                AlertDialogType.CONFIRMATION);
        var dialog = getComposer().openAlertDialog(params);
        dialog.setMessage(I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Bookmark.IMPORT_CONFIRMATION));
        dialog.setOnResult((buttonName) -> {
            dialog.closeSafely();
            if (buttonName == AlertDialogButtons.YES) {
                transfer(() -> storage.restore(path), StorageUiBundle.Bookmark.IMPORT_FAILED);
            }
        });
        dialog.setVisible(true);
    }

    /**
     * Reads or writes the data file in the background and tells the user if it fails. An import is shown by the
     * listener of the storage, as the storage reports it.
     *
     * @param failureKey the key of the warning, with a placeholder for the reason
     */
    private void transfer(FileTransfer transfer, TextKey failureKey) {
        Thread.startVirtualThread(() -> {
            try {
                transfer.run();
            } catch (Exception ex) {
                logger.warn("{} The bookmarks couldn't be transferred", getDescriptor().getLogPrefix(), ex);
                UiExecutor.execute(() -> showWarning(I18nUtils.getText(getBundleRegistry(), failureKey)
                        .formatted(ex.getMessage())));
            }
        });
    }

    private void showWarning(String text) {
        var params = new AlertDialogParams(getWindowType(), getSettings(), getBundleRegistry(),
                AlertDialogType.WARNING);
        var dialog = getComposer().openAlertDialog(params);
        dialog.setMessage(text);
        dialog.setOnResult((buttonName) -> dialog.closeSafely());
        dialog.setVisible(true);
    }

    /**
     * Makes a change of the storage and tells the user if it fails.
     *
     * @return {@code true} if the change was made
     */
    private boolean perform(StorageAction action) {
        try {
            action.run();
            return true;
        } catch (IOException | IllegalArgumentException | UnsupportedOperationException ex) {
            logger.warn("{} The bookmarks couldn't be changed", getDescriptor().getLogPrefix(), ex);
            showWarning(I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Bookmark.CHANGE_FAILED)
                    .formatted(ex.getMessage()));
            return false;
        }
    }
}
