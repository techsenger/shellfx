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

package com.techsenger.shellfx.demo;

import atlantafx.base.theme.Styles;
import com.techsenger.fontjars.inter.Inter;
import com.techsenger.fontjars.jetbrainsmono.JetBrainsMono;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.i18n.Language;
import com.techsenger.shellfx.base.registrar.RegistrarManager;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.DefaultShellParams;
import com.techsenger.shellfx.core.DefaultShellView;
import com.techsenger.shellfx.core.DefaultShellViewModel;
import com.techsenger.shellfx.core.ShellConfig;
import com.techsenger.shellfx.core.ShellView;
import com.techsenger.shellfx.core.area.AreaView;
import com.techsenger.shellfx.core.config.ConfigData;
import com.techsenger.shellfx.core.config.DefaultConfigManager;
import com.techsenger.shellfx.core.window.AbstractWindowView;
import com.techsenger.shellfx.storage.ui.DefaultStorageShellContext;
import static com.techsenger.shellfx.demo.ApplicationType.BROWSER;
import static com.techsenger.shellfx.demo.ApplicationType.IDE;
import static com.techsenger.shellfx.demo.ApplicationType.MDI;
import static com.techsenger.shellfx.demo.ApplicationType.STYLES_ONLY;
import com.techsenger.shellfx.demo.i18n.DemoBundle;
import com.techsenger.shellfx.demo.registrars.DemoBundleRegistrar;
import com.techsenger.shellfx.demo.registrars.ShellControlRegistrar;
import com.techsenger.shellfx.demo.registrars.ShellSlotRegistrar;
import com.techsenger.shellfx.demo.settings.DemoSettings;
import com.techsenger.shellfx.demo.slots.ShellSlots;
import com.techsenger.shellfx.devtools.registrars.DevtoolsBundleRegistrar;
import com.techsenger.shellfx.dialogs.registrars.DialogsBundleRegistrar;
import com.techsenger.shellfx.icons.Fonts;
import com.techsenger.shellfx.icons.IconStylesheetFactory;
import com.techsenger.shellfx.layout.dockhost.DockHostConfig;
import com.techsenger.shellfx.layout.dockhost.ModelNodeBuilder;
import com.techsenger.shellfx.layout.registrars.LayoutBundleRegistrar;
import com.techsenger.shellfx.layout.tabhost.TabHostView;
import com.techsenger.shellfx.material.icon.FontIconView;
import com.techsenger.shellfx.material.registrars.MaterialBundleRegistrar;
import com.techsenger.shellfx.material.style.Density;
import com.techsenger.shellfx.material.style.Spacing;
import com.techsenger.shellfx.material.style.StyleClasses;
import com.techsenger.shellfx.material.style.StyleUtils;
import com.techsenger.shellfx.shared.registrars.SharedBundleRegistrar;
import com.techsenger.shellfx.storage.base.registries.DefaultFileStorageRegistry;
import com.techsenger.shellfx.storage.icons.StorageIconStylesheetFactory;
import com.techsenger.shellfx.storage.ui.registrars.ChooserDialogControlRegistrar;
import com.techsenger.shellfx.storage.ui.registrars.ChooserDialogSlotRegistrar;
import com.techsenger.shellfx.storage.ui.registrars.PlacesAreaControlRegistrar;
import com.techsenger.shellfx.storage.ui.registrars.PlacesAreaSlotRegistrar;
import com.techsenger.shellfx.storage.ui.registrars.StorageUiBundleRegistrar;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Pavel Castornii
 */
public class Demo extends Application {

    private static final Logger logger = LoggerFactory.getLogger(Demo.class);

    /**
     * Registers the bundled Inter and JetBrains Mono fonts, so it must be called before any of them is used. A font
     * that cannot be loaded is only logged, the demo then keeps the system fonts.
     */
    private static void loadFonts() {
        var urls = Stream.concat(
                Arrays.stream(Inter.values()).map(Inter::getUrl),
                Arrays.stream(JetBrainsMono.values()).map(JetBrainsMono::getUrl)).toList();
        for (var url : urls) {
            // only the registration matters, so the default size is asked for
            if (Font.loadFont(url.toExternalForm(), -1) == null) {
                logger.warn("Font {} could not be loaded", url);
            }
        }
    }

