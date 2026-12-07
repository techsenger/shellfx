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

package com.techsenger.shellfx.demo.dialogs;

import com.techsenger.shellfx.core.ShellContext;
import com.techsenger.shellfx.demo.storage.DemoFileChooserDialogView;
import com.techsenger.shellfx.demo.storage.DemoFileChooserDialogViewModel;
import com.techsenger.shellfx.demo.storage.DemoFileStorage;
import atlantafx.base.theme.Styles;
import com.techsenger.shellfx.core.dialog.AbstractDialogView;
import com.techsenger.shellfx.core.dialog.DialogParams;
import com.techsenger.shellfx.core.dialog.DialogPort;
import com.techsenger.shellfx.core.dialog.DialogView;
import com.techsenger.shellfx.core.window.AbstractFrameWindowView;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.demo.page.PageDialogParams;
import com.techsenger.shellfx.demo.page.PageDialogView;
import com.techsenger.shellfx.demo.page.PageDialogViewModel;
import com.techsenger.shellfx.dialogs.alert.AlertDialogParams;
import com.techsenger.shellfx.dialogs.alert.AlertDialogPort;
import com.techsenger.shellfx.dialogs.alert.AlertDialogView;
import com.techsenger.shellfx.dialogs.alert.AlertDialogViewModel;
import com.techsenger.shellfx.dialogs.namevalue.NameValueDialogPort;
import com.techsenger.shellfx.dialogs.namevalue.NameValueDialogView;
import com.techsenger.shellfx.dialogs.namevalue.NameValueDialogViewModel;
import com.techsenger.shellfx.dialogs.progress.ProgressDialogParams;
import com.techsenger.shellfx.dialogs.progress.ProgressDialogPort;
import com.techsenger.shellfx.dialogs.progress.ProgressDialogView;
import com.techsenger.shellfx.dialogs.progress.ProgressDialogViewModel;
import com.techsenger.shellfx.dialogs.text.LongTextDialogParams;
import com.techsenger.shellfx.dialogs.text.LongTextDialogPort;
import com.techsenger.shellfx.dialogs.text.LongTextDialogView;
import com.techsenger.shellfx.dialogs.text.LongTextDialogViewModel;
import com.techsenger.shellfx.dialogs.text.TextChoiceDialogParams;
import com.techsenger.shellfx.dialogs.text.TextChoiceDialogPort;
import com.techsenger.shellfx.dialogs.text.TextChoiceDialogView;
import com.techsenger.shellfx.dialogs.text.TextChoiceDialogViewModel;
import com.techsenger.shellfx.dialogs.text.TextDialogParams;
import com.techsenger.shellfx.dialogs.text.TextDialogPort;
import com.techsenger.shellfx.dialogs.text.TextDialogView;
import com.techsenger.shellfx.dialogs.text.TextDialogViewModel;
import com.techsenger.shellfx.dialogs.text.TextsDialogParams;
import com.techsenger.shellfx.dialogs.text.TextsDialogPort;
import com.techsenger.shellfx.dialogs.text.TextsDialogView;
import com.techsenger.shellfx.dialogs.text.TextsDialogViewModel;
import com.techsenger.shellfx.material.button.ResultButton;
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
import com.techsenger.shellfx.storage.ui.chooser.DirectoryChooserDialogParams;
import com.techsenger.shellfx.storage.ui.chooser.DirectoryChooserDialogPort;
import com.techsenger.shellfx.storage.ui.chooser.DirectoryChooserDialogView;
import com.techsenger.shellfx.storage.ui.chooser.DirectoryChooserDialogViewModel;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogParams;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogPort;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogView;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogViewModel;
import java.util.Arrays;
import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 *
 * @author Pavel Castornii
 */
public class DialogsDialogView<VM extends DialogsDialogViewModel<?>> extends AbstractDialogView<VM> {

    public class Composer extends AbstractFrameWindowView<VM>.Composer implements DialogsDialogComposer {

        @Override
        public AlertDialogPort openAlertDialog(AlertDialogParams params) {
            var viewModel = new AlertDialogViewModel<>(params);
            var dialogView = new AlertDialogView<>(viewModel, getStylesheetRegistry());
            dialogView.initialize();
            addDialog(dialogView);
            return viewModel;
        }

        @Override
        public NameValueDialogPort openNameValueDialog(DialogParams params) {
            var viewModel = new NameValueDialogViewModel<>(params);
            var dialogView = new NameValueDialogView<>(viewModel, getStylesheetRegistry());
            dialogView.initialize();
            addDialog(dialogView);
            return viewModel;
        }

        @Override
        public TextDialogPort openTextDialog(TextDialogParams params) {
            var viewModel = new TextDialogViewModel<>(params);
            var dialogView = new TextDialogView<>(viewModel, getStylesheetRegistry());
            dialogView.initialize();
            addDialog(dialogView);
            return viewModel;
        }

        @Override
        public TextsDialogPort openTextsDialog(TextsDialogParams params) {
            var viewModel = new TextsDialogViewModel<>(params);
            var dialogView = new TextsDialogView<>(viewModel, getStylesheetRegistry());
            dialogView.initialize();
            addDialog(dialogView);
            return viewModel;
        }

        @Override
        public TextChoiceDialogPort openTextChoiceDialog(TextChoiceDialogParams params) {
            var viewModel = new TextChoiceDialogViewModel<>(params);
            var dialogView = new TextChoiceDialogView<>(viewModel, getStylesheetRegistry());
            dialogView.initialize();
            addDialog(dialogView);
            return viewModel;
        }

