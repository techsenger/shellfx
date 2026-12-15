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

package com.techsenger.shellfx.storage.ui.place;

import com.techsenger.annotations.Nullable;
import com.techsenger.patternfx.mvvm.ChildComposer;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.icon.FontIcon;
import com.techsenger.shellfx.base.registry.ItemRegistryListener;
import com.techsenger.shellfx.core.area.AbstractAreaViewModel;
import com.techsenger.shellfx.core.settings.SettingsListener;
import com.techsenger.shellfx.material.UiExecutor;
import com.techsenger.shellfx.material.theme.Theme;
import com.techsenger.shellfx.storage.base.FileOperations;
import com.techsenger.shellfx.storage.base.FileStorage;
import com.techsenger.shellfx.storage.base.OperationType;
import com.techsenger.shellfx.storage.base.PersonalDirectories;
import com.techsenger.shellfx.storage.base.PersonalDirectory;
import com.techsenger.shellfx.storage.base.PersonalDirectoryType;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.base.StorageListener;
import com.techsenger.shellfx.storage.ui.StorageShellContextAccess;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import com.techsenger.shellfx.storage.ui.style.StorageIcons;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.SequencedSet;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Pavel Castornii
 */
public class PlacesAreaViewModel<C extends ChildComposer> extends AbstractAreaViewModel<C>
        implements PlacesAreaPort {

    /**
     * A place shown with the group it is shown in.
     */
    private record IndexedPlace(PlaceGroup group, Place place) { }

    private static final Logger logger = LoggerFactory.getLogger(PlacesAreaViewModel.class);

    private final ObjectProperty<@Nullable StorageFile> directory = new SimpleObjectProperty<>();

    private final ReadOnlyObjectWrapper<@Nullable PlaceGroup> group = new ReadOnlyObjectWrapper<>();

    private final DefaultPlaceGroup personalGroup;

    private final DefaultPlaceGroup bookmarkGroup;

    private final DefaultPlaceGroup storageGroup;

    private final @Nullable FileStorage bookmarkStorage;

    /**
     * Brings the bookmark places up to date after a change of the bookmark storage; its listings are not changes.
     */
    private final StorageListener bookmarkListener = (uri, operation, operationType) -> {
        if (operation != FileOperations.LIST) {
            UiExecutor.execute(this::refreshBookmarkPlaces);
        }
    };

    private final ObservableList<CustomPlaceGroup> customGroups = FXCollections.observableArrayList();

    private final ListChangeListener<Place> placesListener = change -> {
        indexPlaces();
        updatePlace();
    };

    private final ListChangeListener<CustomPlaceGroup> customGroupsListener = change -> {
        while (change.next()) {
            change.getRemoved().forEach(g -> g.getPlaces().removeListener(placesListener));
            change.getAddedSubList().forEach(g -> g.getPlaces().addListener(placesListener));
        }
        indexPlaces();
        updatePlace();
    };

    private final ReadOnlyObjectWrapper<@Nullable Place> place = new ReadOnlyObjectWrapper<>();

    private final ReadOnlyObjectWrapper<@Nullable PlaceGroup> actionGroup = new ReadOnlyObjectWrapper<>();

    private final ReadOnlyObjectWrapper<@Nullable Place> actionPlace = new ReadOnlyObjectWrapper<>();

    /**
     * The places shown, with their groups, by directory. A directory of several groups belongs to the group shown
     * first.
     */
    private final Map<StorageFile, IndexedPlace> indexedPlacesByDirectory = new HashMap<>();

    /**
     * Brings the storage places up to date whenever the registry reports that its storages have changed.
     */
    private final ItemRegistryListener<FileStorage> storageListener =
            (added, removed) -> UiExecutor.execute(this::refreshStoragePlaces);

    private final ReadOnlyObjectWrapper<Theme> theme = new ReadOnlyObjectWrapper<>();

    private final SettingsListener settingsListener = this::applySettings;

    public PlacesAreaViewModel(PlacesAreaParams params) {
        super(params);
        var registry = getContextAccess().getBundleRegistry();
        this.personalGroup = new DefaultPlaceGroup(I18nUtils.getText(registry, StorageUiBundle.Place.PERSONAL));
        this.bookmarkGroup = new DefaultPlaceGroup(I18nUtils.getText(registry, StorageUiBundle.Place.BOOKMARKS));
        this.storageGroup = new DefaultPlaceGroup(I18nUtils.getText(registry, StorageUiBundle.Place.STORAGES));
        this.bookmarkStorage = getContextAccess().getFileStorageRegistry().getBookmarkStorage().orElse(null);
    }

    @Override
    public @Nullable StorageFile getDirectory() {
        return directory.get();
    }

    @Override
    public void setDirectory(StorageFile directory) {
        this.directory.set(directory);
    }

    @Override
    public ObjectProperty<@Nullable StorageFile> directoryProperty() {
        return directory;
    }

    @Override
    public @Nullable PlaceGroup getGroup() {
        return group.get();
    }

    @Override
    public ReadOnlyObjectProperty<@Nullable PlaceGroup> groupProperty() {
        return group.getReadOnlyProperty();
    }

    @Override
    public DefaultPlaceGroup getPersonalGroup() {
        return personalGroup;
    }

    @Override
    public DefaultPlaceGroup getBookmarkGroup() {
        return bookmarkGroup;
    }

    @Override
    public DefaultPlaceGroup getStorageGroup() {
        return storageGroup;
    }

    @Override
    public ObservableList<CustomPlaceGroup> getCustomGroups() {
        return customGroups;
    }

    @Override
    public @Nullable Place getPlace() {
        return place.get();
    }

    @Override
    public ReadOnlyObjectProperty<@Nullable Place> placeProperty() {
        return place.getReadOnlyProperty();
    }

    @Override
    public @Nullable PlaceGroup getActionGroup() {
        return actionGroup.get();
    }

    @Override
    public ReadOnlyObjectProperty<@Nullable PlaceGroup> actionGroupProperty() {
        return actionGroup.getReadOnlyProperty();
    }

    @Override
    public @Nullable Place getActionPlace() {
        return actionPlace.get();
    }

    @Override
    public ReadOnlyObjectProperty<@Nullable Place> actionPlaceProperty() {
        return actionPlace.getReadOnlyProperty();
    }

    @Override
    protected PlacesAreaParams getParams() {
        return (PlacesAreaParams) super.getParams();
    }

    @Override
    protected void preInitialize() {
        super.preInitialize();
        applySettings();
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        personalGroup.getPlaces().addListener(placesListener);
        bookmarkGroup.getPlaces().addListener(placesListener);
        storageGroup.getPlaces().addListener(placesListener);
        customGroups.forEach(g -> g.getPlaces().addListener(placesListener));
        customGroups.addListener(customGroupsListener);
        if (bookmarkStorage != null) {
            bookmarkStorage.addListener(bookmarkListener);
            refreshBookmarkPlaces();
        }
        indexPlaces();
        updatePlace();
        getContextAccess().getFileStorageRegistry().addListener(storageListener);
        getContextAccess().getSettings().addListener(settingsListener);
        refreshStoragePlaces();
        directory.addListener((ov, oldV, newV) -> updatePlace());
        Thread.startVirtualThread(() -> {
            var places = buildPersonalPlaces();
            UiExecutor.execute(() -> personalGroup.getModifiablePlaces().setAll(places));
        });
    }

    @Override
    protected void preDeinitialize() {
        super.preDeinitialize();
        getContextAccess().getFileStorageRegistry().removeListener(storageListener);
        getContextAccess().getSettings().removeListener(settingsListener);
        customGroups.removeListener(customGroupsListener);
        if (bookmarkStorage != null) {
            bookmarkStorage.removeListener(bookmarkListener);
        }
        personalGroup.getPlaces().removeListener(placesListener);
        bookmarkGroup.getPlaces().removeListener(placesListener);
        storageGroup.getPlaces().removeListener(placesListener);
        customGroups.forEach(g -> g.getPlaces().removeListener(placesListener));
    }

    /**
     * Returns the groups shown, in the order they are shown, each once.
     */
    SequencedSet<PlaceGroup> getShownGroups() {
        var groups = new LinkedHashSet<PlaceGroup>(getDefaultGroups());
        groups.addAll(customGroups);
        return groups;
    }

    /**
     * Returns the groups this area fills itself, in the order they are shown before the custom groups.
     */
    List<DefaultPlaceGroup> getDefaultGroups() {
        var groups = new ArrayList<DefaultPlaceGroup>();
        groups.add(personalGroup);
        groups.add(storageGroup);
        if (bookmarkStorage != null) {
            groups.add(bookmarkGroup);
        }
        return groups;
    }

    /**
     * Called by the view when the context menu is requested on the header of a group.
     *
     * @param group the group of the header
     */
    void onGroupContextRequested(PlaceGroup group) {
        actionPlace.set(null);
        actionGroup.set(group);
    }

    /**
     * Called by the view when the context menu is requested on a place.
     *
     * @param place the place
     */
    void onPlaceContextRequested(Place place) {
        actionGroup.set(null);
        actionPlace.set(place);
    }

    Theme getTheme() {
        return theme.get();
    }

    ReadOnlyObjectProperty<Theme> themeProperty() {
        return theme.getReadOnlyProperty();
    }

    private void refreshBookmarkPlaces() {
        var storage = bookmarkStorage;
        if (storage == null) {
            return;
        }
        var places = new ArrayList<Place>();
        try {
            for (var directory : storage.getDirectories(storage.getUri(), OperationType.SECONDARY)) {
                places.add(new Place(StorageIcons.BOOKMARK_GROUP, directory.getName(), directory));
            }
        } catch (IOException ex) {
            logger.debug("{} Couldn't list the bookmark groups", getDescriptor().getLogPrefix(), ex);
        }
        bookmarkGroup.getModifiablePlaces().setAll(places);
    }

    private void refreshStoragePlaces() {
        var registry = getContextAccess().getFileStorageRegistry();
        var places = new ArrayList<Place>();
        var storages = new ArrayList<>(registry.getSystemStorages());
        storages.addAll(registry.getCustomStorages());
        for (var storage : storages) {
            places.add(new Place(null, storage.getName(), storage.getRoot()));
        }
        storageGroup.getModifiablePlaces().setAll(places);
    }

    /**
     * Fills {@link #indexedPlacesByDirectory} again from the groups shown, in the order they are shown.
     */
    private void indexPlaces() {
        indexedPlacesByDirectory.clear();
        for (var group : getShownGroups()) {
            for (var p : group.getPlaces()) {
                indexedPlacesByDirectory.putIfAbsent(p.directory(), new IndexedPlace(group, p));
            }
        }
    }

    private List<Place> buildPersonalPlaces() {
        var places = new ArrayList<Place>();
        for (var personalDirectory : PersonalDirectories.getAll()) {
            addPersonalPlace(places, personalDirectory);
        }
        getContextAccess().getFileStorageRegistry().getRecentStorage().ifPresent(storage -> {
            var name = I18nUtils.getText(getContextAccess().getBundleRegistry(), StorageUiBundle.Place.RECENT);
            var place = new Place(storage.getIconProvider().getBaseIcon(), name, storage.getRoot());
            places.add(place);
        });
        return places;
    }

    private void addPersonalPlace(List<Place> places, PersonalDirectory personalDirectory) {
        var uri = personalDirectory.uri();
        var storage = getContextAccess().getFileStorageRegistry().getStorage(uri).orElse(null);
        if (storage == null) {
            logger.debug("{} No storage claims personal directory '{}' ({})", getDescriptor().getLogPrefix(),
                    personalDirectory.type(), uri);
            return;
        }
        try {
            var file = storage.getFile(uri, OperationType.SECONDARY);
            places.add(new Place(iconForPersonalPlace(personalDirectory.type()),
                    labelForPersonalPlace(personalDirectory.type()), file));
        } catch (IOException ex) {
            logger.debug("{} Couldn't resolve personal directory '{}' ({})", getDescriptor().getLogPrefix(),
                    personalDirectory.type(), uri, ex);
        }
    }

    private String labelForPersonalPlace(PersonalDirectoryType type) {
        var key = switch (type) {
            case HOME -> StorageUiBundle.Place.HOME;
            case DESKTOP -> StorageUiBundle.Place.DESKTOP;
            case DOCUMENTS -> StorageUiBundle.Place.DOCUMENTS;
            case DOWNLOADS -> StorageUiBundle.Place.DOWNLOADS;
            case MUSIC -> StorageUiBundle.Place.MUSIC;
            case PICTURES -> StorageUiBundle.Place.PICTURES;
            case VIDEOS -> StorageUiBundle.Place.VIDEOS;
        };
        return I18nUtils.getText(getContextAccess().getBundleRegistry(), key);
    }

    /**
     * Returns the icon of a personal directory in this list: a plain symbol of the place rather than a folder, since
     * every row here is a place, unlike in a listing of folders and files, where the entry's own icon is used.
     */
    private FontIcon<?> iconForPersonalPlace(PersonalDirectoryType type) {
        return switch (type) {
            case HOME -> StorageIcons.HOME_PLACE;
            case DESKTOP -> StorageIcons.DESKTOP_PLACE;
            case DOCUMENTS -> StorageIcons.DOCUMENTS_PLACE;
            case DOWNLOADS -> StorageIcons.DOWNLOADS_PLACE;
            case MUSIC -> StorageIcons.MUSIC_PLACE;
            case PICTURES -> StorageIcons.PICTURES_PLACE;
            case VIDEOS -> StorageIcons.VIDEOS_PLACE;
        };
    }

    /**
     * Re-resolves {@link #place} for the current directory against the places shown now. Works on the UI thread over
     * an in-memory map only, so it does no I/O.
     */
    private void updatePlace() {
        var dir = directory.get();
        var indexed = dir == null ? null : indexedPlacesByDirectory.get(dir);
        group.set(indexed == null ? null : indexed.group());
        place.set(indexed == null ? null : indexed.place());
    }

    private void applySettings() {
        theme.set(getContextAccess().getSettings().getAppearance().getTheme());
    }

    private StorageShellContextAccess getContextAccess() {
        return getParams().getContextAccess();
    }
}
