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

package com.techsenger.shellfx.demo.styles;

import atlantafx.base.theme.Styles;
import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.icon.FontIcon;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.demo.i18n.DemoBundle;
import com.techsenger.shellfx.devtools.style.DevToolsIcons;
import com.techsenger.shellfx.material.icon.FontIconView;
import com.techsenger.shellfx.material.style.Spacing;
import com.techsenger.shellfx.material.style.StyleClasses;
import com.techsenger.shellfx.material.tabpane.SlantedTabPanePro;
import com.techsenger.shellfx.shared.style.SharedIcons;
import com.techsenger.shellfx.storage.ui.style.StorageIcons;
import com.techsenger.tabpanepro.core.TabPanePro;
import java.util.List;
import java.util.stream.IntStream;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Separator;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToolBar;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.TreeView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;

/**
 *
 * @author Pavel Castornii
 */
final class NodeFactory {

    private static final double DATA_NODE_MAX_HEIGHT = 250;

    static Label createSection(String title) {
        var label = NodeFactory.createLabel(title, null);
        label.getStyleClass().add("section");
        return label;
    }

    static Button createIconButton(String styleClass) {
        var b = new Button(null, new FontIconView(StorageIcons.DIRECTORY));
        b.getStyleClass().add(StyleClasses.SQUARE);
        if (styleClass != null) {
            b.getStyleClass().add(styleClass);
        }
        return b;
    }

    static Button createTextButton(String text, String styleClass) {
        var b = new Button(text);
        if (styleClass != null) {
            b.getStyleClass().add(styleClass);
        }
        return b;
    }

    static ToolBar createToolBar(BundleRegistry registry, String buttonStyleClass) {
        var toolbar = new ToolBar();
        toolbar.getStyleClass().add(buttonStyleClass);
        toolbar.getItems().addAll(
                createButton(SharedIcons.HIGHLIGHT, buttonStyleClass),
                new Separator(Orientation.VERTICAL),
                createButton(DevToolsIcons.REFRESH, buttonStyleClass),
                createButton("Test pqjy", buttonStyleClass),
                createToggleButton(DevToolsIcons.TOOLS, buttonStyleClass),
                createMenuButton(registry, DevToolsIcons.VIEW, buttonStyleClass),
                new Separator(Orientation.VERTICAL),
                sized(createTextField(I18nUtils.getText(registry, DemoBundle.Styles.SEARCH)), buttonStyleClass),
                sized(createComboBox(List.of(I18nUtils.getText(registry, DemoBundle.Styles.ONE),
                        I18nUtils.getText(registry, DemoBundle.Styles.TWO),
                        I18nUtils.getText(registry, DemoBundle.Styles.THREE))),
                        buttonStyleClass));

        return toolbar;
    }

    /**
     * Creates a row of three tab panes in the sizes L, M and S, each with a tab with an icon and a text, a tab with
     * only a text and a tab with only an icon.
     */
    static HBox createTabPaneRow(BundleRegistry registry, boolean slanted) {
        var row = new HBox(Spacing.getHorizontal());
        for (var sizeClass : List.of(StyleClasses.SIZE_L, StyleClasses.SIZE_M, StyleClasses.SIZE_S)) {
            var tabPane = slanted ? new SlantedTabPanePro() : new TabPanePro();
            tabPane.getStyleClass().addAll(sizeClass, Styles.BORDERED);
            var iconAndTextTab = new Tab(I18nUtils.getText(registry, DemoBundle.Styles.FILES),
                    new StackPane(new Label(I18nUtils.getText(registry, DemoBundle.Styles.ICON_AND_TEXT))));
            iconAndTextTab.setGraphic(new FontIconView(DemoIcons.ROCKET));
            var iconTab = new Tab();
            iconTab.setContent(new StackPane(new Label(I18nUtils.getText(registry, DemoBundle.Styles.ICON))));
            iconTab.setGraphic(new FontIconView(DevToolsIcons.TOOLS));
            tabPane.getTabs().addAll(iconAndTextTab, new Tab(I18nUtils.getText(registry, DemoBundle.Styles.TEXT),
                    new StackPane(new Label(I18nUtils.getText(registry, DemoBundle.Styles.TEXT)))), iconTab);
            HBox.setHgrow(tabPane, Priority.ALWAYS);
            tabPane.setMaxWidth(Double.MAX_VALUE);
            tabPane.setMinHeight(DATA_NODE_MAX_HEIGHT);
            row.getChildren().add(tabPane);
        }
        return row;
    }

