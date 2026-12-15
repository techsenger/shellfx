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

package com.techsenger.shellfx.storage.ui.registrars;

import atlantafx.base.theme.Styles;
import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.i18n.TextKey;
import com.techsenger.shellfx.base.icon.FontIcon;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.registrars.AbstractControlRegistrar;
import com.techsenger.shellfx.core.registries.SimpleControlProvider;
import com.techsenger.shellfx.core.registries.SimpleGroupProvider;
import com.techsenger.shellfx.dialogs.style.DialogIcons;
import com.techsenger.shellfx.material.icon.FontIconView;
import com.techsenger.shellfx.material.slot.ToolBarSlot;
import com.techsenger.shellfx.material.style.StyleClasses;
import com.techsenger.shellfx.storage.base.registries.FileStorageRegistry;
import com.techsenger.shellfx.storage.ui.StorageShellContext;
import com.techsenger.shellfx.storage.ui.chooser.AbstractChooserDialogView;
import com.techsenger.shellfx.storage.ui.chooser.AbstractChooserDialogViewModel;
import com.techsenger.shellfx.storage.ui.chooser.Mode;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import com.techsenger.shellfx.storage.ui.slots.ChooserDialogSlots.LeadingToolBar;
import com.techsenger.shellfx.storage.ui.slots.ChooserDialogSlots.TrailingToolBar;
import com.techsenger.shellfx.storage.ui.style.StorageIcons;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToolBar;
import javafx.scene.control.Tooltip;

/**
 * Registers the tool bars of the chooser dialogs, their groups and their buttons. Where the groups sit is set by
 * {@link ChooserDialogSlotRegistrar}.
 *
 * @author Pavel Castornii
 */
public class ChooserDialogControlRegistrar extends AbstractControlRegistrar {

    /**
     * Provides an icon button that performs an action of the dialog and can be disabled by a condition of the dialog.
     */
    private static final class ButtonProvider extends SimpleControlProvider<AbstractChooserDialogView<?>, Button> {

        private final FontIcon<?> icon;

        private final TextKey tooltip;

        private final @Nullable Function<AbstractChooserDialogViewModel<?>, ObservableValue<Boolean>> disabled;

        private final Consumer<AbstractChooserDialogViewModel<?>> action;

        ButtonProvider(FontIcon<?> icon, TextKey tooltip,
                @Nullable Function<AbstractChooserDialogViewModel<?>, ObservableValue<Boolean>> disabled,
                Consumer<AbstractChooserDialogViewModel<?>> action) {
            this.icon = icon;
            this.tooltip = tooltip;
            this.disabled = disabled;
            this.action = action;
        }

        @Override
        public void initialize(AbstractChooserDialogView<?> view) {
            super.initialize(view);
            var viewModel = view.getViewModel();
            var button = new Button(null, new FontIconView(icon));
            button.getStyleClass().addAll(StyleClasses.SQUARE, Styles.FLAT);
            button.setTooltip(new Tooltip(I18nUtils.getText(viewModel.getBundleRegistry(), tooltip)));
            if (disabled != null) {
                button.disableProperty().bind(disabled.apply(viewModel));
            }
            button.setOnAction(e -> action.accept(viewModel));
            setControl(button);
        }

        @Override
        public void deinitialize(AbstractChooserDialogView<?> view) {
            super.deinitialize(view);
            if (disabled != null) {
                getControl().disableProperty().unbind();
            }
        }
    }

    /**
     * Provides a toggle button that shows the files in one of the modes; it is selected while the dialog is in it.
     */
    private static final class ModeButtonProvider
            extends SimpleControlProvider<AbstractChooserDialogView<?>, ToggleButton> {

        private final FontIcon<?> icon;

        private final TextKey tooltip;

        private final Mode mode;

        private final ChangeListener<Mode> modeListener;

        ModeButtonProvider(FontIcon<?> icon, TextKey tooltip, Mode mode) {
            this.icon = icon;
            this.tooltip = tooltip;
            this.mode = mode;
            this.modeListener = (ov, oldV, newV) -> getControl().setSelected(newV == mode);
        }

        @Override
        public void initialize(AbstractChooserDialogView<?> view) {
            super.initialize(view);
            var viewModel = view.getViewModel();
            var button = new ToggleButton(null, new FontIconView(icon));
            button.getStyleClass().addAll(StyleClasses.SQUARE, Styles.FLAT);
            button.setTooltip(new Tooltip(I18nUtils.getText(viewModel.getBundleRegistry(), tooltip)));
            button.setSelected(viewModel.getMode() == mode);
            button.setOnAction(e -> {
                viewModel.setMode(mode);
                // a click on the selected button unselects it, but one of the modes is always on
                button.setSelected(true);
            });
            setControl(button);
            viewModel.modeProperty().addListener(modeListener);
        }

        @Override
        public void deinitialize(AbstractChooserDialogView<?> view) {
            super.deinitialize(view);
            AbstractChooserDialogViewModel<?> viewModel = view.getViewModel();
            viewModel.modeProperty().removeListener(modeListener);
        }
    }

