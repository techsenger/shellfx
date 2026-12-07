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

import atlantafx.base.theme.Styles;
import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.core.ShellContext;
import com.techsenger.shellfx.core.dialog.AbstractDialogView;
import com.techsenger.shellfx.core.dialog.DialogResizeEvent;
import com.techsenger.shellfx.core.dialog.DialogView;
import com.techsenger.shellfx.core.window.AbstractFrameWindowView;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.dialogs.alert.AlertDialogParams;
import com.techsenger.shellfx.dialogs.alert.AlertDialogPort;
import com.techsenger.shellfx.dialogs.alert.AlertDialogView;
import com.techsenger.shellfx.dialogs.alert.AlertDialogViewModel;
import com.techsenger.shellfx.dialogs.style.DialogIcons;
import com.techsenger.shellfx.material.button.ResultButton;
import com.techsenger.shellfx.material.column.ColumnListView;
import com.techsenger.shellfx.material.column.ColumnViewUtils;
import com.techsenger.shellfx.material.column.TextFieldColumnListCell;
import com.techsenger.shellfx.material.icon.FontIconView;
import com.techsenger.shellfx.material.style.Spacing;
import com.techsenger.shellfx.material.style.StyleClasses;
import com.techsenger.shellfx.material.table.TableColumnInfo;
import com.techsenger.shellfx.material.table.TableColumnManager;
import com.techsenger.shellfx.material.table.TableColumnName;
import com.techsenger.shellfx.material.table.TableViewUtils;
import com.techsenger.shellfx.storage.base.Comparators;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.ui.DecorationCellUtils;
import com.techsenger.shellfx.storage.ui.FileCellUpdater;
import com.techsenger.shellfx.storage.ui.FileColumnBuilder;
import com.techsenger.shellfx.storage.ui.FileColumns;
import com.techsenger.shellfx.storage.ui.FileStringConverter;
import com.techsenger.shellfx.storage.ui.bookmark.AddBookmarkDialogView;
import com.techsenger.shellfx.storage.ui.bookmark.AddBookmarkDialogViewModel;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarkDialogParams;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarkDialogPort;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarksDialogParams;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarksDialogPort;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarksDialogView;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarksDialogViewModel;
import com.techsenger.shellfx.storage.ui.bookmark.EditBookmarkDialogPort;
import com.techsenger.shellfx.storage.ui.bookmark.EditBookmarkDialogView;
import com.techsenger.shellfx.storage.ui.bookmark.EditBookmarkDialogViewModel;
import com.techsenger.shellfx.storage.ui.location.LocationBarParams;
import com.techsenger.shellfx.storage.ui.location.LocationBarPort;
import com.techsenger.shellfx.storage.ui.location.LocationBarView;
import com.techsenger.shellfx.storage.ui.location.LocationBarViewModel;
import com.techsenger.shellfx.storage.ui.place.PlacesAreaParams;
import com.techsenger.shellfx.storage.ui.place.PlacesAreaPort;
import com.techsenger.shellfx.storage.ui.place.PlacesAreaView;
import com.techsenger.shellfx.storage.ui.place.PlacesAreaViewModel;
import com.techsenger.shellfx.storage.ui.style.FileDecorator;
import com.techsenger.shellfx.storage.ui.style.FileIconResolver;
import com.techsenger.shellfx.storage.ui.style.FileStyleResolver;
import com.techsenger.shellfx.storage.ui.style.StorageIcons;
import com.techsenger.toolkit.fx.value.ValueUtils;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.MapChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * The view shared by the chooser dialogs: the navigation buttons and the location bar with the path of the current
 * directory above, the places of the user and the storages on the left, the files of the current directory on the
 * right, as a list or as a table, and the form of the dialog below, whose rows a subclass adds.
 *
 * <p>Both modes need sorting, so the table and its sorting are used in both of them. In the list mode the table is not
 * added to the scene and its cell factories are not called, so only its sorting is used.
 *
 * <p>A new folder is created inline: a temporary "New Folder" entry appears at the top of the files and is edited at
 * once; Enter creates the folder and lists the files again, Escape removes the entry.
 *
 * @param <VM> the view model type
 * @author Pavel Castornii
 */
