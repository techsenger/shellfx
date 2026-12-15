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

import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.base.registry.Registration;
import com.techsenger.shellfx.core.close.CloseCheckResult;
import com.techsenger.shellfx.core.close.ClosePreparationResult;
import com.techsenger.shellfx.core.dialog.AbstractDialogViewModel;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.demo.dialog.DemoDialogParams;
import com.techsenger.shellfx.demo.i18n.DemoBundle;
import com.techsenger.shellfx.demo.page.PageDialogConfig;
import com.techsenger.shellfx.demo.page.PageDialogParams;
import com.techsenger.shellfx.demo.page.PageMenuType;
import com.techsenger.shellfx.demo.storage.DemoFileRefiner;
import com.techsenger.shellfx.demo.storage.DemoFileStorage;
import com.techsenger.shellfx.dialogs.alert.AlertDialogParams;
import com.techsenger.shellfx.dialogs.alert.AlertDialogType;
import com.techsenger.shellfx.dialogs.color.ColorChooserDialogButtons;
import com.techsenger.shellfx.dialogs.color.ColorChooserDialogConfig;
import com.techsenger.shellfx.dialogs.color.ColorChooserDialogParams;
import com.techsenger.shellfx.dialogs.color.ColorEyedropperDialogButtons;
import com.techsenger.shellfx.dialogs.color.ColorEyedropperDialogConfig;
import com.techsenger.shellfx.dialogs.color.ColorEyedropperDialogParams;
import com.techsenger.shellfx.dialogs.color.ColorModels;
import com.techsenger.shellfx.dialogs.namevalue.NameValueButtons;
import com.techsenger.shellfx.dialogs.namevalue.NameValueDialogParams;
import com.techsenger.shellfx.dialogs.progress.ProgressDialogConfig;
import com.techsenger.shellfx.dialogs.progress.ProgressDialogParams;
import com.techsenger.shellfx.dialogs.text.LongTextDialogConfig;
import com.techsenger.shellfx.dialogs.text.LongTextDialogParams;
import com.techsenger.shellfx.dialogs.text.TextChoiceDialogConfig;
import com.techsenger.shellfx.dialogs.text.TextChoiceDialogParams;
import com.techsenger.shellfx.dialogs.text.TextDialogConfig;
import com.techsenger.shellfx.dialogs.text.TextDialogParams;
import com.techsenger.shellfx.dialogs.text.TextsDialogConfig;
import com.techsenger.shellfx.dialogs.text.TextsDialogParams;
import com.techsenger.shellfx.material.button.ResultButtonName;
import com.techsenger.shellfx.storage.base.BookmarkStorage;
import com.techsenger.shellfx.storage.base.LinkType;
import com.techsenger.shellfx.storage.base.OperationType;
import com.techsenger.shellfx.storage.base.UriUtils;
import com.techsenger.shellfx.storage.base.async.TwoPhaseSortPolicy;
import com.techsenger.shellfx.storage.ui.StorageShellContextAccess;
import com.techsenger.shellfx.storage.ui.bookmark.AddBookmarkDialogButtons;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarkDialogConfig;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarkDialogParams;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarksDialogConfig;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarksDialogParams;
import com.techsenger.shellfx.storage.ui.chooser.ChooserDialogConfig;
import com.techsenger.shellfx.storage.ui.chooser.ChooserDialogPort;
import com.techsenger.shellfx.storage.ui.chooser.DirectoryChooserDialogButtons;
import com.techsenger.shellfx.storage.ui.chooser.DirectoryChooserDialogParams;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogButtons;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogParams;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserType;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.paint.Color;
import javafx.stage.Screen;

/**
 *
 * @author Pavel Castornii
 */
public class DialogsDialogViewModel<C extends DialogsDialogComposer> extends AbstractDialogViewModel<C> {

