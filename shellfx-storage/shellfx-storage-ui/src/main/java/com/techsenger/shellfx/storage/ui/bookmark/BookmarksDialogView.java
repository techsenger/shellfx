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

import atlantafx.base.theme.Styles;
import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.icon.FontIcon;
import com.techsenger.shellfx.core.dialog.AbstractDialogView;
import com.techsenger.shellfx.core.window.AbstractFrameWindowView;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.dialogs.DialogsComponentFactory;
import com.techsenger.shellfx.dialogs.alert.AlertDialogParams;
import com.techsenger.shellfx.dialogs.alert.AlertDialogPort;
import com.techsenger.shellfx.dialogs.alert.AlertDialogView;
import com.techsenger.shellfx.material.button.ResultButton;
import com.techsenger.shellfx.material.icon.FontIconView;
import com.techsenger.shellfx.material.style.Spacing;
import com.techsenger.shellfx.material.style.StyleClasses;
import com.techsenger.shellfx.shared.style.SharedIcons;
import com.techsenger.shellfx.storage.base.StorageFile;
import com.techsenger.shellfx.storage.ui.StorageComponentFactory;
import com.techsenger.shellfx.storage.ui.StorageShellContext;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogParams;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogPort;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogView;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import com.techsenger.shellfx.storage.ui.style.StorageIcons;
import com.techsenger.toolkit.fx.Spacer;
import com.techsenger.toolkit.fx.value.ValueUtils;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ToolBar;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 *
 * @author Pavel Castornii
 */
public class BookmarksDialogView<VM extends BookmarksDialogViewModel<?>> extends AbstractDialogView<VM> {

    public class Composer extends AbstractFrameWindowView<VM>.Composer implements BookmarksDialogComposer {

        @Override
        public AlertDialogPort openAlertDialog(AlertDialogParams params) {
            var dialog = createAlertDialog(params);
            if (dialog.getViewModel().getWindowType() == WindowType.NESTED) {
                var parent = getParent();
                if (parent != null) {
                    parent.getComposer().addDialog(dialog);
                }
            } else {
                dialog.getWindow().initOwner(getNode().getScene().getWindow());
            }
            return dialog.getViewModel();
        }

        @Override
        public FileChooserDialogPort openFileChooser(FileChooserDialogParams params) {
            var dialog = createFileChooserDialog(params);
            if (dialog.getViewModel().getWindowType() == WindowType.NESTED) {
                var parent = getParent();
                if (parent != null) {
                    parent.getComposer().addDialog(dialog);
                }
            } else {
                dialog.getWindow().initOwner(getNode().getScene().getWindow());
            }
            return dialog.getViewModel();
        }

        protected AlertDialogView<?> createAlertDialog(AlertDialogParams params) {
            return DialogsComponentFactory.createAlertDialog(getStylesheetRegistry(), params);
        }

        protected FileChooserDialogView<?> createFileChooserDialog(FileChooserDialogParams params) {
            return StorageComponentFactory.createFileChooserDialog(context, params);
        }
    }

    private final Button addGroupButton = new Button(null, new FontIconView(SharedIcons.ADD));

    private final Button removeGroupButton = new Button(null, new FontIconView(SharedIcons.REMOVE));

    private final Button importButton = new Button(null, new FontIconView(StorageIcons.BOOKMARKS_IMPORT));

    private final Button exportButton = new Button(null, new FontIconView(StorageIcons.BOOKMARKS_EXPORT));

    private final ToolBar groupToolBar = new ToolBar(addGroupButton, removeGroupButton,
            new Spacer(Orientation.HORIZONTAL), importButton, exportButton);

    private final TableView<StorageFile> groupTableView = new TableView<>();

    private final TableColumn<StorageFile, StorageFile> groupIconColumn = new TableColumn<>();

    private final TableColumn<StorageFile, String> groupNameColumn = new TableColumn<>();

    private final TableColumn<StorageFile, Integer> countColumn = new TableColumn<>();

    private final VBox groupBox = new VBox(groupToolBar, groupTableView);

    private final Button addBookmarkButton = new Button(null, new FontIconView(SharedIcons.ADD));

    private final Button removeBookmarkButton = new Button(null, new FontIconView(SharedIcons.REMOVE));

    private final ToolBar bookmarkToolBar = new ToolBar(addBookmarkButton, removeBookmarkButton);