    private final Label appLabel = new Label();

    private final ObservableList<ApplicationType> apps = FXCollections.observableArrayList(ApplicationType.values());

    private final ListView<ApplicationType> appListView = new ListView<>(apps);

    private final Label languageLabel = new Label();

    private final ComboBox<Language> languageComboBox =
            new ComboBox<>(FXCollections.observableArrayList(Language.sort(List.of(Language.values()))));

    private final VBox root = new VBox(appLabel, appListView, languageLabel, languageComboBox);

    /**
     * The texts of the startup window; every shell has a registry of its own.
     */
    private final BundleRegistry startBundleRegistry;

    public Demo() {
        this.startBundleRegistry = new BundleRegistry();
        new DemoBundleRegistrar(startBundleRegistry).register();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) ->
            logger.error("Uncaught exception in {}", thread.getName(), throwable)
        );
        loadFonts();
        appListView.setCellFactory(lv -> {
            ListCell<ApplicationType> cell = new ListCell<>() {
                @Override
                protected void updateItem(ApplicationType item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : getAppTypeText(item));
                }
            };

            cell.setOnMouseClicked(event -> {
                if (!cell.isEmpty() && event.getClickCount() == 2) {
                    var shell = createShell(cell.getItem());
                    openInitialTab(shell, cell.getItem());
                }
            });
            return cell;
        });
        appListView.getStyleClass().add(Styles.DENSE);
        initLanguageComboBox();
        updateTexts();
        var settings = DemoSettings.createSettings();
        root.setStyle(StyleUtils.toStyle(settings.getAppearance().getRegularFont()));
        root.setSpacing(Spacing.getVertical());
        root.setPadding(new Insets(Spacing.getVertical(), Spacing.getHorizontal(),
                Spacing.getVertical(), Spacing.getHorizontal()));
        var scene = new Scene(root, 300, 280);
        primaryStage.setTitle("ShellFX");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void initLanguageComboBox() {
        languageComboBox.setMaxWidth(Double.MAX_VALUE);
        var language = Language.of(Locale.getDefault());
        languageComboBox.setValue(language);
        Locale.setDefault(language.getLocale());
        languageComboBox.valueProperty().addListener((ov, oldValue, newValue) -> {
            Locale.setDefault(newValue.getLocale());
            updateTexts();
        });
    }

    /**
     * Shows the texts of the startup window in the current locale.
     */
    private void updateTexts() {
        appLabel.setText(I18nUtils.getText(startBundleRegistry, DemoBundle.APPLICATION));
        languageLabel.setText(I18nUtils.getText(startBundleRegistry, DemoBundle.LANGUAGE));
        appListView.refresh();
    }

    private String getAppTypeText(ApplicationType appType) {
        return switch (appType) {
            case BROWSER -> I18nUtils.getText(startBundleRegistry, DemoBundle.BROWSER);
            case STYLES_ONLY -> I18nUtils.getText(startBundleRegistry, DemoBundle.STYLES_ONLY);
            case IDE, MDI -> appType.name();
        };
    }

    private ShellView<?> createShell(ApplicationType appType) {
        var storageRegistry = new DefaultFileStorageRegistry();
        var context = new DefaultStorageShellContext(DemoSettings.createSettings(),
                new DefaultConfigManager(new ConfigData()), getHostServices(), storageRegistry);
        // the texts must be registered before any component that shows them is created
        new RegistrarManager(List.of(
                new SharedBundleRegistrar(context.getBundleRegistry()),
                new LayoutBundleRegistrar(context.getBundleRegistry()),
                new MaterialBundleRegistrar(context.getBundleRegistry()),
                new DialogsBundleRegistrar(context.getBundleRegistry()),
                new StorageUiBundleRegistrar(context.getBundleRegistry()),
                new DevtoolsBundleRegistrar(context.getBundleRegistry()),
                new DemoBundleRegistrar(context.getBundleRegistry()))).registerAll();

        // setting the default icon font and registering the application stylesheets
        var defaultIconFont = Fonts.MATERIAL_DESIGN_ICONS;
        FontIconView.setDefaultIconFamily(defaultIconFont.getFamily());
        var stylesheetRegistry = context.getStylesheetRegistry();
        stylesheetRegistry.register(IconStylesheetFactory.forDefaultFont(defaultIconFont));
        stylesheetRegistry.register(IconStylesheetFactory.forAllModules());
        stylesheetRegistry.register(StorageIconStylesheetFactory.forAllModules());
        stylesheetRegistry.register(AbstractWindowView.createDefaultStylesheets());

        // creating shell component
        if (appType == ApplicationType.STYLES_ONLY) {
            // Important: To support different density styles, the window density must not be specified.
            context.getSettings().getAppearance().setDensity(Density.DEFAULT);
        }
        var shellConfig = context.getConfigManager().getOrCreateConfig(ShellConfig.class, ShellConfig::new);
        var shellParams = new DefaultShellParams(shellConfig, context);
        var shellViewModel = new DefaultShellViewModel<>(shellParams);
        var shellView = new DefaultShellView<>(shellViewModel, context, ShellSlots.MAIN_MENU) {
            @Override
            protected void build() {
                super.build();
                if (appType == ApplicationType.STYLES_ONLY) {
                    getTitlePane().getStyleClass().add(StyleClasses.DENSITY_S);
                }
            }
        };
        shellView.initialize();
        shellViewModel.setTitle(I18nUtils.getText(context.getBundleRegistry(), DemoBundle.SHELL_TITLE));

        // creating workspace
        var workspace = createWorkspace(appType, shellView);
        if (workspace != null) {
            shellView.getComposer().addWorkspace(workspace);
        }

        // adding menu; register() itself is a no-op for STYLES_ONLY, since no branch there matches it
        var registrarManager = new RegistrarManager(List.of(
                new ShellSlotRegistrar(shellView),
                new PlacesAreaSlotRegistrar(context.getSlotRegistry()),
                new ChooserDialogSlotRegistrar(context.getSlotRegistry()),
                new ShellControlRegistrar(appType, shellView, context),
                new PlacesAreaControlRegistrar(context),
                new ChooserDialogControlRegistrar(context)));
        registrarManager.registerAll();

        shellView.upgradeMenuBar();
        shellViewModel.setVisible(true);
        return shellView;
    }

    private AreaView<?> createWorkspace(ApplicationType appType, ShellView<?> shellView) {
        AreaView<?> workspace;
        var context = shellView.getContext();
        switch (appType) {
            case BROWSER -> {
                workspace = DemoComponentFactory.createSlantedTabHost(context.getBundleRegistry());
            }
            case IDE -> {
                var dockHostConfig = context.getConfigManager()
                        .getOrCreateConfig(DockHostConfig.class, DockHostConfig::new);
                var dockHost = DemoComponentFactory.createDockHost(context.getBundleRegistry(), dockHostConfig);
                workspace = dockHost;
                var leftTabDock = DemoComponentFactory.createLeftTabDock(shellView, dockHost);
                var rightTabDock = dockHost.getComposer().createTabDock();

                var modelRoot = ModelNodeBuilder.root(Orientation.HORIZONTAL, s -> s
                        .area(leftTabDock)
                        .mainArea(rightTabDock));
                dockHost.getComposer().applyModel(modelRoot);

            }
            case MDI -> {
                workspace = null;
            }
            case STYLES_ONLY -> {
                workspace = DemoComponentFactory.createSlantedTabHost(context.getBundleRegistry());
            }
            default -> throw new AssertionError();
        }
        return workspace;
    }

    private void openInitialTab(ShellView<?> shell, ApplicationType appType) {
        if (appType == ApplicationType.STYLES_ONLY) {
            var tabView = DemoComponentFactory.createStylesTab(shell);
            TabHostView<?> workspace = (TabHostView<?>) shell.getComposer().getWorkspace();
            workspace.getComposer().addTab(tabView);
            tabView.requestFocus();
        }
    }
}