        @Override
        public LongTextDialogPort openLongTextDialog(LongTextDialogParams params) {
            var viewModel = new LongTextDialogViewModel<>(params);
            var dialogView = new LongTextDialogView<>(viewModel, getStylesheetRegistry());
            dialogView.initialize();
            addDialog(dialogView);
            return viewModel;
        }

        @Override
        public ProgressDialogPort openProgressDialog(ProgressDialogParams params) {
            var viewModel = new ProgressDialogViewModel<>(params);
            var dialogView = new ProgressDialogView<>(viewModel, getStylesheetRegistry());
            dialogView.initialize();
            addDialog(dialogView);
            return viewModel;
        }

        @Override
        public FileChooserDialogPort openFileChooserDialog(FileChooserDialogParams params) {
            var viewModel = new FileChooserDialogViewModel<>(params);
            var dialogView = new FileChooserDialogView<>(viewModel, context);
            dialogView.initialize();
            addDialog(dialogView);
            return viewModel;
        }

        @Override
        public FileChooserDialogPort openDemoFileChooserDialog(
                FileChooserDialogParams params, DemoFileStorage demoStorage) {
            var viewModel = new DemoFileChooserDialogViewModel(params, demoStorage);
            var dialogView = new DemoFileChooserDialogView(viewModel, context);
            dialogView.initialize();
            addDialog(dialogView);
            return viewModel;
        }

        @Override
        public DirectoryChooserDialogPort openDirectoryChooserDialog(DirectoryChooserDialogParams params) {
            var viewModel = new DirectoryChooserDialogViewModel<>(params);
            var dialogView = new DirectoryChooserDialogView<>(viewModel, context);
            dialogView.initialize();
            addDialog(dialogView);
            return viewModel;
        }

        @Override
        public BookmarkDialogPort openAddBookmarkDialog(BookmarkDialogParams params) {
            var viewModel = new AddBookmarkDialogViewModel<>(params);
            var dialogView = new AddBookmarkDialogView<>(viewModel, getStylesheetRegistry());
            dialogView.initialize();
            addDialog(dialogView);
            return viewModel;
        }

        @Override
        public EditBookmarkDialogPort openEditBookmarkDialog(BookmarkDialogParams params) {
            var viewModel = new EditBookmarkDialogViewModel<>(params);
            var dialogView = new EditBookmarkDialogView<>(viewModel, getStylesheetRegistry());
            dialogView.initialize();
            addDialog(dialogView);
            return viewModel;
        }

        @Override
        public BookmarksDialogPort openBookmarksDialog(BookmarksDialogParams params) {
            var viewModel = new BookmarksDialogViewModel<>(params);
            var dialogView = new BookmarksDialogView<>(viewModel, context);
            dialogView.initialize();
            addDialog(dialogView);
            return viewModel;
        }

        @Override
        public DialogPort openPagedDialog(PageDialogParams params) {
            var viewModel = new PageDialogViewModel<>(params);
            var dialogView = new PageDialogView<>(viewModel, getStylesheetRegistry());
            dialogView.initialize();
            addDialog(dialogView);
            return viewModel;
        }

        private void addDialog(DialogView<?> dialog) {
            if (dialog.getViewModel().getWindowType() == WindowType.NESTED) {
                getParent().getComposer().addDialog(dialog);
            } else {
                dialog.getWindow().initOwner(getNode().getScene().getWindow());
            }
        }
    }

    private final ListView<DialogType> listView = new ListView<>();

    private final VBox wrapper = new VBox(listView);

    private final ResultButton closeButton = new ResultButton(DialogsDialogButtons.CLOSE, "Close");

    private final ComboBox<WindowType> windowTypeComboBox =
            new ComboBox(FXCollections.observableArrayList(WindowType.values()));

    private final ShellContext context;

    public DialogsDialogView(VM viewModel, ShellContext context) {
        super(viewModel, context.getStylesheetRegistry());
        this.context = context;
    }

    @Override
    public void requestFocus() {
        listView.requestFocus();
    }

    @Override
    public Composer getComposer() {
        return (Composer) super.getComposer();
    }

    @Override
    protected Composer createComposer() {
        return new DialogsDialogView.Composer();
    }

    @Override
    protected void build() {
        super.build();
        listView.setItems(FXCollections.observableArrayList(Arrays.asList(DialogType.values())));
        listView.setCellFactory(lv -> new ListCell<DialogType>() {

            {
                setOnMouseClicked(event -> {
                    if (event.getClickCount() == 2 && !isEmpty()) {
                        getViewModel().onDialogClick(getItem());
                    }
                });
            }

            @Override
            protected void updateItem(DialogType item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                }
            }
        });
        wrapper.getStyleClass().add(Styles.BORDERED);
        VBox.setVgrow(wrapper, Priority.ALWAYS);
        VBox.setVgrow(listView, Priority.ALWAYS);
        getContentBox().getChildren().add(wrapper);
        getLeftBottomBox().getChildren().add(windowTypeComboBox);
        registerButtons(closeButton);
    }

    @Override
    protected void addListeners() {
        super.addListeners();
        windowTypeComboBox.getSelectionModel().selectedItemProperty()
                .addListener((ov, oldV, newV) -> getViewModel().selectedWindowTypeProperty().set(newV));
        windowTypeComboBox.getSelectionModel().select(0);
    }
}