    private final TableView<StorageFile> bookmarkTableView = new TableView<>();

    private final TableColumn<StorageFile, StorageFile> bookmarkIconColumn = new TableColumn<>();

    private final TableColumn<StorageFile, String> bookmarkNameColumn = new TableColumn<>();

    private final TableColumn<StorageFile, String> uriColumn = new TableColumn<>();

    private final VBox bookmarkBox = new VBox(bookmarkToolBar, bookmarkTableView);

    private final SplitPane splitPane = new SplitPane(groupBox, bookmarkBox);

    private final ResultButton closeButton = new ResultButton(BookmarksDialogButtons.CLOSE);

    private final StorageShellContext context;

    /**
     * Creates the dialog.
     *
     * @param viewModel the view model
     * @param context the context of the shell, whose registries the dialog and its places area use
     */
    public BookmarksDialogView(VM viewModel, StorageShellContext context) {
        super(viewModel, context.getStylesheetRegistry());
        this.context = context;
    }

    @Override
    public void requestFocus() {
        groupTableView.requestFocus();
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
        var registry = getViewModel().getBundleRegistry();
        groupNameColumn.setText(I18nUtils.getText(registry, StorageUiBundle.Bookmark.GROUP));
        countColumn.setText(I18nUtils.getText(registry, StorageUiBundle.Bookmark.COUNT));
        bookmarkNameColumn.setText(I18nUtils.getText(registry, StorageUiBundle.Bookmark.BOOKMARK));
        uriColumn.setText(I18nUtils.getText(registry, StorageUiBundle.Bookmark.LOCATION));
        closeButton.setText(I18nUtils.getText(registry, StorageUiBundle.CLOSE));
        buildToolBars();
        buildGroupTable();
        buildBookmarkTable();

        groupBox.setPadding(new Insets(0, Spacing.getHorizontalHalf(), 0, 0));
        bookmarkBox.setPadding(new Insets(0, 0, 0, Spacing.getHorizontalHalf()));
        VBox.setVgrow(groupTableView, Priority.ALWAYS);
        VBox.setVgrow(bookmarkTableView, Priority.ALWAYS);
        SplitPane.setResizableWithParent(groupBox, false);
        VBox.setVgrow(splitPane, Priority.ALWAYS);
        splitPane.getStyleClass().add("bookmarks-dialog");
        var css = BookmarksDialogView.class.getResource("bookmarks-dialog.css");
        if (css != null) {
            splitPane.getStylesheets().add(css.toExternalForm());
        }
        getContentBox().getChildren().add(splitPane);

        registerButtons(closeButton);
        getButtonWidthGroup().add(closeButton);
        getFocusTrap().activate();
    }

    @Override
    protected void bind() {
        super.bind();
        var viewModel = getViewModel();
        viewModel.groupWrapper().bind(groupTableView.getSelectionModel().selectedItemProperty());
        viewModel.bookmarkWrapper().bind(bookmarkTableView.getSelectionModel().selectedItemProperty());
        viewModel.dividerPositionWrapper().bind(splitPane.getDividers().get(0).positionProperty());
        addBookmarkButton.disableProperty().bind(viewModel.groupProperty().isNull());
        removeGroupButton.disableProperty().bind(viewModel.groupProperty().isNull());
        removeBookmarkButton.disableProperty().bind(viewModel.bookmarkProperty().isNull());
    }

