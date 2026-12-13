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

package com.techsenger.shellfx.storage.ui.chooser;

import com.google.errorprone.annotations.concurrent.LazyInit;
import com.techsenger.annotations.Nullable;
import com.techsenger.annotations.Unmodifiable;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.close.CloseCheckResult;
import com.techsenger.shellfx.core.close.ClosePreparationResult;
import com.techsenger.shellfx.core.config.ConfigUtils;
import com.techsenger.shellfx.core.dialog.AbstractDialogViewModel;
import com.techsenger.shellfx.core.settings.AppearanceSettings;
import com.techsenger.shellfx.core.settings.SettingsListener;
import com.techsenger.shellfx.dialogs.alert.AlertDialogParams;
import com.techsenger.shellfx.dialogs.alert.AlertDialogType;
import com.techsenger.shellfx.material.RequestSetter;
import com.techsenger.shellfx.material.UiExecutor;
import com.techsenger.shellfx.material.button.ResultButtonName;
import com.techsenger.shellfx.material.table.TableColumnInfo;
import com.techsenger.shellfx.material.table.TableColumnName;
import com.techsenger.shellfx.material.table.TableConfig;
import com.techsenger.shellfx.material.theme.Theme;
import com.techsenger.shellfx.shared.navigation.NavigationHistory;
import com.techsenger.shellfx.shared.navigation.ReadOnlyNavigationHistory;
import com.techsenger.shellfx.storage.base.Comparators;
import com.techsenger.shellfx.storage.base.FileEntryType;
import com.techsenger.shellfx.storage.base.FileOperations;
import com.techsenger.shellfx.storage.base.FileState;
import com.techsenger.shellfx.storage.base.FileStorage;
import com.techsenger.shellfx.storage.base.FileStorageUtils;
import com.techsenger.shellfx.storage.base.OperationType;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.base.StorageListener;
import com.techsenger.shellfx.storage.base.StorageProvider;
import com.techsenger.shellfx.storage.base.UriUtils;
import com.techsenger.shellfx.storage.base.async.AsyncResult;
import com.techsenger.shellfx.storage.base.async.AsyncStatus;
import com.techsenger.shellfx.storage.base.async.AsyncTask;
import com.techsenger.shellfx.storage.base.async.DefaultFileProvider;
import com.techsenger.shellfx.storage.base.async.DefaultFileRefiner;
import com.techsenger.shellfx.storage.base.async.FileProvider;
import com.techsenger.shellfx.storage.base.async.FileRefinement;
import com.techsenger.shellfx.storage.base.async.FileRefiner;
import com.techsenger.shellfx.storage.base.async.TwoPhaseSortPolicy;
import com.techsenger.shellfx.storage.base.registries.FileStorageRegistry;
import com.techsenger.shellfx.storage.ui.StorageErrors;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarkSupport;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import com.techsenger.shellfx.storage.ui.location.LocationBarParams;
import com.techsenger.shellfx.storage.ui.place.CustomPlaceGroup;
import com.techsenger.shellfx.storage.ui.place.PlacesAreaParams;
import com.techsenger.toolkit.fx.value.ObservableSource;
import com.techsenger.toolkit.fx.value.SimpleObservableSource;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;
import javafx.scene.control.TableColumn;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The view model shared by the chooser dialogs. The current directory is shown in three places at once - the location
 * bar, the places area and the list of files - and the user can change it in any of them or go back and forward.
 *
 * <p>A subclass decides which files of a directory are shown and what the main button chooses.
 *
 * @param <C> the composer type
 * @author Pavel Castornii
 */