public abstract class AbstractChooserDialogView<VM extends AbstractChooserDialogViewModel<?>>
        extends AbstractDialogView<VM> {

    public class Composer extends AbstractFrameWindowView<VM>.Composer implements ChooserDialogComposer {

        private @Nullable LocationBarView<?> locationBar;

        private @Nullable PlacesAreaView placesArea;

        @Override
        public AlertDialogPort openAlertDialog(AlertDialogParams params) {
            var dialog = createAlertDialog(params);
            addDialog(dialog);
            return dialog.getViewModel();
        }

        @Override
        public BookmarksDialogPort openBookmarksDialog(BookmarksDialogParams params) {
            var view = createBookmarksDialog(params);
            addDialog(view);
            return view.getViewModel();
        }

        @Override
        public BookmarkDialogPort openAddBookmarkDialog(BookmarkDialogParams params) {
            var view = createAddBookmarkDialog(params);
            addDialog(view);
            return view.getViewModel();
        }

        @Override
        public EditBookmarkDialogPort openEditBookmarkDialog(BookmarkDialogParams params) {
            var view = createEditBookmarkDialog(params);
            addDialog(view);
            return view.getViewModel();
        }

        @Override
        public void showLocationBar(LocationBarParams params) {
            var view = createLocationBar(params);
            this.locationBar = view;
            getModifiableChildren().add(view);
            HBox.setHgrow(view.getNode(), Priority.ALWAYS);
            locationBox.getChildren().add(1, view.getNode());
            if (getViewModel().isBookmarkAvailable()) {
                trailingButtonBox.getChildren().add(0, bookmarkButton);
            }
        }

        @Override
        public void showPlacesArea(PlacesAreaParams params) {
            var view = createPlacesArea(params);
            this.placesArea = view;
            getModifiableChildren().add(view);
            VBox.setVgrow(view.getNode(), Priority.ALWAYS);
            view.getNode().getStyleClass().add(StyleClasses.SIDE_PANEL);
            placesBox.getChildren().add(view.getNode());
        }

        public @Nullable LocationBarView<?> getLocationBar() {
            return locationBar;
        }

        public @Nullable PlacesAreaView getPlacesArea() {
            return placesArea;
        }

        @Override
        public LocationBarPort getLocationBarPort() {
            return Objects.requireNonNull(locationBar, "The location bar is not shown").getViewModel();
        }

        @Override
        public PlacesAreaPort getPlacesAreaPort() {
            return Objects.requireNonNull(placesArea, "The places area is not shown").getViewModel();
        }

        protected AlertDialogView<?> createAlertDialog(AlertDialogParams params) {
            var viewModel = new AlertDialogViewModel<>(params);
            var view = new AlertDialogView<>(viewModel, getStylesheetRegistry());
            view.initialize();
            return view;
        }

        protected BookmarksDialogView<?> createBookmarksDialog(BookmarksDialogParams params) {
            var viewModel = new BookmarksDialogViewModel<>(params);
            var view = new BookmarksDialogView<>(viewModel, context);
            view.initialize();
            return view;
        }

        protected AddBookmarkDialogView<?> createAddBookmarkDialog(BookmarkDialogParams params) {
            var viewModel = new AddBookmarkDialogViewModel<>(params);
            var view = new AddBookmarkDialogView<>(viewModel, getStylesheetRegistry());
            view.initialize();
            return view;
        }

        protected EditBookmarkDialogView<?> createEditBookmarkDialog(BookmarkDialogParams params) {
            var viewModel = new EditBookmarkDialogViewModel<>(params);
            var view = new EditBookmarkDialogView<>(viewModel, getStylesheetRegistry());
            view.initialize();
            return view;
        }

        protected LocationBarView<?> createLocationBar(LocationBarParams params) {
            var viewModel = new LocationBarViewModel<>(params);
            var view = new LocationBarView<>(viewModel, getStylesheetRegistry());
            view.initialize();
            return view;
        }

        protected PlacesAreaView createPlacesArea(PlacesAreaParams params) {
            var viewModel = new PlacesAreaViewModel<>(params);
            var view = new PlacesAreaView(viewModel, context);
            view.initialize();
            return view;
        }

        private void addDialog(DialogView<?> dialog) {
            if (dialog.getViewModel().getWindowType() == WindowType.NESTED) {
                var parent = getParent();
                if (parent != null) {
                    parent.getComposer().addDialog(dialog);
                }
            } else {
                dialog.getWindow().initOwner(getNode().getScene().getWindow());
            }
        }
    }

    private final class FileListCell extends TextFieldColumnListCell<StorageFile> {

        private final FontIconView iconView = new FontIconView();

        private final Tooltip tooltip = new Tooltip();

        private final FileCellUpdater updater = new FileCellUpdater(file ->
                DecorationCellUtils.updateDecoration(this, iconView, fileDecorator.getDecoration(file)));

        private FileListCell(FileStringConverter converter) {
            super(converter);
            addEventFilter(MouseEvent.MOUSE_CLICKED, e -> {
                if (e.getClickCount() == 2) {
                    getViewModel().onNavigateDown(getItem());
                }
            });
            setManualEdit(true);
            setContextMenu(itemContextMenu);
            tooltipProperty().bind(textTruncatedProperty().map(truncated -> truncated ? tooltip : null));
        }

        @Override
        public void cancelEdit() {
            super.cancelEdit();
            getViewModel().onEditCancelled();
        }

        @Override
        public void commitEdit(StorageFile newValue) {
            super.commitEdit(newValue);
            getViewModel().onEditCommitted(newValue);
        }

        @Override
        protected void updateItem(@Nullable StorageFile item, boolean empty) {
            if (item == null || empty) {
                updater.unobserve();
                DecorationCellUtils.updateStyles(this, iconView, null);
                setGraphic(null);
                setText(null);
            } else {
                fileDecorator.decorate(item);
                updater.observe(item, fileDecorator::decorationValue);
                setGraphic(iconView);
                setText(item.getName());
                tooltip.setText(item.getName());
            }
            super.updateItem(item, empty);
        }
    }

    private final FileDecorator fileDecorator;

    private final Button backButton = new Button(null, new FontIconView(StorageIcons.BACK));

    private final Button forwardButton = new Button(null, new FontIconView(StorageIcons.FORWARD));

    private final Button levelUpButton = new Button(null, new FontIconView(StorageIcons.UP));

    private final ToggleButton bookmarkButton = new ToggleButton(null, new FontIconView(StorageIcons.BOOKMARK));

    private final Button refreshButton = new Button(null, new FontIconView(StorageIcons.REFRESH));

    private final Button createButton = new Button(null, new FontIconView(DialogIcons.ADD_DIRECTORY));

    private final ToggleButton listButton = new ToggleButton(null, new FontIconView(DialogIcons.GRID_VIEW));

    private final ToggleButton detailsButton = new ToggleButton(null, new FontIconView(DialogIcons.LIST_VIEW));

    private final ToggleGroup toggleGroup = new ToggleGroup();

    private final HBox leadingButtonBox = new HBox(backButton, forwardButton, levelUpButton, refreshButton);

    private final HBox trailingButtonBox = new HBox(createButton, listButton, detailsButton);

    /**
     * Holds the location bar, which the composer puts between the navigation buttons and the other buttons.
     */
    private final HBox locationBox = new HBox(leadingButtonBox, trailingButtonBox);

    /**
     * Holds the places area, which the composer puts into it. It is in the split pane from the start, so the divider
     * exists before the area is created.
     */
    private final VBox placesBox = new VBox();

    private final VBox fileBox = new VBox();

    private final SplitPane splitPane = new SplitPane(placesBox, fileBox);

    /**
     * The form below the files, whose rows a subclass adds.
     */
    private final GridPane formPane = new GridPane();

    private final TableView<StorageFile> fileTableView = new TableView<>();

    private final TableColumnManager<StorageFile> fileColumnManager = new TableColumnManager<>(fileTableView);

    private final ColumnListView<StorageFile> fileListView = new ColumnListView<>();

    private final VBox main = new VBox(locationBox, splitPane, formPane);

    private final ContextMenu containerContextMenu = new ContextMenu();

    private final ContextMenu itemContextMenu = new ContextMenu();

    private final ResultButton cancelButton = new ResultButton(ChooserDialogButtons.CANCEL, "Cancel");

    private final ResultButton mainButton = new ResultButton(getViewModel().getMainButtonName(), "");

    private final ShellContext context;

    /**
     * Creates the dialog.
     *
     * @param viewModel the view model
     * @param context the context of the shell, whose registries the dialog and its places area use
     * @param fileIconResolver the resolver of the icons of the files
     * @param fileStyleResolver the resolver of the styles of the files
     */
    public AbstractChooserDialogView(VM viewModel, ShellContext context, FileIconResolver fileIconResolver,
            FileStyleResolver fileStyleResolver) {
        super(viewModel, context.getStylesheetRegistry());
        this.context = context;
        this.fileDecorator = new FileDecorator(fileIconResolver, fileStyleResolver,
                () -> viewModel.getAppearanceSettings().getTheme());
    }

    @Override
    public void requestFocus() {
        if (getViewModel().getMode() == Mode.LIST) {
            fileListView.requestFocus();
        } else {
            fileTableView.requestFocus();
        }
    }

    @Override
    public Composer getComposer() {
        return (Composer) super.getComposer();
    }

    @Override
    protected Composer createComposer() {
        return new Composer();
    }

    @Override
    protected void build() {
        super.build();
        var viewModel = getViewModel();
        buildFileTable(viewModel);
        buildFileList();
        buildLocationBox();
        placesBox.getStyleClass().add("places-box");
        // the places are filled up to the divider, while the files are separated from it
        fileBox.setPadding(new Insets(0, 0, 0, Spacing.getHorizontal()));
        SplitPane.setResizableWithParent(placesBox, false);
        VBox.setVgrow(splitPane, Priority.ALWAYS);
        containerContextMenu.getItems().add(createRefreshMenuItem());
        itemContextMenu.getItems().addAll(createRenameMenuItem(), createRefreshMenuItem());
        buildFormPane();

        main.setSpacing(Spacing.getVertical());
        main.getStyleClass().add("chooser-dialog");
        var css = AbstractChooserDialogView.class.getResource("chooser-dialog.css");
        if (css != null) {
            main.getStylesheets().add(css.toExternalForm());
        }
        VBox.setVgrow(main, Priority.ALWAYS);
        getContentBox().getChildren().add(main);

        registerButtons(cancelButton, mainButton);
        getButtonWidthGroup().add(cancelButton, mainButton);
    }

    @Override
    protected void bind() {
        super.bind();
        var viewModel = getViewModel();
        viewModel.dividerPositionWrapper().bind(splitPane.getDividers().get(0).positionProperty());
        backButton.disableProperty().bind(viewModel.getHistory().backAvailableProperty().not());
        forwardButton.disableProperty().bind(viewModel.getHistory().forwardAvailableProperty().not());
    }

    @Override
    protected void addListeners() {
        super.addListeners();
        var viewModel = getViewModel();
        fileListView.getSelectionModel().selectedIndexProperty().addListener((ov, oldV, newV) -> {
            if (listButton.isSelected()) {
                viewModel.selectedFileIndexWrapper().set(newV.intValue());
            }
        });
        fileTableView.getSelectionModel().selectedIndexProperty().addListener((ov, oldV, newV) -> {
            if (detailsButton.isSelected()) {
                viewModel.selectedFileIndexWrapper().set(newV.intValue());
            }
        });
        ValueUtils.callAndAddListener(fileTableView.comparatorProperty(), (ov, oldV, newV) ->
                viewModel.fileComparatorProperty().set(newV));
        // the columns are put into the map only when the config is loaded, after this method, so they are built one at
        // a time as they are put
        viewModel.getColumns().addListener((MapChangeListener<TableColumnName, TableColumnInfo>) change -> {
            if (change.wasAdded()) {
                var info = change.getValueAdded();
                fileColumnManager.addColumn(info);
            }
        });
        fileColumnManager.setWidthListener(viewModel::setColumnWidth);
        fileColumnManager.setSortTypeListener(viewModel::setColumnSortType);
        fileColumnManager.setIndexListener(viewModel::setColumnIndex);
        fileColumnManager.setSortIndexListener(viewModel::setColumnSortIndex);

        viewModel.getFiles().addListener((ListChangeListener<StorageFile>) change -> updateFilesChanged());
        ValueUtils.callAndAddListener(viewModel.modeProperty(), (ov, oldV, newV) -> updateMode(newV));
        ValueUtils.callAndAddListener(viewModel.bookmarkedProperty(), (ov, oldV, newV) -> updateBookmarked(newV));
        bookmarkButton.disableProperty().bind(viewModel.bookmarkDisabledProperty());
        updateDividerPosition(viewModel.getDividerPosition());
        viewModel.dividerPositionSource().addListener((position) -> updateDividerPosition(position));
        viewModel.selectFileSource().addListener((index) -> selectFile(index));
        viewModel.scrollToFileSource().addListener((index) -> scrollToFile(index));
        viewModel.editFileSource().addListener((index) -> editFile(index));
        viewModel.getModifiableFiles().addListener((ListChangeListener<StorageFile>) change -> {
            while (change.next()) {
                fileDecorator.reset(change.getRemoved());
            }
        });
        viewModel.decorateSource().addListener((files) -> redecorateFiles(files, false));
        viewModel.restyleSource().addListener((files) -> redecorateFiles(files, true));
    }

    @Override
    protected void addHandlers() {
        super.addHandlers();
        var viewModel = getViewModel();
        backButton.setOnAction(e -> viewModel.onBack());
        forwardButton.setOnAction(e -> viewModel.onForward());
        levelUpButton.setOnAction(e -> viewModel.onNavigateUp());
        refreshButton.setOnAction(e -> viewModel.onRefresh());
        bookmarkButton.setOnAction(e -> {
            viewModel.onToggleBookmark();
            // the state follows the bookmarks only: a cancelled dialog leaves the button as it was
            bookmarkButton.setSelected(viewModel.isBookmarked());
        });
        createButton.setOnAction(e -> viewModel.onNewDirectory());
        listButton.setOnAction(e -> viewModel.onList());
        detailsButton.setOnAction(e -> viewModel.onDetails());
        // Bubbling handlers (not filters): an in-progress rename's TextField already consumes ENTER/ESCAPE itself, so
        // these never see the key in that case. Only consumed here when the view model entered the selected entry, so
        // ENTER on a file still reaches the dialog's default (main) button and confirms the selection.
        fileListView.addEventHandler(KeyEvent.KEY_PRESSED, e -> {
            var file = fileListView.getSelectionModel().getSelectedItem();
            if (e.getCode() == KeyCode.ENTER && viewModel.onNavigateDown(file)) {
                e.consume();
            }
        });
        fileTableView.addEventHandler(KeyEvent.KEY_PRESSED, e -> {
            var file = fileTableView.getSelectionModel().getSelectedItem();
            if (e.getCode() == KeyCode.ENTER && viewModel.onNavigateDown(file)) {
                e.consume();
            }
        });
        getNode().addEventHandler(DialogResizeEvent.DIALOG_RESIZE_STARTED, e -> {
            if (listButton.isSelected()) {
                fileListView.onResizeStarted();
            }
        });
        getNode().addEventHandler(DialogResizeEvent.DIALOG_RESIZE_FINISHED, e -> {
            if (listButton.isSelected()) {
                fileListView.onResizeFinished();
            }
        });
    }

    /**
     * Adds a row to the form below the files: the label on the left and the field, which takes the rest of the width,
     * on the right.
     *
     * @param label the label of the row
     * @param field the field of the row
     */
    protected void addFormRow(Label label, Region field) {
        var row = formPane.getRowCount();
        label.setMinWidth(Region.USE_PREF_SIZE);
        formPane.add(label, 0, row);
        GridPane.setHgrow(field, Priority.ALWAYS);
        field.setMaxWidth(Double.MAX_VALUE);
        formPane.add(field, 1, row);
    }

    protected Button getBackButton() {
        return backButton;
    }

    protected Button getForwardButton() {
        return forwardButton;
    }

    protected Button getLevelUpButton() {
        return levelUpButton;
    }

    protected Button getRefreshButton() {
        return refreshButton;
    }

    protected Button getCreateButton() {
        return createButton;
    }

    protected ToggleButton getListButton() {
        return listButton;
    }

    protected ToggleButton getDetailsButton() {
        return detailsButton;
    }

    protected ColumnListView<StorageFile> getFileListView() {
        return fileListView;
    }

    protected TableView<StorageFile> getFileTableView() {
        return fileTableView;
    }

    protected ResultButton getCancelButton() {
        return cancelButton;
    }

    protected ResultButton getMainButton() {
        return mainButton;
    }

    private void buildFileTable(VM viewModel) {
        fileTableView.setItems(viewModel.getModifiableFiles());
        fileTableView.setEditable(true);
        fileTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        fileTableView.setPlaceholder(new Label(""));
        fileTableView.setSortPolicy(tv -> {
            // the comparator of the columns is wrapped so that the directories go first; the view model sorts the
            // files the same way
            Comparator<StorageFile> decorated = Comparators.directoryFirst(tv.getComparator());
            FXCollections.sort(tv.getItems(), decorated);
            return true;
        });
        var columnBuilder = new FileColumnBuilder(viewModel.getAppearanceSettings().getRegularFont(),
                fileDecorator);
        fileColumnManager.registerColumnFactory(FileColumns.NAME, () -> {
            var column = columnBuilder.buildNameColumn();
            column.setEditable(false);
            column.setOnEditCancel(e -> {
                getViewModel().onEditCancelled();
                column.setEditable(false);
            });
            column.setOnEditCommit(e -> {
                getViewModel().onEditCommitted(e.getNewValue());
                column.setEditable(false);
            });
            return column;
        });
        fileColumnManager.registerColumnFactory(FileColumns.SIZE, () -> {
            var column = columnBuilder.buildSizeColumn();
            column.setEditable(false);
            return column;
        });
        fileColumnManager.registerColumnFactory(FileColumns.LAST_MODIFIED, () -> {
            var column = columnBuilder.buildLastModifiedColumn();
            column.setEditable(false);
            return column;
        });
        fileTableView.setRowFactory(tv -> {
            var row = new TableRow<StorageFile>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2) {
                    getViewModel().onNavigateDown(row.getItem());
                }
            });
            row.setContextMenu(itemContextMenu);
            row.emptyProperty().addListener((ov, oldV, newV) -> row.setContextMenu(newV ? null : itemContextMenu));
            return row;
        });
        fileTableView.setContextMenu(containerContextMenu);
    }

    private void buildFileList() {
        fileListView.setItems(getViewModel().getFiles());
        fileListView.setManualRefresh(true);
        fileListView.setEditable(true);
        fileListView.setContextMenu(containerContextMenu);
        var converter = new FileStringConverter();
        fileListView.setCellFactory(listView -> new FileListCell(converter));
    }

    private void updateBookmarked(boolean bookmarked) {
        bookmarkButton.setSelected(bookmarked);
        bookmarkButton.setTooltip(new Tooltip(bookmarked ? "Remove Bookmark" : "Bookmark This Directory"));
    }

    private void buildLocationBox() {
        backButton.getStyleClass().addAll(StyleClasses.SQUARE, Styles.FLAT, StyleClasses.SIZE_M);
        backButton.setTooltip(new Tooltip("Back"));
        forwardButton.getStyleClass().addAll(StyleClasses.SQUARE, Styles.FLAT, StyleClasses.SIZE_M);
        forwardButton.setTooltip(new Tooltip("Forward"));
        levelUpButton.getStyleClass().addAll(StyleClasses.SQUARE, Styles.FLAT, StyleClasses.SIZE_M);
        levelUpButton.setTooltip(new Tooltip("Up One Level"));
        refreshButton.getStyleClass().addAll(StyleClasses.SQUARE, Styles.FLAT, StyleClasses.SIZE_M);
        refreshButton.setTooltip(new Tooltip("Refresh"));
        bookmarkButton.getStyleClass().addAll(StyleClasses.SQUARE, Styles.FLAT, StyleClasses.SIZE_M);
        bookmarkButton.setTooltip(new Tooltip("Bookmark This Directory"));
        leadingButtonBox.setSpacing(Spacing.getHorizontalHalf());
        leadingButtonBox.setMinWidth(Region.USE_PREF_SIZE);
        leadingButtonBox.setAlignment(Pos.CENTER_LEFT);
        createButton.getStyleClass().addAll(StyleClasses.SQUARE, Styles.FLAT, StyleClasses.SIZE_M);
        createButton.setTooltip(new Tooltip("Create New Folder"));
        // one of the buttons is always selected
        toggleGroup.selectedToggleProperty().addListener((ov, oldToggle, newToggle) -> {
            if (newToggle == null && oldToggle != null) {
                oldToggle.setSelected(true);
            }
        });
        listButton.getStyleClass().addAll(StyleClasses.SQUARE, Styles.FLAT, StyleClasses.SIZE_M);
        listButton.setTooltip(new Tooltip("List"));
        listButton.setToggleGroup(toggleGroup);
        listButton.setSelected(true);
        detailsButton.getStyleClass().addAll(StyleClasses.SQUARE, Styles.FLAT, StyleClasses.SIZE_M);
        detailsButton.setTooltip(new Tooltip("Details"));
        detailsButton.setToggleGroup(toggleGroup);
        trailingButtonBox.setSpacing(Spacing.getHorizontalHalf());
        trailingButtonBox.setMinWidth(Region.USE_PREF_SIZE);
        trailingButtonBox.setAlignment(Pos.CENTER_RIGHT);
        locationBox.setSpacing(Spacing.getHorizontal());
        locationBox.setAlignment(Pos.CENTER_LEFT);
        locationBox.getStyleClass().add("location-box");
    }

    private void buildFormPane() {
        var labelColumn = new ColumnConstraints();
        labelColumn.setHgrow(Priority.NEVER);
        var fieldColumn = new ColumnConstraints();
        fieldColumn.setHgrow(Priority.ALWAYS);
        formPane.getColumnConstraints().addAll(labelColumn, fieldColumn);
        formPane.setHgap(Spacing.getHorizontal());
        formPane.setVgap(Spacing.getVertical());
    }

    private void updateMode(Mode mode) {
        if (mode == Mode.LIST) {
            showFileNode(fileListView);
            fileListView.refresh();
            fileListView.getSelectionModel().select(fileTableView.getSelectionModel().getSelectedIndex());
            listButton.setSelected(true);
            detailsButton.setSelected(false);
        } else {
            showFileNode(fileTableView);
            fileTableView.refresh();
            fileTableView.getSelectionModel().select(fileListView.getSelectionModel().getSelectedIndex());
            listButton.setSelected(false);
            detailsButton.setSelected(true);
        }
    }

    private void updateDividerPosition(double position) {
        splitPane.getDividers().get(0).setPosition(position);
    }

    private void updateFilesChanged() {
        if (listButton.isSelected()) {
            fileListView.refresh();
        }
    }

    /**
     * Makes the decoration of the files outdated and decorates again the files of the cells that exist in the virtual
     * flow of the control that is shown. The other files are decorated by the cells when they come into view.
     */
    private void redecorateFiles(List<StorageFile> files, boolean styleOnly) {
        if (styleOnly) {
            fileDecorator.resetStyle(files);
        } else {
            fileDecorator.reset(files);
        }
        if (getViewModel().getMode() == Mode.LIST) {
            ColumnViewUtils.forEachItem(fileListView, true, fileDecorator::decorate);
        } else {
            TableViewUtils.forEachItem(fileTableView, true, fileDecorator::decorate);
        }
    }

    private void selectFile(int index) {
        if (listButton.isSelected()) {
            fileListView.getSelectionModel().select(index);
        } else {
            fileTableView.getSelectionModel().select(index);
        }
    }

    private void scrollToFile(int index) {
        if (listButton.isSelected()) {
            var columnIndex = fileListView.resolveColumnIndex(index);
            if (columnIndex >= 0) {
                fileListView.scrollToFirstColumn(columnIndex);
            }
        } else {
            fileTableView.scrollTo(index);
        }
    }

    @SuppressWarnings("unchecked")
    private void editFile(int index) {
        if (listButton.isSelected()) {
            fileListView.getSelectionModel().select(index);
            fileListView.edit(index);
        } else {
            fileTableView.getSelectionModel().select(index);
            var column = fileColumnManager.getColumnsByName().get(FileColumns.NAME);
            if (column != null) {
                column.setEditable(true);
                fileTableView.edit(index, (TableColumn<StorageFile, Object>) column);
            }
        }
    }

    private void showFileNode(Node node) {
        fileBox.getChildren().clear();
        VBox.setVgrow(node, Priority.ALWAYS);
        fileBox.getChildren().add(node);
    }

    private MenuItem createRenameMenuItem() {
        var renameItem = new MenuItem("Rename");
        renameItem.setOnAction(e -> {
            int index;
            if (listButton.isSelected()) {
                index = fileListView.getSelectionModel().getSelectedIndex();
            } else {
                index = fileTableView.getSelectionModel().getSelectedIndex();
            }
            if (index >= 0) {
                getViewModel().onRename(index);
            }
        });
        return renameItem;
    }

    private MenuItem createRefreshMenuItem() {
        var menuItem = new MenuItem("Refresh");
        menuItem.setOnAction(e -> getViewModel().onRefresh());
        return menuItem;
    }
}