    @Override
    protected void addListeners() {
        super.addListeners();
        var viewModel = getViewModel();
        updateDividerPosition(viewModel.getDividerPosition());
        viewModel.dividerPositionSource().addListener((position) -> updateDividerPosition(position));
        addGroupButton.setOnAction(event -> onAddGroup());
        removeGroupButton.setOnAction(event -> viewModel.onRemoveGroup());
        addBookmarkButton.setOnAction(event -> onAddBookmark());
        removeBookmarkButton.setOnAction(event -> viewModel.onRemoveBookmark());
        importButton.setOnAction(event -> viewModel.onImport());
        exportButton.setOnAction(event -> viewModel.onExport());
        // in the row selection mode the table does not edit by the keyboard itself
        groupTableView.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.F2 || event.getCode() == KeyCode.ENTER) {
                editSelectedGroup();
                event.consume();
            }
        });
        bookmarkTableView.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.F2 || event.getCode() == KeyCode.ENTER) {
                editSelectedBookmark();
                event.consume();
            }
        });
        updateGroup(viewModel.getGroup());
        viewModel.groupSource().addListener((group) -> updateGroup(group));
        updateBookmark(viewModel.getBookmark());
        viewModel.bookmarkSource().addListener((bookmark) -> updateBookmark(bookmark));
        ValueUtils.callAndAddListener(viewModel.groupProperty(), (ov, oldV, newV) -> stopBookmarkEditing());
        if (groupTableView.getSelectionModel().isEmpty()) {
            groupTableView.getSelectionModel().selectFirst();
        }
    }

    private void buildToolBars() {
        var registry = getViewModel().getBundleRegistry();
        for (var button : new Button[] {addGroupButton, removeGroupButton, importButton, exportButton,
                addBookmarkButton, removeBookmarkButton}) {
            button.getStyleClass().addAll(StyleClasses.SQUARE, Styles.FLAT, StyleClasses.SIZE_M);
        }
        groupToolBar.getStyleClass().addAll(StyleClasses.BLEND, StyleClasses.LOCAL);
        bookmarkToolBar.getStyleClass().addAll(StyleClasses.BLEND, StyleClasses.LOCAL);
        addGroupButton.setTooltip(new Tooltip(I18nUtils.getText(registry, StorageUiBundle.Bookmark.ADD_GROUP)));
        removeGroupButton.setTooltip(new Tooltip(I18nUtils.getText(registry, StorageUiBundle.Bookmark.REMOVE_GROUP)));
        importButton.setTooltip(new Tooltip(I18nUtils.getText(registry, StorageUiBundle.Bookmark.IMPORT)));
        exportButton.setTooltip(new Tooltip(I18nUtils.getText(registry, StorageUiBundle.Bookmark.EXPORT)));
        addBookmarkButton.setTooltip(new Tooltip(I18nUtils.getText(registry, StorageUiBundle.Bookmark.ADD_TITLE)));
        removeBookmarkButton.setTooltip(new Tooltip(I18nUtils.getText(registry,
                StorageUiBundle.Bookmark.REMOVE_BOOKMARK)));
    }

    private void buildGroupTable() {
        var viewModel = getViewModel();
        groupTableView.setItems(viewModel.getGroups());
        groupTableView.setEditable(true);
        groupTableView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        groupTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        groupTableView.setPlaceholder(new Label(""));
        groupTableView.setRowFactory(new ReorderableRowFactory<StorageFile>(this::onMoveGroup)
                .acceptDrops(bookmarkTableView, this::onMoveBookmarkToGroup));

        groupNameColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getName()));
        groupNameColumn.setCellFactory(column -> new NameCell<StorageFile>(viewModel::isGroupNameValid,
                viewModel::onCancelNewGroup));
        groupNameColumn.setSortable(false);
        groupNameColumn.setOnEditCommit(event -> {
            viewModel.onRenameGroup(event.getRowValue(), event.getNewValue());
        });

        countColumn.setCellValueFactory(data -> Bindings.valueAt(viewModel.getCountsByGroup(),
                data.getValue().getUri()));
        countColumn.setSortable(false);
        countColumn.setEditable(false);
        countColumn.setStyle("-fx-alignment: CENTER-RIGHT;");
        countColumn.setMinWidth(60);
        countColumn.setMaxWidth(90);

        setUpIconColumn(groupIconColumn, StorageIcons.BOOKMARK_GROUP);
        groupTableView.getColumns().add(groupIconColumn);
        groupTableView.getColumns().add(groupNameColumn);
        groupTableView.getColumns().add(countColumn);
    }

    private void buildBookmarkTable() {
        var viewModel = getViewModel();
        bookmarkTableView.setItems(viewModel.getBookmarks());
        bookmarkTableView.setEditable(true);
        bookmarkTableView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        bookmarkTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        bookmarkTableView.setPlaceholder(new Label(""));
        bookmarkTableView.setRowFactory(new ReorderableRowFactory<StorageFile>(this::onMoveBookmark));

        bookmarkNameColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getName()));
        bookmarkNameColumn.setCellFactory(column -> new NameCell<StorageFile>(viewModel::isBookmarkNameValid,
                bookmark -> viewModel.onCancelNewBookmark()));
        bookmarkNameColumn.setSortable(false);
        bookmarkNameColumn.setOnEditCommit(event -> {
            var index = event.getTablePosition().getRow();
            viewModel.onRenameBookmark(index, event.getNewValue());
            if (viewModel.isNewBookmark(index)) {
                editBookmarkUri(index);
            }
        });

        uriColumn.setCellValueFactory(data -> {
            var link = data.getValue().getLink();
            return new ReadOnlyStringWrapper(link == null ? "" : link.getTargetUri().toString());
        });
        uriColumn.setCellFactory(column -> new NameCell<StorageFile>(viewModel::isUriValid,
                bookmark -> viewModel.onCancelNewBookmark()));
        uriColumn.setSortable(false);
        uriColumn.setOnEditCommit(event -> {
            viewModel.onChangeBookmarkUri(event.getTablePosition().getRow(), event.getNewValue());
        });

        setUpIconColumn(bookmarkIconColumn, StorageIcons.BOOKMARK);
        bookmarkTableView.getColumns().add(bookmarkIconColumn);
        bookmarkTableView.getColumns().add(bookmarkNameColumn);
        bookmarkTableView.getColumns().add(uriColumn);
    }

    /**
     * Makes the column a narrow one that shows the icon in every row and can't be changed, sorted or resized.
     */
    private <T> void setUpIconColumn(TableColumn<T, T> column, FontIcon<?> icon) {
        column.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue()));
        column.setCellFactory(c -> new TableCell<T, T>() {
            @Override
            protected void updateItem(@Nullable T item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : new FontIconView(icon));
            }
        });
        column.setSortable(false);
        column.setEditable(false);
        column.setResizable(false);
        column.setReorderable(false);
        column.setMinWidth(36);
        column.setMaxWidth(36);
        column.setPrefWidth(36);
    }

    private void updateDividerPosition(double position) {
        splitPane.getDividers().get(0).setPosition(position);
    }

    /**
     * Stops the editing of a bookmark when another group is selected: a position left in editingCell would start the
     * editing in the cell that gets this position next.
     */
    private void stopBookmarkEditing() {
        bookmarkTableView.edit(-1, null);
    }

    private void updateGroup(@Nullable StorageFile group) {
        if (group == null) {
            groupTableView.getSelectionModel().clearSelection();
        } else {
            groupTableView.getSelectionModel().select(group);
            groupTableView.scrollTo(group);
        }
    }

    private void updateBookmark(@Nullable StorageFile bookmark) {
        if (bookmark == null) {
            bookmarkTableView.getSelectionModel().clearSelection();
        } else {
            bookmarkTableView.getSelectionModel().select(bookmark);
            bookmarkTableView.scrollTo(bookmark);
        }
    }

    protected void onAddGroup() {
        editGroup(getViewModel().onAddGroup());
    }

    private void editSelectedGroup() {
        editGroup(groupTableView.getSelectionModel().getSelectedIndex());
    }

    private void editGroup(int index) {
        if (index < 0) {
            return;
        }
        groupTableView.getSelectionModel().select(index);
        groupTableView.scrollTo(index);
        Platform.runLater(() -> {
            bookmarkTableView.edit(-1, null);
            groupTableView.edit(index, groupNameColumn);
        });
    }

    protected void onAddBookmark() {
        var index = getViewModel().onAddBookmark();
        if (index >= 0) {
            bookmarkTableView.getSelectionModel().select(index);
            bookmarkTableView.scrollTo(index);
            Platform.runLater(() -> {
                bookmarkTableView.edit(index, bookmarkNameColumn);
            });
        }
    }

    private void editBookmarkUri(int index) {
        Platform.runLater(() -> {
            bookmarkTableView.getSelectionModel().select(index);
            bookmarkTableView.edit(index, uriColumn);
        });
    }

    private void editSelectedBookmark() {
        var index = bookmarkTableView.getSelectionModel().getSelectedIndex();
        if (index >= 0) {
            Platform.runLater(() -> bookmarkTableView.edit(index, bookmarkNameColumn));
        }
    }

    protected void onMoveGroup(int from, int to) {
        getViewModel().onMoveGroup(from, to);
    }

    protected void onMoveBookmark(int from, int to) {
        getViewModel().onMoveBookmark(from, to);
    }

    protected void onMoveBookmarkToGroup(int bookmarkIndex, int groupIndex) {
        getViewModel().onMoveBookmarkToGroup(bookmarkIndex, groupTableView.getItems().get(groupIndex));
    }
}
