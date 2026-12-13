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

package com.techsenger.shellfx.devtools.event;

import atlantafx.base.theme.Styles;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.devtools.i18n.DevtoolsBundle;
import com.techsenger.shellfx.devtools.shared.ToolBarView;
import com.techsenger.shellfx.devtools.style.DevToolsIcons;
import com.techsenger.shellfx.material.icon.FontIconView;
import com.techsenger.shellfx.material.style.StyleClasses;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javafx.geometry.Orientation;
import javafx.scene.control.Button;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Separator;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;

/**
 *
 * @author Pavel Castornii
 */
public class EventToolBarView<VM extends EventToolBarViewModel<?>> extends ToolBarView<VM> {

    private final FontIconView recordIconView = new FontIconView(DevToolsIcons.RECORD_START);

    private final ToggleButton recordButton = new ToggleButton(null, recordIconView);

    private final Button clearButton = new Button(null, new FontIconView(DevToolsIcons.CLEAR));

    private final ToggleButton filterButton = new ToggleButton(null, new FontIconView(DevToolsIcons.FILTER));

    private final ToggleButton selectedOnlyButton =
            new ToggleButton(null, new FontIconView(DevToolsIcons.SELECTED_ONLY));

    private final MenuButton eventTypesButton = new MenuButton();

    private final Label statisticsLabel = new Label();

    private final Label statisticsDataLabel = new Label();

    public EventToolBarView(VM viewModel) {
        super(viewModel);
    }

    @Override
    protected void build() {
        super.build();
        var registry = getViewModel().getBundleRegistry();
        eventTypesButton.setText(I18nUtils.getText(registry, DevtoolsBundle.Event.TYPES));
        statisticsLabel.setText(I18nUtils.getText(registry, DevtoolsBundle.Event.STATISTICS) + ": ");
        this.recordButton.getStyleClass().addAll(StyleClasses.SQUARE, Styles.FLAT, StyleClasses.SIZE_S);
        this.recordButton.setTooltip(new Tooltip(I18nUtils.getText(registry, DevtoolsBundle.Event.START_STOP)));
        this.clearButton.getStyleClass().addAll(StyleClasses.SQUARE, Styles.FLAT, StyleClasses.SIZE_S);
        this.clearButton.setTooltip(new Tooltip(I18nUtils.getText(registry, DevtoolsBundle.Event.CLEAR)));
        this.filterButton.getStyleClass().addAll(StyleClasses.SQUARE, Styles.FLAT, StyleClasses.SIZE_S);
        this.filterButton.setTooltip(new Tooltip(I18nUtils.getText(registry, DevtoolsBundle.Event.TOGGLE_FILTER)));
        this.selectedOnlyButton.getStyleClass().addAll(StyleClasses.SQUARE, Styles.FLAT, StyleClasses.SIZE_S);
        var tooltip = new Tooltip(I18nUtils.getText(registry, DevtoolsBundle.Event.SELECTED_NODE_ONLY));
        this.selectedOnlyButton.setTooltip(tooltip);

        eventTypesButton.getStyleClass().addAll(Styles.FLAT, StyleClasses.SIZE_S);
        List<MenuItem> items = new ArrayList<>();
        getViewModel().getSelectionsByEventType().entrySet().forEach(e -> {
            var menuItem = new CheckMenuItem(e.getKey().getSimpleName());
            menuItem.selectedProperty().bindBidirectional(e.getValue());
            items.add(menuItem);
        });
        items.sort(Comparator.comparing(MenuItem::getText));
        this.eventTypesButton.getItems().addAll(items);

        var selectAllTypesItem = new MenuItem(I18nUtils.getText(registry, DevtoolsBundle.Event.SELECT_ALL));
        selectAllTypesItem.setOnAction(e -> getViewModel().selectAllEventTypes());
        var deselectAllTypesItem = new MenuItem(I18nUtils.getText(registry, DevtoolsBundle.Event.DESELECT_ALL));
        deselectAllTypesItem.setOnAction(e -> getViewModel().deselectAllEventTypes());
        eventTypesButton.getItems().addAll(new SeparatorMenuItem(), selectAllTypesItem, deselectAllTypesItem);

        statisticsLabel.setMinWidth(Label.USE_PREF_SIZE);
        statisticsDataLabel.setStyle("-fx-min-width: 6em");
        statisticsDataLabel.setTooltip(new Tooltip(I18nUtils.getText(registry, DevtoolsBundle.Event.MATCHED_TOTAL)));
        getNode().getItems().clear();
        getNode().getItems().addAll(recordButton, clearButton, new Separator(Orientation.VERTICAL),
            filterButton, selectedOnlyButton, getFindComboBoxWrapper(), getMatchCaseButton(),
            eventTypesButton, new Separator(Orientation.VERTICAL), statisticsLabel, statisticsDataLabel);
    }

    @Override
    protected void bind() {
        super.bind();
        statisticsDataLabel.textProperty().bind(getViewModel().statisticsProperty());
        recordButton.selectedProperty().bindBidirectional(getViewModel().recordSelectedWrapper());
        filterButton.selectedProperty().bindBidirectional(getViewModel().filterSelectedWrapper());
        selectedOnlyButton.selectedProperty().bindBidirectional(getViewModel().selectedNodeOnlyWrapper());
    }

    @Override
    protected void addListeners() {
        super.addListeners();
        recordButton.selectedProperty().addListener((ov, oldV, newV) -> {
            if (newV) {
                recordIconView.setIcon(DevToolsIcons.RECORD_STOP);
            } else {
                recordIconView.setIcon(DevToolsIcons.RECORD_START);
            }
        });
    }

    @Override
    protected void addHandlers() {
        super.addHandlers();
        clearButton.setOnAction(e -> getViewModel().onClear());
    }
}
