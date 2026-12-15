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
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.close.CloseCheckResult;
import com.techsenger.shellfx.core.close.ClosePreparationResult;
import com.techsenger.shellfx.core.dialog.AbstractDialogViewModel;
import com.techsenger.shellfx.core.window.WindowComposer;
import com.techsenger.shellfx.material.RequestSetter;
import com.techsenger.shellfx.storage.base.BookmarkStorage;
import com.techsenger.shellfx.storage.base.OperationType;
import com.techsenger.shellfx.storage.base.StorageFile;
import java.io.IOException;
import java.net.URI;
import com.techsenger.toolkit.fx.value.ObservableSource;
import com.techsenger.toolkit.fx.value.SimpleObservableSource;
import com.techsenger.toolkit.fx.value.ValueUtils;
import java.util.function.Consumer;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The base of the dialogs that add a bookmark of a directory and edit the bookmarks it has: the groups of the
 * storage, the group, the name and the URI of a bookmark and the check of the name.
 *
 * @author Pavel Castornii
 */
public abstract class AbstractBookmarkDialogViewModel<C extends WindowComposer> extends AbstractDialogViewModel<C>
        implements BookmarkDialogPort {

    private static final Logger logger = LoggerFactory.getLogger(AbstractBookmarkDialogViewModel.class);

    private final BookmarkStorage storage;

    private final ObservableList<StorageFile> modifiableGroups = FXCollections.observableArrayList();

    private final ObservableList<StorageFile> groups = FXCollections.unmodifiableObservableList(modifiableGroups);

    private final ReadOnlyObjectWrapper<@Nullable StorageFile> group = new ReadOnlyObjectWrapper<>();

    private final ObservableSource<@Nullable StorageFile> groupSource = new SimpleObservableSource<>();

    private final StringProperty name = new SimpleStringProperty("");

    private final StringProperty uri = new SimpleStringProperty("");

    private final ReadOnlyBooleanWrapper groupInvalid = new ReadOnlyBooleanWrapper();

    private final ReadOnlyBooleanWrapper nameInvalid = new ReadOnlyBooleanWrapper();

    private final ReadOnlyBooleanWrapper uriInvalid = new ReadOnlyBooleanWrapper();

    public AbstractBookmarkDialogViewModel(BookmarkDialogParams params) {
        super(params);
        this.storage = params.getContextAccess().getFileStorageRegistry().getBookmarkStorage().orElseThrow();
        this.uri.set(getDirectory().getUri().toString());
        refreshGroups();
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
    public String getName() {
        return name.get();
    }

    @Override
    public void setName(String name) {
        this.name.set(name);
    }

    @Override
    public StringProperty nameProperty() {
        return name;
    }

    @Override
    public String getUri() {
        return uri.get();
    }

    @Override
    public void setUri(String uri) {
        this.uri.set(uri);
    }

    @Override
    public StringProperty uriProperty() {
        return uri;
    }

    /**
     * Returns the groups a bookmark can be put into.
     *
     * @return the groups in their order
     */
    public @Unmodifiable ObservableList<StorageFile> getGroups() {
        return groups;
    }

    @Override
    protected BookmarkDialogParams getParams() {
        return (BookmarkDialogParams) super.getParams();
    }

    @Override
    protected BookmarkDialogConfig getConfig() {
        return (BookmarkDialogConfig) super.getConfig();
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        // the name and the URI are checked against the group, so the first call checks all of them
        ValueUtils.callAndAddListener(group, (ov, oldV, newV) -> {
            updateGroupInvalid();
            updateNameInvalid();
            updateUriInvalid();
        });
        name.addListener((ov, oldV, newV) -> updateNameInvalid());
        uri.addListener((ov, oldV, newV) -> updateUriInvalid());
    }

    protected BookmarkStorage getStorage() {
        return storage;
    }

    protected StorageFile getDirectory() {
        return getParams().getDirectory();
    }

    /**
     * Reads the groups of the storage again; the chosen group is kept only if the list still holds an equal one.
     */
    protected void refreshGroups() {
        try {
            modifiableGroups.setAll(storage.getDirectories(storage.getUri(), OperationType.SECONDARY));
        } catch (IOException ex) {
            logger.warn("Couldn't read the bookmark groups", ex);
            modifiableGroups.clear();
        }
    }

    /**
     * Tells whether a bookmark of the group other than the edited one has the name.
     *
     * @param selected the group
     * @param candidate the name to check
     * @return {@code true} if the name is taken, or if the bookmarks of the group can't be read
     */
    protected boolean isNameTaken(StorageFile selected, String candidate) {
        try {
            return storage.getFiles(selected.getUri(), OperationType.SECONDARY).stream()
                    .anyMatch(f -> f.getName().equals(candidate) && !isEdited(f));
        } catch (IOException ex) {
            logger.warn("Couldn't read the bookmarks of {}", selected.getUri(), ex);
            return true;
        }
    }

    /**
     * Tells whether a bookmark of the group other than the edited one leads to the target; a group holds one bookmark
     * of a directory.
     *
     * @param selected the group
     * @param target the location to check
     * @return {@code true} if the group has another bookmark of the target
     */
    protected boolean isTargetTaken(StorageFile selected, URI target) {
        return storage.getLinks(target).stream()
                .anyMatch(l -> BookmarkUris.groupNameOf(l).equals(selected.getName()) && !isEdited(l));
    }

    /**
     * Tells whether the bookmark can be in the group; a chosen group is invalid if it can't.
     *
     * @param selected the chosen group
     * @return {@code true} by default, as a new bookmark can be put into any group
     */
    protected boolean isGroupAccepted(StorageFile selected) {
        return true;
    }

    /**
     * Tells whether the bookmark is the one the dialog edits, which doesn't clash with its own name and location.
     *
     * @param bookmark a bookmark of the chosen group
     * @return {@code false} by default, as a new bookmark clashes with every other one
     */
    protected boolean isEdited(StorageFile bookmark) {
        return false;
    }

    /**
     * Checks the group again, for example after the edited bookmark has changed; it is checked on every change of the
     * group anyway.
     */
    protected void updateGroupInvalid() {
        var selected = group.get();
        groupInvalid.set(selected == null || !isGroupAccepted(selected));
    }

    /**
     * Checks the name again, for example after the edited bookmark has changed; the name is checked on every change of
     * the name and of the group anyway.
     */
    protected void updateNameInvalid() {
        var trimmed = name.get().trim();
        var selected = group.get();
        nameInvalid.set(trimmed.isEmpty() || trimmed.indexOf('/') >= 0
                || (selected != null && isNameTaken(selected, trimmed)));
    }

    /**
     * Checks the location again, for example after the edited bookmark has changed; it is checked on every change of
     * the location and of the group anyway.
     */
    protected void updateUriInvalid() {
        var target = BookmarkUris.parse(uri.get());
        var selected = group.get();
        uriInvalid.set(target == null || (selected != null && isTargetTaken(selected, target)));
    }

    /**
     * Framework contract: written directly by the view to report the group the combo box has selected. Direct
     * invocation by user code results in undefined behavior.
     */
    ReadOnlyObjectWrapper<@Nullable StorageFile> groupWrapper() {
        return group;
    }

    ObservableSource<@Nullable StorageFile> groupSource() {
        return groupSource;
    }

    /**
     * Tells whether no group is chosen or the bookmark can't be in the chosen one.
     */
    boolean isGroupInvalid() {
        return groupInvalid.get();
    }

    ReadOnlyBooleanProperty groupInvalidProperty() {
        return groupInvalid.getReadOnlyProperty();
    }

    boolean isNameInvalid() {
        return nameInvalid.get();
    }

    ReadOnlyBooleanProperty nameInvalidProperty() {
        return nameInvalid.getReadOnlyProperty();
    }

    /**
     * Tells whether the location is blank, not an absolute URI, or the target of another bookmark of the group.
     */
    boolean isUriInvalid() {
        return uriInvalid.get();
    }

    ReadOnlyBooleanProperty uriInvalidProperty() {
        return uriInvalid.getReadOnlyProperty();
    }
}
