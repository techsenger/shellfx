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

package com.techsenger.shellfx.demo.area;

import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.i18n.TextKey;
import com.techsenger.shellfx.core.ShellView;
import com.techsenger.shellfx.core.area.AbstractAreaView;
import com.techsenger.shellfx.core.dialog.DialogPort;
import com.techsenger.shellfx.core.popup.OverlayScope;
import com.techsenger.shellfx.core.popup.PopupPort;
import com.techsenger.shellfx.core.window.WindowContainerView;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.demo.DemoComponentFactory;
import com.techsenger.shellfx.demo.dialog.DemoDialogParams;
import com.techsenger.shellfx.demo.i18n.DemoBundle;
import com.techsenger.shellfx.demo.popup.DemoPopupParams;
import com.techsenger.shellfx.layout.dockhost.DockHostPort;
import com.techsenger.shellfx.layout.dockhost.DockUserPermission;
import com.techsenger.shellfx.material.EdgeAnchors;
import com.techsenger.shellfx.material.style.Spacing;
import java.util.EnumMap;
import java.util.Map;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * The area with the demo dialogs and popups and the checkboxes of the items of the Extra menu. It is placed in a
 * container of popups, for example a tab; if the container also hosts windows, the area can open dialogs in it, too.
 *
 * @author Pavel Castornii
 */
public class DemoAreaView<VM extends DemoAreaViewModel<?>> extends AbstractAreaView<VM> {

    public class Composer extends AbstractAreaView<VM>.Composer implements DemoAreaComposer {

        private final DemoAreaView<VM> view = DemoAreaView.this;

        private ShellView<?> shell;

        private WindowContainerView<?> container;

        private DockHostPort dockHostPort;

        @Override
        public DialogPort openDemoDialog(OverlayScope scope, DemoDialogParams params) {
            var dialogView = DemoComponentFactory.createDemoDialog(shell.getContext().getStylesheetRegistry(), params);
            DialogPort port = dialogView.getViewModel();
            if (scope == OverlayScope.WINDOW) {
                shell.getComposer().addDialog(dialogView);
            } else {
                container.getComposer().addDialog(dialogView);
            }
            return port;
        }

        @Override
        public PopupPort openDemoPopup(OverlayScope scope) {
            var params = new DemoPopupParams(null, WindowType.NESTED, shell.getContext().getSettings(),
                    shell.getContext().getBundleRegistry());
            var popupView = DemoComponentFactory.createDemoPopup(shell.getContext().getStylesheetRegistry(), params);
            if (scope == OverlayScope.WINDOW) {
                shell.getComposer().addPopup(popupView, EdgeAnchors.topRight(20, 20));
            } else {
                container.getComposer().addPopup(popupView, EdgeAnchors.bottomRight(20, 20));
            }
            return popupView.getViewModel();
        }

        @Override
        public DockHostPort getDockHostPort() {
            return dockHostPort;
        }

        private void setContainer(ShellView<?> shell, WindowContainerView<?> container) {
            this.shell = shell;
            this.container = container;
        }

        private void setDockHostPort(DockHostPort dockHostPort) {
            this.dockHostPort = dockHostPort;
        }
    }

    private final CheckBox fooDisabledCheckBox = new CheckBox();

    private final CheckBox barIncludedCheckBox = new CheckBox();

    private final CheckBox barDisabledCheckBox = new CheckBox();

    private final Button shellDialogButton = new Button();

    private final Button tabDialogButton = new Button();

    private final HBox dialogHBox = new HBox(shellDialogButton, tabDialogButton);

    private final Button shellPopupButton = new Button();

    private final Button tabPopupButton = new Button();

    private final HBox popupHBox = new HBox(shellPopupButton, tabPopupButton);

    private final Label extraMenuLabel = new Label();

    private final Label dialogsLabel = new Label();

    private final Label popupsLabel = new Label();

    private final VBox vBox = new VBox(extraMenuLabel, fooDisabledCheckBox, barIncludedCheckBox,
            barDisabledCheckBox, dialogsLabel, dialogHBox, popupsLabel, popupHBox);

    private final StackPane stackPane = new StackPane(vBox);

    private final ScrollPane scrollPane = new ScrollPane(stackPane);

    private final Separator userPermissionsSeparator = new Separator();

    private final Label userPermissionsLabel = new Label();

    private final GridPane userPermissionsGridPane = new GridPane();

    private final Map<DockUserPermission, CheckBox> checkBoxesByPermission = new EnumMap<>(DockUserPermission.class);

    /**
     * Creates a view.
     *
     * @param viewModel the view model
     * @param shell the shell the dialogs and popups of the window scope are opened in
     * @param container the container the dialogs and popups of the tab scope are opened in
     * @param dockHostPort the dock host the area is placed in, whose user permissions the area can change
     */
    public DemoAreaView(VM viewModel, ShellView<?> shell, WindowContainerView<?> container,
            DockHostPort dockHostPort) {
        super(viewModel);
        getComposer().setContainer(shell, container);
        getComposer().setDockHostPort(dockHostPort);
    }