    static Label createLabel(String text, String styleClass) {
        Label lbl = new Label(text);
        if (styleClass != null) {
            lbl.getStyleClass().add(styleClass);
        }
        lbl.setMinWidth(Label.USE_PREF_SIZE);
        return lbl;
    }

    static TextField createTextField(String text) {
        TextField tf = new TextField(text);
        tf.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(tf, Priority.ALWAYS);
        return tf;
    }

    static ComboBox<String> createComboBox(List<String> values) {
        var c = new ComboBox<>(FXCollections.observableArrayList(values));
        c.setMaxWidth(Double.MAX_VALUE);
        c.getSelectionModel().select(0);
        return c;
    }

    static TextArea createTextArea(String text) {
        TextArea bio = new TextArea(text);
        bio.setWrapText(true);
        bio.setPrefRowCount(5);
        bio.setMaxWidth(Double.MAX_VALUE);
        return bio;
    }

    static ListView<Person> createListView(List<Person> persons) {
        ListView<Person> listView = new ListView<>(FXCollections.observableArrayList(persons));
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Person person, boolean empty) {
                super.updateItem(person, empty);
                if (empty || person == null) {
                    setText(null);
                } else {
                    setText(person.getFirstName() + " " + person.getLastName()
                        + " — " + person.getGender() + ", " + person.getCountry());
                }
            }
        });
        listView.setMaxHeight(DATA_NODE_MAX_HEIGHT);
        listView.getSelectionModel().select(0);
        return listView;
    }

    static TreeView<Person> createTreeView(BundleRegistry registry, List<Person> persons) {
        TreeView<Person> treeView = new TreeView<>(createTreeRoot(registry, persons));
        treeView.setShowRoot(false);
        treeView.setCellFactory(tv -> new TreeCell<>() {
            @Override
            protected void updateItem(Person person, boolean empty) {
                super.updateItem(person, empty);
                if (empty || person == null) {
                    setText(null);
                } else if (person.getLastName().isEmpty()) {
                    // group header
                    setText(person.getFirstName());
                } else {
                    setText(person.getFirstName() + " " + person.getLastName()
                        + " — " + person.getGender() + ", " + person.getCountry());
                }
            }
        });
        treeView.setMaxHeight(DATA_NODE_MAX_HEIGHT);
        treeView.getSelectionModel().select(0);
        return treeView;
    }

    static TableView<Person> createTable(BundleRegistry registry, List<Person> persons) {
        TableView<Person> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TableColumn<Person, String> colFirst = new TableColumn<>(I18nUtils.getText(registry,
                DemoBundle.Styles.FIRST_NAME));
        colFirst.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFirstName()));

        TableColumn<Person, String> colLast = new TableColumn<>(I18nUtils.getText(registry,
                DemoBundle.Styles.LAST_NAME));
        colLast.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLastName()));

        TableColumn<Person, String> colGender = new TableColumn<>(I18nUtils.getText(registry,
                DemoBundle.Styles.GENDER));
        colGender.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getGender()));

        table.getColumns().addAll(colFirst, colLast, colGender);
        table.setItems(FXCollections.observableArrayList(persons));

        // Select first row so the form looks populated
        table.getSelectionModel().selectFirst();
        table.setMaxHeight(DATA_NODE_MAX_HEIGHT);
        table.getSelectionModel().select(0);
        return table;
    }

    static TreeTableView<Person> createTreeTable(BundleRegistry registry, List<Person> persons) {
        var firstNameCol = new TreeTableColumn<Person, String>(
                I18nUtils.getText(registry, DemoBundle.Styles.FIRST_NAME));
        firstNameCol.setCellValueFactory(p ->
            new SimpleStringProperty(p.getValue().getValue().getFirstName()));

        var lastNameCol = new TreeTableColumn<Person, String>(
                I18nUtils.getText(registry, DemoBundle.Styles.LAST_NAME));
        lastNameCol.setCellValueFactory(p ->
            new SimpleStringProperty(p.getValue().getValue().getLastName()));

        var genderCol = new TreeTableColumn<Person, String>(
                I18nUtils.getText(registry, DemoBundle.Styles.GENDER));
        genderCol.setCellValueFactory(p ->
            new SimpleStringProperty(p.getValue().getValue().getGender()));

        var root = createTreeRoot(registry, persons);
        var treeTable = new TreeTableView<>(root);
        treeTable.setShowRoot(false);
        treeTable.getColumns().addAll(firstNameCol, lastNameCol, genderCol);

        treeTable.setColumnResizePolicy(TreeTableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        treeTable.setMaxHeight(DATA_NODE_MAX_HEIGHT);
        treeTable.getSelectionModel().select(0);
        return treeTable;
    }

    private static TreeItem<Person> createTreeRoot(BundleRegistry registry, List<Person> persons) {
        var root = new TreeItem<Person>();

        var titles = List.of(I18nUtils.getText(registry, DemoBundle.Styles.DEVELOPER),
                I18nUtils.getText(registry, DemoBundle.Styles.DESIGNER),
                I18nUtils.getText(registry, DemoBundle.Styles.MANAGER),
                I18nUtils.getText(registry, DemoBundle.Styles.ANALYST));
        int[] splits = {3, 3, 3, 1};
        int index = 0;
        for (int i = 0; i < titles.size(); i++) {
            var group = new TreeItem<>(new Person(titles.get(i), "", "", ""));
            for (int j = 0; j < splits[i]; j++) {
                group.getChildren().add(new TreeItem<>(persons.get(index++)));
            }
            group.setExpanded(true);
            root.getChildren().add(group);
        }
        return root;
    }

    private static <T extends Node> T sized(T node, @Nullable String sizeStyleClass) {
        if (sizeStyleClass != null) {
            node.getStyleClass().add(sizeStyleClass);
        }
        return node;
    }

    private static Button createButton(FontIcon<?> icon, String styleClass) {
        var button = new Button(null, new FontIconView(icon));
        button.getStyleClass().addAll(StyleClasses.SQUARE, Styles.FLAT);
        if (styleClass != null) {
            button.getStyleClass().add(styleClass);
        }
        return button;
    }

    private static Button createButton(String text, @Nullable String styleClass) {
        var button = new Button(text);
        button.getStyleClass().addAll(Styles.FLAT);
        if (styleClass != null) {
            button.getStyleClass().add(styleClass);
        }
        return button;
    }

    private static ToggleButton createToggleButton(FontIcon<?> icon, String styleClass) {
        var button = new ToggleButton(null, new FontIconView(icon));
        button.getStyleClass().addAll(StyleClasses.SQUARE, Styles.FLAT);
        if (styleClass != null) {
            button.getStyleClass().add(styleClass);
        }
        return button;
    }

    private static ToggleButton createToggleButton(String text, @Nullable String styleClass) {
        var button = new ToggleButton(text);
        button.getStyleClass().addAll(Styles.FLAT);
        if (styleClass != null) {
            button.getStyleClass().add(styleClass);
        }
        return button;
    }

    private static MenuButton createMenuButton(BundleRegistry registry, FontIcon<?> icon, String styleClass) {
        var button = new MenuButton(null, new FontIconView(icon));
        button.getStyleClass().add(Styles.FLAT);
        if (styleClass != null) {
            button.getStyleClass().add(styleClass);
        }
        var itemText = I18nUtils.getText(registry, DemoBundle.Styles.ITEM);
        var items = IntStream.range(0, 5).mapToObj(i -> new MenuItem(String.format(itemText, i))).toList();
        button.getItems().addAll(items);
        return button;
    }

    private static MenuButton createMenuButton(BundleRegistry registry, String text, @Nullable String styleClass) {
        var button = new MenuButton(text);
        button.getStyleClass().addAll(Styles.FLAT);
        if (styleClass != null) {
            button.getStyleClass().add(styleClass);
        }
        var itemText = I18nUtils.getText(registry, DemoBundle.Styles.ITEM);
        var items = IntStream.range(0, 5).mapToObj(i -> new MenuItem(String.format(itemText, i))).toList();
        button.getItems().addAll(items);
        return button;
    }

    private NodeFactory() {
        // empty
    }
}