    /**
     * Provides the toggle button that shows whether the current directory is bookmarked. It bookmarks the directory or
     * opens the editing of its bookmarks.
     */
    private static final class BookmarkButtonProvider
            extends SimpleControlProvider<AbstractChooserDialogView<?>, ToggleButton> {

        private final ChangeListener<Boolean> bookmarkedListener = (ov, oldV, newV) -> updateBookmarked(newV);

        private @Nullable BundleRegistry registry;

        @Override
        public void initialize(AbstractChooserDialogView<?> view) {
            super.initialize(view);
            var viewModel = view.getViewModel();
            var button = new ToggleButton(null, new FontIconView(StorageIcons.BOOKMARK));
            button.getStyleClass().addAll(StyleClasses.SQUARE, Styles.FLAT);
            button.disableProperty().bind(viewModel.bookmarkDisabledProperty());
            button.setOnAction(e -> {
                viewModel.onToggleBookmark();
                // the state follows the bookmarks only: a cancelled dialog leaves the button as it was
                button.setSelected(viewModel.isBookmarked());
            });
            setControl(button);
            this.registry = viewModel.getBundleRegistry();
            viewModel.bookmarkedProperty().addListener(bookmarkedListener);
            updateBookmarked(viewModel.isBookmarked());
        }

        @Override
        public void deinitialize(AbstractChooserDialogView<?> view) {
            super.deinitialize(view);
            AbstractChooserDialogViewModel<?> viewModel = view.getViewModel();
            viewModel.bookmarkedProperty().removeListener(bookmarkedListener);
            getControl().disableProperty().unbind();
        }

        private void updateBookmarked(boolean bookmarked) {
            var button = getControl();
            button.setSelected(bookmarked);
            var key = bookmarked ? StorageUiBundle.Registrars.REMOVE_BOOKMARK : StorageUiBundle.Registrars.ADD_BOOKMARK;
            button.setTooltip(new Tooltip(I18nUtils.getText(Objects.requireNonNull(registry), key)));
        }
    }

    private final FileStorageRegistry storageRegistry;

    /**
     * Creates the registrar.
     *
     * @param context the context of the shell, whose registry of the controls the controls are put into and whose
     *     registry of the storages tells whether the bookmark button is registered through its bookmark storage
     */
    public ChooserDialogControlRegistrar(StorageShellContext context) {
        super(context.getControlRegistry());
        this.storageRegistry = context.getFileStorageRegistry();
    }

    @Override
    public void register() {
        registerToolBar(LeadingToolBar.TOOL_BAR);
        registerToolBar(TrailingToolBar.TOOL_BAR);
        register(LeadingToolBar.DEFAULT_GROUP, SimpleGroupProvider::new);
        register(TrailingToolBar.DEFAULT_GROUP, SimpleGroupProvider::new);

        register(LeadingToolBar.DEFAULT_GROUP, 100, () -> new ButtonProvider(StorageIcons.BACK,
                StorageUiBundle.Registrars.BACK,
                viewModel -> viewModel.getHistory().backAvailableProperty().not(),
                AbstractChooserDialogViewModel::onBack));
        register(LeadingToolBar.DEFAULT_GROUP, 200, () -> new ButtonProvider(StorageIcons.FORWARD,
                StorageUiBundle.Registrars.FORWARD,
                viewModel -> viewModel.getHistory().forwardAvailableProperty().not(),
                AbstractChooserDialogViewModel::onForward));
        register(LeadingToolBar.DEFAULT_GROUP, 300, () -> new ButtonProvider(StorageIcons.UP,
                StorageUiBundle.Registrars.UP, null,
                AbstractChooserDialogViewModel::onNavigateUp));
        register(LeadingToolBar.DEFAULT_GROUP, 400, () -> new ButtonProvider(StorageIcons.REFRESH,
                StorageUiBundle.REFRESH, null,
                AbstractChooserDialogViewModel::onRefresh));

        // the button is registered only if there is a bookmark storage, which is found once, with the registry
        if (storageRegistry.getBookmarkStorage().isPresent()) {
            register(TrailingToolBar.DEFAULT_GROUP, 100, BookmarkButtonProvider::new);
        }
        register(TrailingToolBar.DEFAULT_GROUP, 200, () -> new ButtonProvider(DialogIcons.ADD_DIRECTORY,
                StorageUiBundle.Registrars.CREATE_FOLDER, null, AbstractChooserDialogViewModel::onNewDirectory));

        register(TrailingToolBar.DEFAULT_GROUP, 300,
                () -> new ModeButtonProvider(DialogIcons.GRID_VIEW, StorageUiBundle.Registrars.LIST, Mode.LIST));
        register(TrailingToolBar.DEFAULT_GROUP, 400,
                () -> new ModeButtonProvider(DialogIcons.LIST_VIEW, StorageUiBundle.Registrars.DETAILS, Mode.DETAILS));
    }

    private void registerToolBar(ToolBarSlot<AbstractChooserDialogView<?>> slot) {
        register(slot, () -> {
            var toolBar = new ToolBar();
            toolBar.getStyleClass().addAll(StyleClasses.NO_BORDER, StyleClasses.BLEND);
            return new SimpleControlProvider<>(toolBar);
        });
    }
}
