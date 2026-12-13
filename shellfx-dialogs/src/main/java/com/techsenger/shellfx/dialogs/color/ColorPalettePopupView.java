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

package com.techsenger.shellfx.dialogs.color;

import atlantafx.base.theme.Styles;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.core.popup.AbstractPopupView;
import com.techsenger.shellfx.core.registries.StylesheetRegistry;
import com.techsenger.shellfx.core.window.AbstractWindowView;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.dialogs.DialogsComponentFactory;
import com.techsenger.shellfx.dialogs.i18n.DialogsBundle;
import com.techsenger.shellfx.material.color.ColorTile;
import com.techsenger.shellfx.material.color.PaletteColor;
import com.techsenger.shellfx.material.style.Spacing;
import com.techsenger.toolkit.fx.utils.NodeUtils;
import com.techsenger.toolkit.fx.value.ValueUtils;
import java.util.List;
import java.util.Objects;
import javafx.beans.Observable;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Separator;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import javafx.stage.Window;

/**
 * The popup with one palette in two groups: the colors of the user on top, the last of them followed by the button
 * that adds a new one, and the default colors below. The color the user picks becomes the color of the popup.
 *
 * @param <VM> the view model type
 * @author Pavel Castornii
 */
public class ColorPalettePopupView<VM extends ColorPalettePopupViewModel<?>> extends AbstractPopupView<VM> {

    private static final int COLUMN_COUNT = 12;

    private static final double GAP = 2;

    private static TilePane createTilePane() {
        var pane = new TilePane(GAP, GAP);
        pane.setPrefColumns(COLUMN_COUNT);
        pane.getStyleClass().add("tile-group");
        return pane;
    }

    public class Composer extends AbstractWindowView<VM>.Composer implements ColorPalettePopupComposer {

        @Override
        public ColorChooserDialogPort openColorChooserDialog(ColorChooserDialogParams params) {
            var dialogView = createColorChooserDialog(params);
            if (dialogView.getViewModel().getWindowType() == WindowType.NESTED) {
                Objects.requireNonNull(getParent(), "A nested popup is added to a container first").getComposer()
                        .addDialog(dialogView);
            } else {
                // the dialog belongs to the window of the popup owner, as the popup itself hides while it is shown
                var owner = Objects.requireNonNull(getOwner(), "A top-level popup needs an owner");
                dialogView.getWindow().initOwner(owner);
            }
            return dialogView.getViewModel();
        }

        protected ColorChooserDialogView<?> createColorChooserDialog(ColorChooserDialogParams params) {
            return DialogsComponentFactory.createColorChooserDialog(getStylesheetRegistry(), params);
        }
    }

    private final TilePane userPane = createTilePane();

    private final TilePane defaultPane = createTilePane();

    private final Button addButton = new Button("+");

    private final Button moreButton = new Button();

    private final VBox content = new VBox(userPane, new Separator(), defaultPane, moreButton);

    /**
     * Creates a nested popup.
     *
     * @param viewModel the view model of the popup
     * @param stylesheetRegistry the registry of the stylesheets
     */
    public ColorPalettePopupView(VM viewModel, StylesheetRegistry stylesheetRegistry) {
        super(viewModel, stylesheetRegistry, (Popup) null);
    }

    /**
     * Creates a top-level popup.
     *
     * @param viewModel the view model of the popup
     * @param stylesheetRegistry the registry of the stylesheets
     * @param owner the window the popup is shown on
     */
    public ColorPalettePopupView(VM viewModel, StylesheetRegistry stylesheetRegistry, Window owner) {
        super(viewModel, stylesheetRegistry, owner);
    }

    @Override
    public Composer getComposer() {
        return (Composer) super.getComposer();
    }

    @Override
    public void requestFocus() {
        NodeUtils.requestFocus(content);
    }

    @Override
    protected Composer createComposer() {
        return new ColorPalettePopupView.Composer();
    }

    @Override
    protected void build() {
        super.build();
        var registry = getViewModel().getBundleRegistry();
        moreButton.setText(I18nUtils.getText(registry, DialogsBundle.Color.MORE));
        var css = ColorPalettePopupView.class.getResource("color-palette-popup.css").toExternalForm();
        content.getStylesheets().add(css);
        content.getStyleClass().add("color-palette-pane");
        content.setSpacing(Spacing.getVertical());
        content.setPadding(new Insets(Spacing.getVertical(), Spacing.getHorizontal(), Spacing.getVertical(),
                Spacing.getHorizontal()));
        addButton.getStyleClass().addAll(Styles.FLAT, "add-button");
        addButton.setFocusTraversable(false);
        moreButton.getStyleClass().add(Styles.FLAT);
        moreButton.setMaxWidth(Double.MAX_VALUE);
        moreButton.setFocusTraversable(false);
        for (var color : getViewModel().getDefaultColors()) {
            defaultPane.getChildren().add(createTile(color));
        }
        updateUserColors();
        getContentBox().getChildren().add(content);
    }

    @Override
    protected void addListeners() {
        super.addListeners();
        var viewModel = getViewModel();
        viewModel.getUserColors().addListener((Observable observable) -> updateUserColors());
        ValueUtils.callAndAddListener(viewModel.colorProperty(), (ov, oldV, newV) -> updateSelection());
    }

    @Override
    protected void addHandlers() {
        super.addHandlers();
        var viewModel = getViewModel();
        addButton.setOnAction((e) -> viewModel.onAddRequested());
        moreButton.setOnAction((e) -> viewModel.onMoreRequested());
    }

    private ColorTile createTile(PaletteColor color) {
        var tile = new ColorTile();
        tile.setColor(color);
        tile.setOnMouseClicked((e) -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                getViewModel().onColorSelected(color);
            }
        });
        return tile;
    }

    private ColorTile createUserTile(PaletteColor color) {
        var tile = createTile(color);
        var registry = getViewModel().getBundleRegistry();
        var editItem = new MenuItem(I18nUtils.getText(registry, DialogsBundle.Color.EDIT));
        editItem.setOnAction((e) -> getViewModel().onEditRequested(color));
        var removeItem = new MenuItem(I18nUtils.getText(registry, DialogsBundle.Color.REMOVE));
        removeItem.setOnAction((e) -> getViewModel().onRemoveRequested(color));
        var menu = new ContextMenu(editItem, removeItem);
        tile.setOnContextMenuRequested((e) -> {
            menu.show(tile, e.getScreenX(), e.getScreenY());
            e.consume();
        });
        return tile;
    }

    private void updateUserColors() {
        userPane.getChildren().clear();
        for (var color : getViewModel().getUserColors()) {
            userPane.getChildren().add(createUserTile(color));
        }
        userPane.getChildren().add(addButton);
        updateSelection();
    }

    private void updateSelection() {
        var color = getViewModel().getColor();
        for (var pane : List.of(userPane, defaultPane)) {
            for (var node : pane.getChildren()) {
                if (node instanceof ColorTile tile) {
                    tile.setSelected(Objects.equals(tile.getColor(), color));
                }
            }
        }
    }
}
