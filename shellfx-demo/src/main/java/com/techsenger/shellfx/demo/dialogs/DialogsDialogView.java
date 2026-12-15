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

import atlantafx.base.theme.Styles;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.i18n.TextKey;
import com.techsenger.shellfx.core.dialog.AbstractDialogView;
import com.techsenger.shellfx.core.dialog.DialogPort;
import com.techsenger.shellfx.core.dialog.DialogView;
import com.techsenger.shellfx.core.window.AbstractFrameWindowView;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.demo.DemoComponentFactory;
import com.techsenger.shellfx.demo.dialog.DemoDialogParams;
import com.techsenger.shellfx.demo.i18n.DemoBundle;
import com.techsenger.shellfx.demo.page.PageDialogParams;
import com.techsenger.shellfx.demo.storage.DemoFileStorage;
import com.techsenger.shellfx.dialogs.DialogsComponentFactory;
import com.techsenger.shellfx.dialogs.alert.AlertDialogParams;
import com.techsenger.shellfx.dialogs.alert.AlertDialogPort;
import com.techsenger.shellfx.dialogs.color.ColorChooserDialogParams;
import com.techsenger.shellfx.dialogs.color.ColorChooserDialogPort;
import com.techsenger.shellfx.dialogs.color.ColorEyedropperDialogParams;
import com.techsenger.shellfx.dialogs.color.ColorEyedropperDialogPort;
import com.techsenger.shellfx.dialogs.namevalue.NameValueDialogParams;
import com.techsenger.shellfx.dialogs.namevalue.NameValueDialogPort;
import com.techsenger.shellfx.dialogs.progress.ProgressDialogParams;
import com.techsenger.shellfx.dialogs.progress.ProgressDialogPort;
import com.techsenger.shellfx.dialogs.text.LongTextDialogParams;
import com.techsenger.shellfx.dialogs.text.LongTextDialogPort;
import com.techsenger.shellfx.dialogs.text.TextChoiceDialogParams;
import com.techsenger.shellfx.dialogs.text.TextChoiceDialogPort;
import com.techsenger.shellfx.dialogs.text.TextDialogParams;
import com.techsenger.shellfx.dialogs.text.TextDialogPort;
import com.techsenger.shellfx.dialogs.text.TextsDialogParams;
import com.techsenger.shellfx.dialogs.text.TextsDialogPort;
import com.techsenger.shellfx.material.button.ResultButton;
import com.techsenger.shellfx.storage.ui.StorageComponentFactory;
import com.techsenger.shellfx.storage.ui.StorageShellContext;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarkDialogParams;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarkDialogPort;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarksDialogParams;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarksDialogPort;
import com.techsenger.shellfx.storage.ui.bookmark.EditBookmarkDialogPort;
import com.techsenger.shellfx.storage.ui.chooser.DirectoryChooserDialogParams;
import com.techsenger.shellfx.storage.ui.chooser.DirectoryChooserDialogPort;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogParams;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogPort;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import java.util.Arrays;
import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 *
 * @author Pavel Castornii
 */
public class DialogsDialogView<VM extends DialogsDialogViewModel<?>> extends AbstractDialogView<VM> {

    public class Composer extends AbstractFrameWindowView<VM>.Composer implements DialogsDialogComposer {

        @Override
        public AlertDialogPort openAlertDialog(AlertDialogParams params) {
            var dialogView = DialogsComponentFactory.createAlertDialog(getStylesheetRegistry(), params);
            addDialog(dialogView);
            return dialogView.getViewModel();
        }

        @Override
        public NameValueDialogPort openNameValueDialog(NameValueDialogParams params) {
            var dialogView = DialogsComponentFactory.createNameValueDialog(getStylesheetRegistry(), params);
            addDialog(dialogView);
            return dialogView.getViewModel();
        }

        @Override
        public TextDialogPort openTextDialog(TextDialogParams params) {
            var dialogView = DialogsComponentFactory.createTextDialog(getStylesheetRegistry(), params);
            addDialog(dialogView);
            return dialogView.getViewModel();
        }

        @Override
        public TextsDialogPort openTextsDialog(TextsDialogParams params) {
            var dialogView = DialogsComponentFactory.createTextsDialog(getStylesheetRegistry(), params);
            addDialog(dialogView);
            return dialogView.getViewModel();
        }

        @Override
        public TextChoiceDialogPort openTextChoiceDialog(TextChoiceDialogParams params) {
            var dialogView = DialogsComponentFactory.createTextChoiceDialog(getStylesheetRegistry(), params);
            addDialog(dialogView);
            return dialogView.getViewModel();
        }