    @Override
    public void requestFocus() {

    }

    @Override
    public Region getNode() {
        return scrollPane;
    }

    @Override
    public Composer getComposer() {
        return (Composer) super.getComposer();
    }

    @Override
    protected Composer createComposer() {
        return new DemoAreaView.Composer();
    }

    @Override
    protected void build() {
        super.build();
        var registry = getViewModel().getBundleRegistry();
        extraMenuLabel.setText(I18nUtils.getText(registry, DemoBundle.Area.EXTRA_MENU));
        fooDisabledCheckBox.setText(I18nUtils.getText(registry, DemoBundle.Area.FOO_DISABLED));
        barIncludedCheckBox.setText(I18nUtils.getText(registry, DemoBundle.Area.BAR_INCLUDED));
        barDisabledCheckBox.setText(I18nUtils.getText(registry, DemoBundle.Area.BAR_DISABLED));
        dialogsLabel.setText(I18nUtils.getText(registry, DemoBundle.Area.NESTED_DIALOGS));
        shellDialogButton.setText(I18nUtils.getText(registry, DemoBundle.Area.SHELL));
        tabDialogButton.setText(I18nUtils.getText(registry, DemoBundle.Area.TAB));
        popupsLabel.setText(I18nUtils.getText(registry, DemoBundle.Area.NESTED_POPUPS));
        shellPopupButton.setText(I18nUtils.getText(registry, DemoBundle.Area.SHELL));
        tabPopupButton.setText(I18nUtils.getText(registry, DemoBundle.Area.TAB));
        userPermissionsLabel.setText(I18nUtils.getText(registry, DemoBundle.Area.USER_PERMISSIONS));
        StackPane.setAlignment(vBox, Pos.CENTER);
        // the content stays centered while it fits and is scrolled when it does not
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        stackPane.setPadding(new Insets(Spacing.getVertical(), 0, Spacing.getVertical(), 0));
        setupButton(shellDialogButton);
        setupButton(tabDialogButton);
        this.tabDialogButton.setVisible(getComposer().container instanceof WindowContainerView<?>);
        this.tabDialogButton.setManaged(getComposer().container instanceof WindowContainerView<?>);
        setupButton(shellPopupButton);
        setupButton(tabPopupButton);
        vBox.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        vBox.setSpacing(Spacing.getVertical());
        dialogHBox.setSpacing(Spacing.getHorizontal());
        popupHBox.setSpacing(Spacing.getHorizontal());
        // two permissions in a row, so the block is not wider than the others
        userPermissionsGridPane.setHgap(Spacing.getHorizontal());
        userPermissionsGridPane.setVgap(Spacing.getVertical());
        for (var permission : DockUserPermission.values()) {
            var checkBox = new CheckBox(I18nUtils.getText(registry, getTextKey(permission)));
            checkBoxesByPermission.put(permission, checkBox);
            var index = permission.ordinal();
            userPermissionsGridPane.add(checkBox, index % 2, index / 2);
        }
        vBox.getChildren().addAll(userPermissionsSeparator, userPermissionsLabel, userPermissionsGridPane);
    }

    @Override
    protected void bind() {
        super.bind();
        var viewModel = getViewModel();
        this.fooDisabledCheckBox.selectedProperty().bindBidirectional(viewModel.fooDisabledProperty());
        this.barIncludedCheckBox.selectedProperty().bindBidirectional(viewModel.barIncludedProperty());
        this.barDisabledCheckBox.selectedProperty().bindBidirectional(viewModel.barDisabledProperty());
        viewModel.getGrantedByPermission().forEach((permission, granted) ->
                checkBoxesByPermission.get(permission).selectedProperty().bindBidirectional(granted));
    }

    @Override
    protected void addHandlers() {
        super.addHandlers();
        // in order for the shell to determine the focused component, you need to manually set focus on the container
        // when the user clicks on it with the mouse. When a Pane inside a Tab requests focus, it receives it, but
        // immediately loses it because TabPane captures the focus, so the focus is requested on the next pulse.
        stackPane.setOnMouseClicked(e -> Platform.runLater(() -> stackPane.requestFocus()));
        this.shellDialogButton.setOnAction(e -> getViewModel().onDialogOpen(OverlayScope.WINDOW));
        this.tabDialogButton.setOnAction(e -> getViewModel().onDialogOpen(OverlayScope.TAB));
        this.shellPopupButton.setOnAction(e -> getViewModel().onPopupOpen(OverlayScope.WINDOW));
        this.tabPopupButton.setOnAction(e -> getViewModel().onPopupOpen(OverlayScope.TAB));
    }

    private TextKey getTextKey(DockUserPermission permission) {
        return switch (permission) {
            case CREATE -> DemoBundle.Area.CREATE;
            case MOVE -> DemoBundle.Area.MOVE;
            case MINIMIZE -> DemoBundle.Area.MINIMIZE;
        };
    }

    private void setupButton(Button button) {
        HBox.setHgrow(button, Priority.ALWAYS);
        button.setMaxWidth(Double.MAX_VALUE);
    }
}