    private static final String LONG_INFO_MESSAGE = """
            Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et \
            dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip \
            ex ea commodo consequat.

            Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur. \
            Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est \
            laborum. Sed ut perspiciatis unde omnis iste natus error sit voluptatem accusantium doloremque \
            laudantium.

            Nemo enim ipsam voluptatem quia voluptas sit aspernatur aut odit aut fugit, sed quia consequuntur magni \
            dolores eos qui ratione voluptatem sequi nesciunt. Neque porro quisquam est, qui dolorem ipsum quia \
            dolor sit amet, consectetur, adipisci velit.""";

    private final ObjectProperty<WindowType> selectedWindowType = new SimpleObjectProperty<>();

    /**
     * The registration of the demo storage of the slow chooser, removed when the chooser is closed or another one is
     * opened.
     */
    private Registration demoStorageRegistration;

    private final Map<DialogType, Runnable> dialogActionsByType = Map.ofEntries(
            Map.entry(DialogType.INFO, () -> {
                var params = new AlertDialogParams(getContextAccess(), selectedWindowType.get(), AlertDialogType.INFO);
                var dialog = getComposer().openAlertDialog(params);
                dialog.setMessage(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.ALL_DONE));
                dialog.setVisible(true);
            }),
            Map.entry(DialogType.INFO_LONG, () -> {
                var params = new AlertDialogParams(getContextAccess(), selectedWindowType.get(), AlertDialogType.INFO);
                var dialog = getComposer().openAlertDialog(params);
                dialog.setMessage(LONG_INFO_MESSAGE);
                dialog.setVisible(true);
            }),
            Map.entry(DialogType.WARNING, () -> {
                var params = new AlertDialogParams(getContextAccess(), selectedWindowType.get(),
                        AlertDialogType.WARNING);
                var dialog = getComposer().openAlertDialog(params);
                dialog.setMessage(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.ATTENTION));
                dialog.setVisible(true);
            }),
            Map.entry(DialogType.ERROR, () -> {
                var params = new AlertDialogParams(getContextAccess(), selectedWindowType.get(), AlertDialogType.ERROR);
                var dialog = getComposer().openAlertDialog(params);
                dialog.setMessage(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.FAILED_TWICE));
                dialog.setVisible(true);
            }),
            Map.entry(DialogType.CONFIRMATION, () -> {
                var params = new AlertDialogParams(getContextAccess(), selectedWindowType.get(),
                        AlertDialogType.CONFIRMATION);
                var dialog = getComposer().openAlertDialog(params);
                dialog.setMessage(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.SURE));
                dialog.setVisible(true);
            }),
            Map.entry(DialogType.NAME_VALUE, () -> {
                var params = new NameValueDialogParams(null, getContextAccess(), selectedWindowType.get());
                var dialog = getComposer().openNameValueDialog(params);
                dialog.setTitle(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.TYPE_NAME_VALUE));
                dialog.setName(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.SOME_NAME));
                dialog.setValue(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.SOME_VALUE));
                dialog.setRightButtons(NameValueButtons.OK);
                dialog.setVisible(true);
            }),
            Map.entry(DialogType.TEXT, () -> {
                var config = getContextAccess().getConfigManager().getOrCreateConfig(TextDialogConfig.class,
                        TextDialogConfig::new);
                var params = new TextDialogParams(config, getContextAccess(), selectedWindowType.get());
                var dialog = getComposer().openTextDialog(params);
                dialog.setTitle(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.TYPE_TEXT));
                dialog.setText(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.SOME_TEXT));
                dialog.setVisible(true);
            }),
            Map.entry(DialogType.TEXTS, () -> {
                var config = getContextAccess().getConfigManager().getOrCreateConfig(TextsDialogConfig.class,
                        TextsDialogConfig::new);
                var params = new TextsDialogParams(config, getContextAccess(), selectedWindowType.get());
                var dialog = getComposer().openTextsDialog(params);
                dialog.setTitle(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.TYPE_TEXTS));
                dialog.getTexts().setAll(createSampleTexts());
                dialog.setEditable(false);
                dialog.setText(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.SECOND));
                dialog.setVisible(true);
            }),
            Map.entry(DialogType.TEXT_CHOICE, () -> {
                var config = getContextAccess().getConfigManager().getOrCreateConfig(TextChoiceDialogConfig.class,
                        TextChoiceDialogConfig::new);
                var params = new TextChoiceDialogParams(config, getContextAccess(), selectedWindowType.get());
                var dialog = getComposer().openTextChoiceDialog(params);
                dialog.setTitle(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.TYPE_TEXT_CHOICE));
                dialog.getTexts().setAll(createSampleTexts());
                dialog.setText(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.SECOND));
                dialog.setVisible(true);
            }),
            Map.entry(DialogType.LONG_TEXT, () -> {
                var config = getContextAccess().getConfigManager().getOrCreateConfig(LongTextDialogConfig.class,
                        LongTextDialogConfig::new);
                var params = new LongTextDialogParams(config, getContextAccess(), selectedWindowType.get());
                var dialog = getComposer().openLongTextDialog(params);
                dialog.setTitle(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.TYPE_LONG_TEXT));
                dialog.setText(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.FIRST_LINE) + "\n"
                        + I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.SECOND_LINE));
                dialog.setVisible(true);
            }),
            Map.entry(DialogType.PROGRESS, () -> {
                var config = getContextAccess().getConfigManager().getOrCreateConfig(ProgressDialogConfig.class,
                        ProgressDialogConfig::new);
                var params = new ProgressDialogParams(config, getContextAccess(), selectedWindowType.get());
                var dialog = getComposer().openProgressDialog(params);
                dialog.setMessage(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.WORKING));
                dialog.setStepsVisible(true);
                dialog.setStepCount(10);
                dialog.setCurrentStep(3);
                dialog.setProgress(0.3);
                dialog.setVisible(true);
            }),
            Map.entry(DialogType.COLOR_CHOOSER, () -> showColorChooserDialog()),
            Map.entry(DialogType.COLOR_EYEDROPPER, () -> showColorEyedropperDialog()),
            Map.entry(DialogType.OPEN_FILE, () -> showFileChooserDialog(FileChooserType.OPEN)),
            Map.entry(DialogType.SAVE_FILE, () -> showFileChooserDialog(FileChooserType.SAVE_AS)),
            Map.entry(DialogType.SAVE_FILE_SLOW, () -> showDemoFileChooserDialog()),
            Map.entry(DialogType.SELECT_FOLDER, () -> showDirectoryChooserDialog()),
            Map.entry(DialogType.ADD_BOOKMARK, () -> showAddBookmarkDialog()),
            Map.entry(DialogType.EDIT_BOOKMARK, () -> showEditBookmarkDialog()),
            Map.entry(DialogType.BOOKMARKS, () -> showBookmarksDialog()),
            Map.entry(DialogType.PAGE, () -> showPagedDialog(PageMenuType.FLAT)),
            Map.entry(DialogType.TREE_PAGE, () -> showPagedDialog(PageMenuType.TREE)),
            Map.entry(DialogType.DEMO, () -> showDemoDialog())
    );

    public DialogsDialogViewModel(DialogsDialogParams params) {
        super(params);
    }

    public BundleRegistry getBundleRegistry() {
        return getContextAccess().getBundleRegistry();
    }

    @Override
    public CloseCheckResult isReadyToClose() {
        return CloseCheckResult.READY;
    }

    @Override
    public void prepareToClose(Consumer<ClosePreparationResult> resultCallback) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public ObjectProperty<WindowType> selectedWindowTypeProperty() {
        return selectedWindowType;
    }

    @Override
    protected DialogsDialogParams getParams() {
        return (DialogsDialogParams) super.getParams();
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        setTitle(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.TITLE));
        setOnResult((result) -> closeSafely());
        setRightButtons(DialogsDialogButtons.CLOSE);
    }

    protected void onDialogClick(DialogType type) {
        var action = this.dialogActionsByType.get(type);
        action.run();
    }

    private List<String> createSampleTexts() {
        return List.of(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.FIRST),
                I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.SECOND),
                I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.THIRD));
    }

    private void showDemoDialog() {
        var params = new DemoDialogParams(null, getContextAccess(), selectedWindowType.get());
        var dialog = getComposer().openDemoDialog(params);
        dialog.setOnResult((buttonName) -> dialog.closeSafely());
        dialog.setVisible(true);
    }

    private void showColorChooserDialog() {
        var contextAccess = getContextAccess();
        var config = contextAccess.getConfigManager().getOrCreateConfig(ColorChooserDialogConfig.class,
                ColorChooserDialogConfig::new);
        var params = new ColorChooserDialogParams(config, contextAccess, selectedWindowType.get(),
                ColorModels.createDefault(), Color.web("#3A7BD5"));
        var dialog = getComposer().openColorChooserDialog(params);
        dialog.setOnResult((buttonName) -> {
            if (buttonName == ColorChooserDialogButtons.OK) {
                System.out.println("Color: " + dialog.getColor());
            }
            dialog.closeSafely();
        });
        dialog.setVisible(true);
    }

    private void showColorEyedropperDialog() {
        var contextAccess = getContextAccess();
        var config = contextAccess.getConfigManager().getOrCreateConfig(ColorEyedropperDialogConfig.class,
                ColorEyedropperDialogConfig::new);
        var params = new ColorEyedropperDialogParams(config, contextAccess, selectedWindowType.get());
        var dialog = getComposer().openColorEyedropperDialog(params);
        dialog.setScreen(Screen.getPrimary());
        dialog.setOnResult((buttonName) -> {
            var color = dialog.getColor();
            if (buttonName == ColorEyedropperDialogButtons.OK && color != null) {
                System.out.println("Color: " + color);
            }
            dialog.closeSafely();
        });
        dialog.setVisible(true);
    }

    private void showFileChooserDialog(FileChooserType type) {
        var contextAccess = getContextAccess();
        var config = contextAccess.getConfigManager().getOrCreateConfig(ChooserDialogConfig.class,
                ChooserDialogConfig::new);
        var params = new FileChooserDialogParams(config, contextAccess, selectedWindowType.get(), type);
        var dialog = getComposer().openFileChooserDialog(params);
        var mainButton = type == FileChooserType.OPEN ? FileChooserDialogButtons.OPEN : FileChooserDialogButtons.SAVE;
        setChooserResultHandler(dialog, mainButton, null);
        dialog.setVisible(true);
    }

    private void showDirectoryChooserDialog() {
        var contextAccess = getContextAccess();
        var config = contextAccess.getConfigManager().getOrCreateConfig(ChooserDialogConfig.class,
                ChooserDialogConfig::new);
        var params = new DirectoryChooserDialogParams(config, contextAccess, selectedWindowType.get());
        var dialog = getComposer().openDirectoryChooserDialog(params);
        setChooserResultHandler(dialog, DirectoryChooserDialogButtons.SELECT, null);
        dialog.setVisible(true);
    }

    /**
     * Shows a chooser over the slow demo storage, which lists its directory in three seconds, five of the files not
     * ready. The button of the dialog lets the second phase go on, which takes three seconds for each of those files,
     * and the files are sorted again after it.
     */
    private void showDemoFileChooserDialog() {
        var contextAccess = getContextAccess();
        var registry = contextAccess.getFileStorageRegistry();
        var demoStorage = new DemoFileStorage();
        var config = contextAccess.getConfigManager().getOrCreateConfig(ChooserDialogConfig.class,
                ChooserDialogConfig::new);
        unregisterDemoStorage();
        this.demoStorageRegistration = registry.registerCustomStorage(demoStorage);
        var params = new FileChooserDialogParams(config, contextAccess, selectedWindowType.get(),
                FileChooserType.SAVE_AS);
        params.setFileRefiner(new DemoFileRefiner(registry));
        params.setTwoPhaseSortPolicy(TwoPhaseSortPolicy.AFTER_EACH_PHASE);
        // the demo storage is a network one, so the dialog does not pick it as the local default
        params.setDirectory(demoStorage.getUri());
        var dialog = getComposer().openDemoFileChooserDialog(params, demoStorage);
        setChooserResultHandler(dialog, FileChooserDialogButtons.SAVE, this::unregisterDemoStorage);
        dialog.setVisible(true);
    }

    private void unregisterDemoStorage() {
        if (this.demoStorageRegistration != null) {
            this.demoStorageRegistration.unregister();
            this.demoStorageRegistration = null;
        }
    }

    private void setChooserResultHandler(ChooserDialogPort dialog, ResultButtonName mainButton, Runnable onClosed) {
        dialog.setOnResult((buttonName) -> {
            if (buttonName == mainButton) {
                var result = dialog.getResult();
                System.out.println("Result: " + (result != null ? result.getUri() : null));
            }
            dialog.closeSafely();
            if (onClosed != null) {
                onClosed.run();
            }
        });
    }

    /**
     * Shows the dialog for the root of the primary storage: the one that adds a bookmark of it, created on Add, or,
     * if it has bookmarks, the one that edits them.
     */
    private void showAddBookmarkDialog() {
        var dialog = getComposer().openAddBookmarkDialog(createBookmarkDialogParams());
        dialog.setOnResult((buttonName) -> {
            if (buttonName == AddBookmarkDialogButtons.ADD) {
                var group = dialog.getGroup();
                if (group != null) {
                    try {
                        var name = dialog.getName().trim();
                        getBookmarkStorage().createLink(UriUtils.resolvePath(group.getUri(), name, false),
                                LinkType.SOFT, name, URI.create(dialog.getUri().trim()), OperationType.PRIMARY);
                    } catch (IOException ex) {
                        System.out.println("The bookmark couldn't be added: " + ex);
                    }
                }
            }
            dialog.closeSafely();
        });
        dialog.setVisible(true);
    }

    private void showEditBookmarkDialog() {
        var params = createBookmarkDialogParams();
        if (getBookmarkStorage().getLinks(params.getDirectory().getUri()).isEmpty()) {
            var alertParams = new AlertDialogParams(getContextAccess(), selectedWindowType.get(),
                    AlertDialogType.WARNING);
            var alert = getComposer().openAlertDialog(alertParams);
            alert.setMessage(I18nUtils.getText(getBundleRegistry(), DemoBundle.Dialogs.NO_BOOKMARKS));
            alert.setVisible(true);
            return;
        }
        var dialog = getComposer().openEditBookmarkDialog(params);
        dialog.setOnResult((buttonName) -> dialog.closeSafely());
        dialog.setVisible(true);
    }

    /**
     * Creates the params of the bookmark dialogs for the root of the primary storage, the directory they show.
     */
    private BookmarkDialogParams createBookmarkDialogParams() {
        var contextAccess = getContextAccess();
        var directory = contextAccess.getFileStorageRegistry().getPrimaryStorage().orElseThrow().getRoot();
        var config = contextAccess.getConfigManager().getOrCreateConfig(BookmarkDialogConfig.class,
                BookmarkDialogConfig::new);
        return new BookmarkDialogParams(config, contextAccess, selectedWindowType.get(), directory);
    }

    private BookmarkStorage getBookmarkStorage() {
        return getContextAccess().getFileStorageRegistry().getBookmarkStorage().orElseThrow();
    }

    private void showBookmarksDialog() {
        var contextAccess = getContextAccess();
        var config = contextAccess.getConfigManager().getOrCreateConfig(BookmarksDialogConfig.class,
                BookmarksDialogConfig::new);
        var params = new BookmarksDialogParams(config, contextAccess, selectedWindowType.get());
        var dialog = getComposer().openBookmarksDialog(params);
        dialog.setOnResult((buttonName) -> dialog.closeSafely());
        dialog.setVisible(true);
    }

    private void showPagedDialog(PageMenuType menuType) {
        var contextAccess = getContextAccess();
        var config = contextAccess.getConfigManager().getOrCreateConfig(PageDialogConfig.class,
                PageDialogConfig::new);
        var params = new PageDialogParams(config, contextAccess, selectedWindowType.get(), menuType);
        var dialog = getComposer().openPagedDialog(params);
        dialog.setVisible(true);
    }

    private StorageShellContextAccess getContextAccess() {
        return getParams().getContextAccess();
    }
}