public abstract class AbstractChooserDialogViewModel<C extends ChooserDialogComposer>
        extends AbstractDialogViewModel<C> implements ChooserDialogPort {

    private enum EditType {
        NEW_DIRECTORY, RENAME_FILE
    }

    private static final Logger logger = LoggerFactory.getLogger(AbstractChooserDialogViewModel.class);

    private final FileStorageRegistry storageRegistry;

    private final StorageProvider storageProvider;

    /**
     * The groups of places of the application, in the order they are shown.
     */
    private final List<CustomPlaceGroup> customGroups;

    private final SettingsListener settingsListener = this::applySettings;

    private @Nullable Theme decoratedTheme;

    // BASE ///////////////////////////////////////////////////

    private final ReadOnlyObjectWrapper<Mode> mode = new ReadOnlyObjectWrapper<>(Mode.LIST);

    private final ReadOnlyDoubleWrapper dividerPosition = new ReadOnlyDoubleWrapper();

    private final ObservableSource<Double> dividerPositionSource = new SimpleObservableSource<>();

    private final ObservableMap<TableColumnName, TableColumnInfo> columns = FXCollections.observableHashMap();

    private final ObjectProperty<@Nullable Comparator<StorageFile>> fileComparator = new SimpleObjectProperty<>();

    private Comparator<StorageFile> sortComparator = Comparators.directoryFirst(null);

    // BOOKMARK ///////////////////////////////////////////////////

    private final ReadOnlyBooleanWrapper bookmarked = new ReadOnlyBooleanWrapper();

    private final ReadOnlyBooleanWrapper bookmarkDisabled = new ReadOnlyBooleanWrapper(true);

    @LazyInit
    private BookmarkSupport bookmarkSupport;

    /**
     * Tells again whether the current directory is bookmarked after a change of the bookmarks; their listings are not
     * changes.
     */
    private final StorageListener bookmarkListener = (uri, operation, operationType) -> {
        if (operation != FileOperations.LIST) {
            UiExecutor.execute(this::updateBookmarkState);
        }
    };

    // DIRECTORY/FILES //////////////////////////////////////////

    private final ReadOnlyObjectWrapper<@Nullable StorageFile> directory = new ReadOnlyObjectWrapper<>();

    /**
     * The storage of the directory that is being opened and is not the current one yet, or {@code null} if no
     * directory is being opened.
     */
    private @Nullable FileStorage navigationStorage;

    /**
     * The URI of the directory that is being opened and is not the current one yet.
     */
    private @Nullable URI navigationUri;

    /**
     * What the directory that is being opened does to the history once it is listed.
     */
    private @Nullable Consumer<StorageFile> navigationHistoryChange;

    private final ObservableList<StorageFile> modifiableFiles = FXCollections.observableArrayList();

    private final ObservableList<StorageFile> files = FXCollections.unmodifiableObservableList(modifiableFiles);

    private final ReadOnlyIntegerWrapper selectedFileIndex = new ReadOnlyIntegerWrapper(-1);

    private final ReadOnlyObjectWrapper<@Nullable StorageFile> file = new ReadOnlyObjectWrapper<>();

    private final ObservableSource<Integer> selectFileSource = new SimpleObservableSource<>();

    private final ObservableSource<Integer> scrollToFileSource = new SimpleObservableSource<>();

    private final ObservableSource<Integer> editFileSource = new SimpleObservableSource<>();

    private @Nullable EditType editType;

    // FILE PROVISION, REFINEMENT, DECORATION ///////////////////

    private final FileProvider fileProvider;

    private final FileRefiner fileRefiner;

    private final TwoPhaseSortPolicy twoPhaseSortPolicy;

    private long loadToken;

    private final List<AsyncTask> tasks = new ArrayList<>();

    private final Queue<FileRefinement> refinements = new ConcurrentLinkedQueue<>();

    private final AtomicBoolean refinementsScheduled = new AtomicBoolean();

    /**
     * Tells the view that the icon and the style of the files are outdated, which happens when the second loading
     * phase refines them. The view decorates the files again from scratch.
     */
    private final ObservableSource<List<StorageFile>> decorateSource = new SimpleObservableSource<>();

    /**
     * Tells the view that only the style of the files is outdated, as a theme changes nothing else. The view keeps
     * their icons and resolves just the styles again.
     */
    private final ObservableSource<List<StorageFile>> restyleSource = new SimpleObservableSource<>();

    // OTHER //////////////////////////////////////////////////

    /**
     * The URIs of the directories the user has been in, for Back and Forward. A URI is resolved again when the user
     * goes back to it, as its storage may be gone by then.
     */
    private final NavigationHistory<URI> history = new NavigationHistory<>();

    private @Nullable StorageFile resultFile;

    public AbstractChooserDialogViewModel(ChooserDialogParams params) {
        super(params);
        this.storageRegistry = params.getStorageRegistry();
        this.storageProvider = storageRegistry::getAllStorages;
        var paramsProvider = params.getFileProvider();
        this.fileProvider = paramsProvider != null ? paramsProvider : createDefaultFileProvider(storageProvider);
        this.twoPhaseSortPolicy = params.getTwoPhaseSortPolicy();
        var paramsRefiner = params.getFileRefiner();
        this.fileRefiner = paramsRefiner != null ? paramsRefiner : createDefaultFileRefiner(storageProvider);
        this.customGroups = List.copyOf(params.getCustomGroups());
        fileComparator.addListener((obs, oldV, newV) -> this.sortComparator = Comparators.directoryFirst(newV));
        selectedFileIndex.addListener((obs, oldV, newV) -> this.file.set(computeFile()));
    }

    public BundleRegistry getBundleRegistry() {
        return getParams().getContextAccess().getBundleRegistry();
    }

    @Override
    public Mode getMode() {
        return mode.get();
    }

    @Override
    public void setMode(Mode mode) {
        this.mode.set(mode);
        if (this.selectedFileIndex.get() >= 0) {
            scrollToFileSource.next(selectedFileIndex.get());
        }
    }

    @Override
    public ReadOnlyObjectProperty<Mode> modeProperty() {
        return mode.getReadOnlyProperty();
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

    @Override
    public @Nullable StorageFile getDirectory() {
        return directory.get();
    }

    @Override
    public ReadOnlyObjectProperty<@Nullable StorageFile> directoryProperty() {
        return directory.getReadOnlyProperty();
    }

    @Override
    public @Unmodifiable ObservableList<StorageFile> getFiles() {
        return files;
    }

    @Override
    public @Nullable StorageFile getFile() {
        return file.get();
    }

    @Override
    public ReadOnlyObjectProperty<@Nullable StorageFile> fileProperty() {
        return file.getReadOnlyProperty();
    }

    @Override
    public int getFileIndex() {
        return selectedFileIndex.get();
    }

    @Override
    public ReadOnlyIntegerProperty fileIndexProperty() {
        return selectedFileIndex.getReadOnlyProperty();
    }

    @Override
    public ReadOnlyNavigationHistory<URI> getHistory() {
        return history;
    }

    public boolean isBookmarked() {
        return bookmarked.get();
    }

    public ReadOnlyBooleanProperty bookmarkedProperty() {
        return bookmarked.getReadOnlyProperty();
    }

    public boolean isBookmarkDisabled() {
        return bookmarkDisabled.get();
    }

    public ReadOnlyBooleanProperty bookmarkDisabledProperty() {
        return bookmarkDisabled.getReadOnlyProperty();
    }

    public void onBack() {
        moveInHistory(history.getIndex() - 1);
    }

    public void onForward() {
        moveInHistory(history.getIndex() + 1);
    }

    public void onNavigateUp() {
        var current = this.directory.get();
        if (current == null) {
            return;
        }
        var storage = current.getStorage();
        var parentUri = UriUtils.getParentUri(storage.getUri(), current.getUri());
        if (parentUri == null) {
            return;
        }
        navigateTo(storage, parentUri, current, this::pushHistory);
    }

    public void onRefresh() {
        reload(getFile());
    }

    public void onNewDirectory() {
        var storage = currentStorage();
        if (this.editType != null || storage == null) {
            return;
        }
        // creating a fake directory
        var dir = storage.createVirtual(null, FileEntryType.DIRECTORY,
                I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Chooser.NEW_FOLDER));
        modifiableFiles.add(0, dir);
        scrollToFileSource.next(0);
        editFileSource.next(0);
        this.editType = EditType.NEW_DIRECTORY;
    }

    /**
     * Bookmarks the current directory, asking the user for the group and the name, or opens the editing of its
     * bookmarks if it is bookmarked already.
     */
    public void onToggleBookmark() {
        var dir = this.directory.get();
        if (dir != null) {
            bookmarkSupport.toggle(dir);
        }
    }

    @Override
    public @Nullable StorageFile getResult() {
        return this.resultFile;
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
    protected ChooserDialogParams getParams() {
        return (ChooserDialogParams) super.getParams();
    }

    @Override
    protected ChooserDialogConfig getConfig() {
        return (ChooserDialogConfig) Objects.requireNonNull(super.getConfig());
    }

    @Override
    protected void loadStateFromConfig() {
        super.loadStateFromConfig();
        var config = getConfig();
        setMode(config.getMode());
        setDividerPosition(config.getDividerPosition());
        // put() one at a time, in index order: the view builds/appends the real column on each map change, so
        // this order also decides the columns' left-to-right order in the table
        config.getTable().getColumns().stream()
                .map(TableColumnInfo::new)
                .sorted(Comparator.comparingInt(TableColumnInfo::getIndex))
                .forEach((c) -> columns.put(c.getName(), c));
    }

    @Override
    protected void observeStateForConfig() {
        super.observeStateForConfig();
        var config = getConfig();
        ConfigUtils.observe(mode, config, ChooserDialogConfig::setMode);
        ConfigUtils.observe(dividerPosition, config, ChooserDialogConfig::setDividerPosition);
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        this.decoratedTheme = getSettings().getAppearance().getTheme();
        getSettings().addListener(this.settingsListener);
        showChildren();
        var navigated = false;
        var initialDir = getParams().getDirectory();
        if (initialDir != null) {
            var initialStorage = FileStorageUtils.findByUri(storageProvider.getStorages(), initialDir);
            if (initialStorage.isPresent()) {
                navigateTo(initialStorage.get(), initialDir, null, this::pushHistory);
                navigated = true;
            }
        }
        if (!navigated) {
            reload(null);
        }
        setRightButtons(ChooserDialogButtons.CANCEL, getMainButtonName());
        setButtonDefault(getMainButtonName(), true);
        setMinWidth(700);
        setMinHeight(400);
    }

    @Override
    protected void onResult(ResultButtonName name) {
        if (name == getMainButtonName()) {
            this.resultFile = computeResult();
            if (this.resultFile == null) {
                return;
            }
        }
        super.onResult(name);
    }

    @Override
    protected void postDeinitialize() {
        super.postDeinitialize();
        getSettings().removeListener(this.settingsListener);
        storageRegistry.getBookmarkStorage().ifPresent(s -> s.removeListener(bookmarkListener));
        // the results of the loading that is still running are not wanted any more
        loadToken++;
        cancelTasks();
    }

    /**
     * Returns the name of the main button of the dialog, the one that chooses the result; the dialog has it along with
     * the cancel button.
     *
     * @return the name, the same on every call
     */
    protected abstract ResultButtonName getMainButtonName();

    /**
     * Tells whether a file of the current directory is shown to the user.
     *
     * @param file the file of the directory
     * @return {@code true} to show the file
     */
    protected abstract boolean isShown(StorageFile file);

    /**
     * Computes what the main button chooses. When nothing can be chosen, the user is told why, for example with
     * {@link #showWarning(String)}, and the dialog stays open.
     *
     * @return the chosen file or directory, or {@code null} if nothing can be chosen
     */
    protected abstract @Nullable StorageFile computeResult();

    protected void setColumnWidth(TableColumnName name, double width) {
        var info = this.columns.get(name);
        if (info != null) {
            info.setWidth(width);
            updateConfigColumns();
        }
    }

    protected void setColumnSortType(TableColumnName name, TableColumn.SortType sortType) {
        var info = this.columns.get(name);
        if (info != null) {
            info.setSortType(sortType);
            updateConfigColumns();
        }
    }

    protected void setColumnIndex(TableColumnName name, int index) {
        var info = this.columns.get(name);
        if (info != null) {
            info.setIndex(index);
            updateConfigColumns();
        }
    }

    protected void setColumnSortIndex(TableColumnName name, Integer index) {
        var info = this.columns.get(name);
        if (info != null) {
            info.setSortIndex(index);
            updateConfigColumns();
        }
    }

    protected Comparator<StorageFile> getFileComparator() {
        return sortComparator;
    }

    protected @Nullable FileStorage getStorage() {
        return currentStorage();
    }

    protected ObservableList<StorageFile> getModifiableFiles() {
        return modifiableFiles;
    }

    /**
     * Enters the directory the file is or points to.
     *
     * @param file the file to enter, which may be {@code null} when nothing is selected
     * @return {@code true} if the file was entered, {@code false} if it is not a directory or a link to one
     */
    protected boolean onNavigateDown(@Nullable StorageFile file) {
        if (file == null || file.getState() == FileState.FAILED) {
            return false;
        }
        // a link is entered by going to the directory it points to, which may lie in another storage
        var link = file.getLink();
        var dir = file.isLink() ? (link != null ? link.getTarget() : null) : file;
        if (dir == null || !dir.isDirectory()) {
            return false;
        }
        // a pending file may still be held by a storage that only stands for the real one, which navigating resolves
        navigateTo(dir.getStorage(), dir.getUri(), null, this::pushHistory);
        return true;
    }

    /**
     * Tells whether the registry has a bookmark storage, so that the current directory can be bookmarked.
     */
    boolean isBookmarkAvailable() {
        return storageRegistry.getBookmarkStorage().isPresent();
    }

    /**
     * Tells whether the current directory can be bookmarked and whether it is bookmarked now.
     */
    private void updateBookmarkState() {
        var dir = this.directory.get();
        if (dir != null && isBookmarkAvailable() && BookmarkSupport.isBookmarkable(dir)) {
            bookmarkDisabled.set(false);
            bookmarked.set(bookmarkSupport.isBookmarked(dir));
        } else {
            bookmarkDisabled.set(true);
            bookmarked.set(false);
        }
    }

    protected void onRename(int fileIndex) {
        if (this.editType != null) {
            return;
        }
        this.editType = EditType.RENAME_FILE;
        editFileSource.next(fileIndex);
    }

    protected void onEditCommitted(StorageFile file) {
        var type = this.editType;
        this.editType = null;
        var storage = currentStorage();
        var dirUri = directoryUri();
        if (type == null || storage == null || dirUri == null) {
            return;
        }
        switch (type) {
            case NEW_DIRECTORY -> {
                var newDirUri = UriUtils.resolvePath(dirUri, file.getName(), true);
                try {
                    storage.createDirectory(newDirUri, OperationType.PRIMARY);
                    reload(file);
                } catch (Exception ex) {
                    logger.error("{} Error creating new directory at {}", getDescriptor().getLogPrefix(), newDirUri,
                            ex);
                }
            }
            case RENAME_FILE -> {
                try {
                    storage.renameFile(file.getUri(), file.getName(), OperationType.PRIMARY);
                    reload(file);
                } catch (Exception ex) {
                    logger.error("{} Error renaming file at {} to {}", getDescriptor().getLogPrefix(), file.getUri(),
                            file.getName(), ex);
                }
            }
        }
    }

    protected void onEditCancelled() {
        var type = this.editType;
        this.editType = null;
        if (type == EditType.NEW_DIRECTORY && !modifiableFiles.isEmpty()) {
            modifiableFiles.remove(0);
        }
    }

    /**
     * Shows the files of the current directory again, keeping the file selected if it is still there. If a directory
     * is being opened, as when the dialog has just been opened, it is opened again instead, so the reload doesn't
     * cancel it.
     *
     * @param selectedFile the file to select, or {@code null}
     */
    protected void reload(@Nullable StorageFile selectedFile) {
        var storage = this.navigationStorage;
        var uri = this.navigationUri;
        var historyChange = this.navigationHistoryChange;
        if (storage != null && uri != null && historyChange != null) {
            navigateTo(storage, uri, selectedFile, historyChange);
            return;
        }
        var token = startLoading();
        var current = this.directory.get();
        if (current == null) {
            listDefaultDirectory(token);
        } else {
            listDirectory(current, selectedFile, token,
                    cause -> returnAfterFailure(current, selectedFile, current.getUri(), token, cause), null);
        }
    }

    protected FileProvider createDefaultFileProvider(StorageProvider storageProvider) {
        return new DefaultFileProvider(storageProvider);
    }

    protected FileRefiner createDefaultFileRefiner(StorageProvider storageProvider) {
        return new DefaultFileRefiner(storageProvider);
    }

    /**
     * Shows a warning above the dialog.
     *
     * @param text the text of the warning
     */
    protected void showWarning(String text) {
        var params = new AlertDialogParams(getWindowType(), getSettings(), getBundleRegistry(),
                AlertDialogType.WARNING);
        var dialog = getComposer().openAlertDialog(params);
        dialog.setMessage(text);
        dialog.setVisible(true);
    }

    AppearanceSettings getAppearanceSettings() {
        return getSettings().getAppearance();
    }

    /**
     * Framework contract: written directly by the view to report the actual position of the divider between the places
     * and the files. Direct invocation by user code results in undefined behavior.
     */
    ReadOnlyDoubleWrapper dividerPositionWrapper() {
        return dividerPosition;
    }

    ObservableSource<Double> dividerPositionSource() {
        return dividerPositionSource;
    }

    ObservableMap<TableColumnName, TableColumnInfo> getColumns() {
        return columns;
    }

    ObjectProperty<@Nullable Comparator<StorageFile>> fileComparatorProperty() {
        return fileComparator;
    }

    /**
     * Framework contract: written directly by the view to report the table/list's actual selected index. Direct
     * invocation by user code results in undefined behavior.
     */
    ReadOnlyIntegerWrapper selectedFileIndexWrapper() {
        return selectedFileIndex;
    }

    ObservableSource<Integer> selectFileSource() {
        return selectFileSource;
    }

    ObservableSource<Integer> scrollToFileSource() {
        return scrollToFileSource;
    }

    ObservableSource<Integer> editFileSource() {
        return editFileSource;
    }

    ObservableSource<List<StorageFile>> decorateSource() {
        return decorateSource;
    }

    ObservableSource<List<StorageFile>> restyleSource() {
        return restyleSource;
    }

    private void applySettings() {
        var theme = getSettings().getAppearance().getTheme();
        if (theme != this.decoratedTheme) {
            this.decoratedTheme = theme;
            restyleSource.next(new ArrayList<>(modifiableFiles));
        }
    }

    private void updateConfigColumns() {
        var config = getConfig();
        config.setTable(new TableConfig(columns.values().stream().map(TableColumnInfo::new).toList()));
        config.notifyListeners();
    }

    /**
     * Shows the location bar and the places area with the custom groups of places, and makes a directory the user
     * chooses in either of them the current one.
     */
    private void showChildren() {
        var settings = getSettings();
        var composer = getComposer();
        this.bookmarkSupport = new BookmarkSupport(composer, storageRegistry, getParams().getContextAccess(),
                getWindowType());
        composer.showLocationBar(new LocationBarParams(storageProvider, settings));
        var locationBar = composer.getLocationBarPort();
        locationBar.setShowStorageIcon(false);
        locationBar.directoryProperty().addListener((ov, oldV, newV) -> onDirectoryRequested(newV));
        composer.showPlacesArea(new PlacesAreaParams(storageRegistry, settings, getBundleRegistry()));
        var placesArea = composer.getPlacesAreaPort();
        placesArea.directoryProperty().addListener((ov, oldV, newV) -> onDirectoryRequested(newV));
        placesArea.getCustomGroups().addAll(customGroups);
        if (isBookmarkAvailable()) {
            storageRegistry.getBookmarkStorage().ifPresent(s -> s.addListener(bookmarkListener));
            directory.addListener((ov, oldV, newV) -> updateBookmarkState());
            updateBookmarkState();
        }
    }

    /**
     * Opens the directory the user has chosen in the location bar or in the places area, unless it is the current one
     * already, as is the case when the dialog itself has just shown its directory there.
     */
    private void onDirectoryRequested(@Nullable StorageFile requested) {
        if (requested == null || requested.equals(this.directory.get())) {
            return;
        }
        navigateTo(requested.getStorage(), requested.getUri(), null, this::pushHistory);
    }

    /**
     * Shows the directory in the location bar and in the places area.
     */
    private void showDirectoryInChildren(StorageFile dir) {
        getComposer().getLocationBarPort().setDirectory(dir);
        getComposer().getPlacesAreaPort().setDirectory(dir);
    }

    /**
     * Shows the files of the directory at the URI, which is made the current one, and changes the history once it is
     * listed. If it can't be opened, the user is told so and stays where they were; only the first opening, when
     * there is no current directory yet, falls back to the default directory.
     */
    private void navigateTo(FileStorage storage, URI uri, @Nullable StorageFile selectedFile,
            Consumer<StorageFile> historyChange) {
        var target = resolveStorage(storage, uri);
        var previous = this.directory.get();
        var previousSelection = computeFile();
        var token = startLoading();
        this.navigationStorage = target;
        this.navigationUri = uri;
        this.navigationHistoryChange = historyChange;
        Consumer<@Nullable Exception> onFailed = cause ->
                returnAfterFailure(previous, previousSelection, uri, token, cause);
        Consumer<StorageFile> onLoaded = loaded -> {
            UiExecutor.execute(() -> {
                if (isCurrent(token)) {
                    listDirectory(loaded, selectedFile, token, onFailed, historyChange);
                }
            });
        };
        Consumer<AsyncResult> onFinished = result -> {
            if (result.getStatus() == AsyncStatus.FAILED) {
                UiExecutor.execute(() -> {
                    if (isCurrent(token)) {
                        onFailed.accept(result.getException());
                    }
                });
            }
        };
        if (uri.equals(target.getUri())) {
            tasks.add(fileProvider.provideRootAsync(target, onLoaded, onFinished));
        } else {
            tasks.add(fileProvider.provideFileAsync(target, uri, OperationType.PRIMARY, onLoaded, onFinished));
        }
    }

    /**
     * Returns the storage to open the URI in. A URI the storage doesn't hold, as that of a pending file of a storage
     * that only stands for the real one, is opened in the storage that holds it; if there is none, the storage is kept,
     * so the opening fails and the user is told so.
     */
    private FileStorage resolveStorage(FileStorage storage, URI uri) {
        if (storage.refersToStorage(uri)) {
            return storage;
        }
        return FileStorageUtils.findByUri(storageProvider.getStorages(), uri)
                .filter(found -> found != storage)
                .orElse(storage);
    }

    /**
     * Tells the user that the directory can't be opened and shows the directory they were in again. With no such
     * directory, as at the first opening, the default one is shown.
     */
    private void returnAfterFailure(@Nullable StorageFile previous, @Nullable StorageFile previousSelection,
            URI failedUri, long token, @Nullable Exception cause) {
        if (previous == null) {
            listDefaultDirectory(token);
            return;
        }
        showWarning(I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Chooser.DIRECTORY_NOT_OPENED)
                .formatted(describe(failedUri), StorageErrors.describe(getBundleRegistry(), cause)));
        // a failure of the directory they were in is not repeated endlessly: nothing is shown then
        listDirectory(previous, previousSelection, startLoading(), failure -> showNothing(), null);
    }

    private String describe(URI uri) {
        return uri.getPath() != null ? uri.getPath() : uri.toString();
    }

    private void showNothing() {
        clearNavigation();
        this.directory.set(null);
        setWaiting(false);
    }

    private void clearNavigation() {
        this.navigationStorage = null;
        this.navigationUri = null;
        this.navigationHistoryChange = null;
    }

    private void listDefaultDirectory(long token) {
        var home = FileStorageUtils.getHome(storageProvider.getStorages());
        if (home.isPresent()) {
            listDirectory(home.get(), null, token, failure -> listMainDirectory(token), this::pushHistory);
        } else {
            listMainDirectory(token);
        }
    }

    private void listMainDirectory(long token) {
        var main = FileStorageUtils.getMain(storageProvider.getStorages());
        tasks.add(fileProvider.provideRootAsync(main,
                root -> {
                    UiExecutor.execute(() -> {
                        if (isCurrent(token)) {
                            listDirectory(root, null, token, failure -> showNothing(), this::pushHistory);
                        }
                    });
                },
                result -> {
                    if (result.getStatus() == AsyncStatus.FAILED) {
                        UiExecutor.execute(() -> {
                            if (isCurrent(token)) {
                                showNothing();
                            }
                        });
                    }
                }));
    }

    /**
     * Makes the directory the current one, shows it in the location bar and in the places area and lists it;
     * {@code onFailed} is called with the cause if it can't be listed.
     *
     * @param historyChange what is done to the history once the directory is listed, or {@code null} to leave it as
     *     it is
     */
    private void listDirectory(StorageFile newDirectory, @Nullable StorageFile selectedFile, long token,
            Consumer<@Nullable Exception> onFailed, @Nullable Consumer<StorageFile> historyChange) {
        clearNavigation();
        this.directory.set(newDirectory);
        showDirectoryInChildren(newDirectory);
        // all the files of the directory are counted, as the popup of the location bar shows them all
        var hasDirectories = new AtomicBoolean();
        tasks.add(fileProvider.provideFilesAsync(newDirectory.getStorage(), newDirectory.getUri(),
                OperationType.PRIMARY,
                storageFiles -> {
                    hasDirectories.set(!FileStorageUtils.isLeaf(storageFiles));
                    UiExecutor.execute(() -> {
                        if (isCurrent(token)) {
                            showFiles(storageFiles, selectedFile);
                        }
                    });
                },
                result -> UiExecutor.execute(() -> {
                    if (!isCurrent(token)) {
                        return;
                    }
                    if (result.getStatus() == AsyncStatus.SUCCESS) {
                        getComposer().getLocationBarPort().setLeafDirectory(!hasDirectories.get());
                        if (historyChange != null) {
                            historyChange.accept(newDirectory);
                        }
                        setWaiting(false);
                    } else if (result.getStatus() == AsyncStatus.FAILED) {
                        onFailed.accept(result.getException());
                    }
                })));
    }

    private void showFiles(List<StorageFile> storageFiles, @Nullable StorageFile selectedFile) {
        var shownFiles = new ArrayList<StorageFile>();
        for (var f : storageFiles) {
            if (isShown(f)) {
                shownFiles.add(f);
            }
        }
        // a directory with nothing to refine is final after the first phase, so it is sorted whatever the policy is
        var refinable = shownFiles.stream().anyMatch(f -> f.getState() == FileState.PENDING);
        if (!refinable || twoPhaseSortPolicy == TwoPhaseSortPolicy.AFTER_FIRST_PHASE
                || twoPhaseSortPolicy == TwoPhaseSortPolicy.AFTER_EACH_PHASE) {
            shownFiles.sort(this.sortComparator);
        }
        setFiles(shownFiles);
        // the second phase: the files that are not ready are refined in the background, and the cells that show them
        // follow their properties
        refineAsync(shownFiles, () -> UiExecutor.execute(this::sortRefinedFiles));
        //only after sorting we can find the selected file index
        var foundIndex = -1;
        if (selectedFile != null) {
            for (int i = 0; i < shownFiles.size(); i++) {
                var f = shownFiles.get(i);
                if (f.getEntryType() == selectedFile.getEntryType() && f.getName().equals(selectedFile.getName())) {
                    foundIndex = i;
                    break;
                }
            }
        }
        this.selectedFileIndex.set(foundIndex);
        if (foundIndex != -1) {
            selectFileSource.next(foundIndex);
            scrollToFileSource.next(foundIndex);
        } else {
            scrollToFileSource.next(0);
        }
    }

    private void setFiles(List<StorageFile> files) {
        modifiableFiles.setAll(files);
    }

    /**
     * Sorts the files when the second phase is finished, if the policy asks for it. The list is sorted in place, so
     * the table moves its selection together with the file, and then the view scrolls to the selected file.
     */
    private void sortRefinedFiles() {
        if (twoPhaseSortPolicy != TwoPhaseSortPolicy.AFTER_SECOND_PHASE
                && twoPhaseSortPolicy != TwoPhaseSortPolicy.AFTER_EACH_PHASE) {
            return;
        }
        modifiableFiles.sort(this.sortComparator);
        var index = this.selectedFileIndex.get();
        if (index >= 0) {
            scrollToFileSource.next(index);
        }
    }

    private @Nullable StorageFile computeFile() {
        var index = this.selectedFileIndex.get();
        if (index >= 0 && index < this.files.size()) {
            return this.files.get(index);
        } else {
            return null;
        }
    }

    private @Nullable URI directoryUri() {
        var d = this.directory.get();
        return d != null ? d.getUri() : null;
    }

    private @Nullable FileStorage currentStorage() {
        var d = this.directory.get();
        return d != null ? d.getStorage() : null;
    }

    /**
     * Starts loading that supersedes the one that is running, which the user waits for, and clears the files.
     *
     * @return the token that tells the results of this loading from those of a superseded one
     */
    private long startLoading() {
        loadToken++;
        cancelTasks();
        setWaiting(true);
        setFiles(Collections.emptyList());
        return loadToken;
    }

    private boolean isCurrent(long token) {
        return token == loadToken;
    }

    /**
     * Starts the second phase for the pending files. The refinements are queued as they come, and one UI task applies
     * all that are queued by then and tells the view to decorate their files, so a directory of many files doesn't
     * schedule a task for each file.
     */
    private void refineAsync(List<StorageFile> files, Runnable onFinished) {
        var refinable = files.stream().filter(f -> f.getState() == FileState.PENDING).toList();
        tasks.add(fileRefiner.refineFilesAsync(refinable, refinement -> {
            refinements.add(refinement);
            if (refinementsScheduled.compareAndSet(false, true)) {
                UiExecutor.execute(this::applyRefinements);
            }
        }, result -> onFinished.run()));
    }

    private void applyRefinements() {
        refinementsScheduled.set(false);
        var refinedFiles = new ArrayList<StorageFile>();
        var refinement = refinements.poll();
        while (refinement != null) {
            var refined = refinement.getFile();
            refinement.apply();
            refinedFiles.add(refined);
            refinement = refinements.poll();
        }
        decorateSource.next(refinedFiles);
    }

    private void cancelTasks() {
        tasks.forEach(AsyncTask::cancel);
        tasks.clear();
    }

    /**
     * Opens the directory of the history at the position, which becomes the current position once the directory is
     * listed. The directory the user leaves is selected if it is listed there, as when going back to its parent.
     */
    private void moveInHistory(int index) {
        var uri = history.getEntry(index);
        if (uri == null) {
            return;
        }
        var storage = FileStorageUtils.findByUri(storageProvider.getStorages(), uri);
        if (storage.isEmpty()) {
            showWarning(I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Chooser.STORAGE_NOT_AVAILABLE)
                    .formatted(describe(uri)));
            return;
        }
        navigateTo(storage.get(), uri, this.directory.get(), dir -> history.setIndex(index));
    }

    private void pushHistory(StorageFile dir) {
        history.push(dir.getUri());
    }
}