        @Override
        public LongTextDialogPort openLongTextDialog(LongTextDialogParams params) {
            var dialogView = DialogsComponentFactory.createLongTextDialog(getStylesheetRegistry(), params);
            addDialog(dialogView);
            return dialogView.getViewModel();
        }

        @Override
        public ProgressDialogPort openProgressDialog(ProgressDialogParams params) {
            var dialogView = DialogsComponentFactory.createProgressDialog(getStylesheetRegistry(), params);
            addDialog(dialogView);
            return dialogView.getViewModel();
        }

        @Override
        public ColorChooserDialogPort openColorChooserDialog(ColorChooserDialogParams params) {
            var dialogView = DialogsComponentFactory.createColorChooserDialog(getStylesheetRegistry(), params);
            addDialog(dialogView);
            return dialogView.getViewModel();
        }

        @Override
        public ColorEyedropperDialogPort openColorEyedropperDialog(ColorEyedropperDialogParams params) {
            var dialogView = DialogsComponentFactory.createColorEyedropperDialog(getStylesheetRegistry(), params);
            addDialog(dialogView);
            return dialogView.getViewModel();
        }

        @Override
        public FileChooserDialogPort openFileChooserDialog(FileChooserDialogParams params) {
            var dialogView = StorageComponentFactory.createFileChooserDialog(context, params);
            addDialog(dialogView);
            return dialogView.getViewModel();
        }

        @Override
        public FileChooserDialogPort openDemoFileChooserDialog(
                FileChooserDialogParams params, DemoFileStorage demoStorage) {
            var dialogView = DemoComponentFactory.createDemoFileChooserDialog(context, demoStorage, params);
            addDialog(dialogView);
            return dialogView.getViewModel();
        }

        @Override
        public DirectoryChooserDialogPort openDirectoryChooserDialog(DirectoryChooserDialogParams params) {
            var dialogView = StorageComponentFactory.createDirectoryChooserDialog(context, params);
            addDialog(dialogView);
            return dialogView.getViewModel();
        }

        @Override
        public BookmarkDialogPort openAddBookmarkDialog(BookmarkDialogParams params) {
            var dialogView = StorageComponentFactory.createAddBookmarkDialog(getStylesheetRegistry(), params);
            addDialog(dialogView);
            return dialogView.getViewModel();
        }

        @Override
        public EditBookmarkDialogPort openEditBookmarkDialog(BookmarkDialogParams params) {
            var dialogView = StorageComponentFactory.createEditBookmarkDialog(getStylesheetRegistry(), params);
            addDialog(dialogView);
            return dialogView.getViewModel();
        }

        @Override
        public BookmarksDialogPort openBookmarksDialog(BookmarksDialogParams params) {
            var dialogView = StorageComponentFactory.createBookmarksDialog(context, params);
            addDialog(dialogView);
            return dialogView.getViewModel();
        }

        @Override
        public DialogPort openPagedDialog(PageDialogParams params) {
            var dialogView = DemoComponentFactory.createPageDialog(context, params);
            addDialog(dialogView);
            return dialogView.getViewModel();
        }

        @Override
        public DialogPort openDemoDialog(DemoDialogParams params) {
            var dialogView = DemoComponentFactory.createDemoDialog(getStylesheetRegistry(), params);
            addDialog(dialogView);
            return dialogView.getViewModel();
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

    private final ResultButton closeButton = new ResultButton(DialogsDialogButtons.CLOSE);

    private final ComboBox<WindowType> windowTypeComboBox =
            new ComboBox(FXCollections.observableArrayList(WindowType.values()));

    private final StorageShellContext context;

    public DialogsDialogView(VM viewModel, StorageShellContext context) {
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
        var registry = getViewModel().getBundleRegistry();
        closeButton.setText(I18nUtils.getText(registry, StorageUiBundle.CLOSE));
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
                    setText(I18nUtils.getText(registry, item.getTextKey()));
                }
            }
        });
        wrapper.getStyleClass().add(Styles.BORDERED);
        VBox.setVgrow(wrapper, Priority.ALWAYS);
        VBox.setVgrow(listView, Priority.ALWAYS);
        getContentBox().getChildren().add(wrapper);
        windowTypeComboBox.setConverter(new StringConverter<WindowType>() {
            @Override
            public String toString(WindowType type) {
                return type == null ? "" : I18nUtils.getText(registry, getTextKey(type));
            }

            @Override
            public WindowType fromString(String string) {
                return null;
            }
        });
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

    private TextKey getTextKey(WindowType type) {
        return switch (type) {
            case NESTED -> DemoBundle.Dialogs.WINDOW_NESTED;
            case TOP_LEVEL -> DemoBundle.Dialogs.WINDOW_TOP_LEVEL;
        };
    }
}
