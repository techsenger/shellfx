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

package com.techsenger.shellfx.storage.ui.location;

import com.techsenger.annotations.Nullable;
import com.techsenger.annotations.Unmodifiable;
import com.techsenger.shellfx.core.area.AbstractAreaViewModel;
import com.techsenger.shellfx.core.settings.SettingsListener;
import com.techsenger.shellfx.core.settings.ShellSettings;
import com.techsenger.shellfx.material.UiExecutor;
import com.techsenger.shellfx.material.theme.Theme;
import com.techsenger.shellfx.storage.base.FileStorage;
import com.techsenger.shellfx.storage.base.FormatException;
import com.techsenger.shellfx.storage.base.OperationType;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.ui.StorageShellContextAccess;
import java.io.IOException;
import java.net.URI;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @param <C> the composer type
 * @author Pavel Castornii
 */
public class LocationBarViewModel<C extends LocationBarComposer> extends AbstractAreaViewModel<C>
        implements LocationBarPort {

    private static final Logger logger = LoggerFactory.getLogger(LocationBarViewModel.class);

    /**
     * Returns the file of a location typed by the user from the storage that recognizes it; when roots are nested, as
     * a volume mounted into a directory of another one, the storage with the most specific root is taken.
     *
     * @throws FormatException if no storage recognizes the location
     * @throws IOException if the storage can't give the file
     */
    private static StorageFile findLocationFile(List<? extends FileStorage> storages, String location)
            throws FormatException, IOException {
        @Nullable FileStorage found = null;
        @Nullable URI foundUri = null;
        for (var storage : storages) {
            try {
                var uri = storage.getLocationConverter().fromLocation(location);
                if (storage.refersToStorage(uri) && (found == null
                        || storage.getUri().toString().length() > found.getUri().toString().length())) {
                    found = storage;
                    foundUri = uri;
                }
            } catch (FormatException ex) {
                logger.debug("'{}' is not a location of {}: {}", location, storage, ex.getMessage());
            }
        }
        if (found == null || foundUri == null) {
            throw new FormatException("No storage recognizes '" + location + "'");
        }
        return found.getFile(foundUri, OperationType.SECONDARY);
    }

    private final SettingsListener settingsListener = this::applySettings;

    private final ReadOnlyObjectWrapper<Theme> theme = new ReadOnlyObjectWrapper<>();

    private final ObservableList<StorageFile> modifiablePathFiles = FXCollections.observableArrayList();

    private final ObservableList<StorageFile> pathFiles =
            FXCollections.unmodifiableObservableList(modifiablePathFiles);

    private final BooleanProperty showStorageIcon = new SimpleBooleanProperty();

    private final ReadOnlyBooleanWrapper editMode = new ReadOnlyBooleanWrapper();

    private final ReadOnlyBooleanWrapper locationInvalid = new ReadOnlyBooleanWrapper();

    private final ObjectProperty<@Nullable StorageFile> directory = new SimpleObjectProperty<>();

    private final BooleanProperty leafDirectory = new SimpleBooleanProperty(true);

    private final ReadOnlyObjectWrapper<@Nullable StorageFile> actionFile = new ReadOnlyObjectWrapper<>();

    /**
     * The most recently requested popup anchor - an arrow's parent, or a clicked storage-root segment - used
     * only to detect whether an in-flight {@link #onArrowClicked}/{@link #onSegmentClicked} result has been
     * superseded by a newer click, so a stale result is discarded instead of overwriting a popup already open
     * for the newer one.
     */
    private volatile @Nullable StorageFile requestedPopupAnchor;

    public LocationBarViewModel(LocationBarParams params) {
        super(params);
    }

    @Override
    public @Unmodifiable ObservableList<StorageFile> getPathFiles() {
        return pathFiles;
    }

    @Override
    public boolean isShowStorageIcon() {
        return showStorageIcon.get();
    }

    @Override
    public void setShowStorageIcon(boolean showStorageIcon) {
        this.showStorageIcon.set(showStorageIcon);
    }

    @Override
    public BooleanProperty showStorageIconProperty() {
        return showStorageIcon;
    }

    @Override
    public boolean isEditMode() {
        return editMode.get();
    }

    @Override
    public ReadOnlyBooleanProperty editModeProperty() {
        return editMode.getReadOnlyProperty();
    }

    @Override
    public @Nullable StorageFile getDirectory() {
        return directory.get();
    }

    @Override
    public void setDirectory(StorageFile directory) {
        if (Objects.equals(this.directory.get(), directory)) {
            logger.debug("{} Skipped setDirectory: already current", getDescriptor().getLogPrefix());
            return;
        }
        var old = this.directory.get();
        this.directory.set(directory);
        logger.debug("{} Processing setDirectory; old directory: {}, new directory: {}",
                getDescriptor().getLogPrefix(), old, directory);
        Thread.startVirtualThread(() -> {
            try {
                var path = directory.getStorage().getHierarchy(directory.getUri(), OperationType.SECONDARY);
                UiExecutor.execute(() -> {
                    if (!Objects.equals(this.directory.get(), directory)) {
                        logger.debug("{} Discarded stale setDirectory result for {}: current directory is now {}",
                                getDescriptor().getLogPrefix(), directory.getUri(), this.directory.get());
                        return;
                    }
                    modifiablePathFiles.setAll(path);
                    var popup = getComposer().getFolderPopupPort();
                    if (popup != null) {
                        popup.closeSafely();
                    }
                    editMode.set(false);
                    locationInvalid.set(false);
                });
            } catch (IOException ex) {
                logger.error("{} Failed to build ancestor path for {}", getDescriptor().getLogPrefix(),
                        directory.getUri(), ex);
            }
        });
    }

    @Override
    public ObjectProperty<@Nullable StorageFile> directoryProperty() {
        return directory;
    }

    @Override
    public boolean isLeafDirectory() {
        return leafDirectory.get();
    }

    @Override
    public void setLeafDirectory(boolean leafDirectory) {
        this.leafDirectory.set(leafDirectory);
    }

    @Override
    public BooleanProperty leafDirectoryProperty() {
        return leafDirectory;
    }

    @Override
    public @Nullable StorageFile getActionFile() {
        return actionFile.get();
    }

    @Override
    public ReadOnlyObjectProperty<@Nullable StorageFile> actionFileProperty() {
        return actionFile.getReadOnlyProperty();
    }

    @Override
    protected LocationBarParams getParams() {
        return (LocationBarParams) super.getParams();
    }

    @Override
    protected void preInitialize() {
        super.preInitialize();
        applySettings();
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        getContextAccess().getSettings().addListener(settingsListener);
        directory.addListener((ov, oldV, newV) -> leafDirectory.set(true));
    }

    @Override
    protected void preDeinitialize() {
        super.preDeinitialize();
        getContextAccess().getSettings().removeListener(settingsListener);
    }

    protected Theme getTheme() {
        return theme.get();
    }

    protected ReadOnlyObjectProperty<Theme> themeProperty() {
        return theme.getReadOnlyProperty();
    }

    /**
     * Tells whether the location the user entered last couldn't be navigated to; it stays so until the user presses
     * a key in the text field or the edit mode ends.
     */
    protected boolean isLocationInvalid() {
        return locationInvalid.get();
    }

    protected ReadOnlyBooleanProperty locationInvalidProperty() {
        return locationInvalid.getReadOnlyProperty();
    }

    /**
     * Called by the view when the context menu of a segment is requested, so the handlers of its items know the
     * folder.
     *
     * @param segment the segment the menu is requested for
     */
    protected void onContextRequested(StorageFile segment) {
        actionFile.set(segment);
    }

    /**
     * Called by the view when the user clicks past the last segment, requesting the switch to edit mode.
     */
    protected void onEditPath() {
        if (pathFiles.isEmpty()) {
            return;
        }
        editMode.set(true);
    }

    /**
     * Called by the view when the user commits a path typed in edit mode (e.g. presses Enter). The view stays
     * in edit mode until this resolves; success closes edit mode, failure leaves it open, so the typed text
     * isn't lost, and marks the location as invalid.
     *
     * @param location the entered location, in the syntax of any of the storages, so it may lead to another storage
     */
    protected void onPathEntered(String location) {
        if (this.directory.get() == null) {
            return;
        }
        Thread.startVirtualThread(() -> {
            try {
                var file = findLocationFile(getContextAccess().getFileStorageRegistry().getAllStorages(), location);
                UiExecutor.execute(() -> setDirectory(file));
            } catch (FormatException | IOException ex) {
                logger.error("{} Failed to navigate to entered location {}", getDescriptor().getLogPrefix(),
                        location, ex);
                UiExecutor.execute(() -> {
                    if (editMode.get()) {
                        locationInvalid.set(true);
                    }
                });
            }
        });
    }

    /**
     * Called by the view when the user cancels editing — Escape key, or the text field losing focus.
     */
    protected void onEditCancelled() {
        editMode.set(false);
        locationInvalid.set(false);
    }

    /**
     * Called by the view when the user presses a key in the text field other than the one that commits the path,
     * which means the user has seen that the location is invalid.
     */
    protected void onEditKeyPressed() {
        locationInvalid.set(false);
    }

    /**
     * Called by the view when the user clicks a segment button. Storage-root segments open the list of all
     * available storages instead of navigating directly.
     *
     * @param segment the clicked segment
     */
    protected void onSegmentClicked(StorageFile segment) {
        if (segment.isRoot()) {
            requestedPopupAnchor = segment;
            Thread.startVirtualThread(() -> {
                var roots = getContextAccess().getFileStorageRegistry().getAllStorages().stream()
                        .map(storage -> storage.getRoot()).toList();
                UiExecutor.execute(() -> {
                    if (!Objects.equals(this.requestedPopupAnchor, segment)) {
                        return;
                    }
                    openFolderPopup(roots, pathFiles.isEmpty() ? null : pathFiles.get(0));
                });
            });
        } else {
            setDirectory(segment);
        }
    }

    /**
     * Called by the view when the user clicks the button that stands for the segments hidden because of the lack of
     * space.
     *
     * @param hiddenSegments the hidden segments
     */
    protected void onHiddenSegmentsClicked(List<StorageFile> hiddenSegments) {
        openFolderPopup(hiddenSegments, null);
    }

    /**
     * Called by the view when the user clicks the chevron following {@code parent}, requesting its child
     * directories for the dropdown.
     *
     * @param parent the segment whose trailing arrow was clicked
     */
    protected void onArrowClicked(StorageFile parent) {
        requestedPopupAnchor = parent;
        Thread.startVirtualThread(() -> {
            try {
                var directories = parent.getStorage().getDirectories(parent.getUri(), OperationType.SECONDARY);
                directories.sort(Comparator.comparing(StorageFile::getName, String.CASE_INSENSITIVE_ORDER));
                UiExecutor.execute(() -> {
                    if (!Objects.equals(this.requestedPopupAnchor, parent)) {
                        return;
                    }
                    var parentIndex = pathFiles.indexOf(parent);
                    openFolderPopup(directories, parentIndex >= 0 && parentIndex + 1 < pathFiles.size()
                            ? pathFiles.get(parentIndex + 1) : null);
                });
            } catch (IOException ex) {
                logger.error("{} Failed to load directories for {}", getDescriptor().getLogPrefix(),
                        parent.getUri(), ex);
            }
        });
    }

    String getEditText() {
        var dir = this.directory.get();
        if (dir == null) {
            return "";
        }
        return dir.getStorage().getLocationConverter().toLocation(dir.getUri());
    }

    ShellSettings getSettings() {
        return getContextAccess().getSettings();
    }

    /**
     * Opens the popup with the files. A file the user picks in it becomes the directory, even if it is a storage root.
     */
    private void openFolderPopup(List<StorageFile> files, @Nullable StorageFile initialFile) {
        var params = new FolderPopupParams(getContextAccess(), files, initialFile, isShowStorageIcon());
        var port = getComposer().openFolderPopup(params);
        if (port != null) {
            port.setOnSubmit(file -> {
                // only hidden: closing it here as well would close it twice, as the listener below closes it
                port.setVisible(false);
                setDirectory(file);
            });
            // the popup is closed only here, when it gets hidden: by the user leaving it or after a file is picked
            port.visibleProperty().addListener((ov, oldV, newV) -> {
                if (oldV && !newV) {
                    port.closeSafely();
                }
            });
            port.setVisible(true);
            port.requestFocus();
        }
    }

    private void applySettings() {
        theme.set(getContextAccess().getSettings().getAppearance().getTheme());
    }

    private StorageShellContextAccess getContextAccess() {
        return getParams().getContextAccess();
    }
}
