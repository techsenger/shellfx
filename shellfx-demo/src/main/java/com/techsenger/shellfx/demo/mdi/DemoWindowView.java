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

package com.techsenger.shellfx.demo.mdi;

import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.registries.StylesheetRegistry;
import com.techsenger.shellfx.core.window.AbstractFrameWindowView;
import com.techsenger.shellfx.demo.i18n.DemoBundle;
import com.techsenger.shellfx.material.style.Spacing;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.Chart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.ScatterChart;
import javafx.scene.chart.StackedAreaChart;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 *
 * @author Pavel Castornii
 */
public class DemoWindowView<VM extends DemoWindowViewModel<?>> extends AbstractFrameWindowView<VM> {

    private static Chart buildPieChart(BundleRegistry registry) {
        var data = FXCollections.observableArrayList(
                new PieChart.Data("Java", 40),
                new PieChart.Data("Python", 30),
                new PieChart.Data("C++", 20),
                new PieChart.Data(I18nUtils.getText(registry, DemoBundle.Mdi.OTHER), 10));
        var chart = new PieChart(data);
        chart.setTitle(I18nUtils.getText(registry, DemoBundle.Mdi.LANGUAGES));
        return chart;
    }

    private static Chart buildBarChart(BundleRegistry registry) {
        var xAxis = new CategoryAxis();
        var yAxis = new NumberAxis();
        var chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle(I18nUtils.getText(registry, DemoBundle.Mdi.SALES));
        var series = new XYChart.Series<String, Number>();
        series.setName("2024");
        series.getData().addAll(
                new XYChart.Data<>("Q1", 120),
                new XYChart.Data<>("Q2", 200),
                new XYChart.Data<>("Q3", 150),
                new XYChart.Data<>("Q4", 180));
        chart.getData().add(series);
        return chart;
    }

    private static Chart buildStackedBarChart(BundleRegistry registry) {
        var xAxis = new CategoryAxis();
        var yAxis = new NumberAxis();
        var chart = new StackedBarChart<>(xAxis, yAxis);
        chart.setTitle(I18nUtils.getText(registry, DemoBundle.Mdi.STACKED_SALES));
        var s1 = new XYChart.Series<String, Number>();
        s1.setName(String.format(I18nUtils.getText(registry, DemoBundle.Mdi.PRODUCT), "A"));
        s1.getData().addAll(
                new XYChart.Data<>("Q1", 80),
                new XYChart.Data<>("Q2", 120),
                new XYChart.Data<>("Q3", 90),
                new XYChart.Data<>("Q4", 110));
        var s2 = new XYChart.Series<String, Number>();
        s2.setName(String.format(I18nUtils.getText(registry, DemoBundle.Mdi.PRODUCT), "B"));
        s2.getData().addAll(
                new XYChart.Data<>("Q1", 40),
                new XYChart.Data<>("Q2", 80),
                new XYChart.Data<>("Q3", 60),
                new XYChart.Data<>("Q4", 70));
        chart.getData().addAll(s1, s2);
        return chart;
    }

    private static Chart buildLineChart(BundleRegistry registry) {
        var xAxis = new NumberAxis();
        var yAxis = new NumberAxis();
        var chart = new LineChart<>(xAxis, yAxis);
        chart.setTitle(I18nUtils.getText(registry, DemoBundle.Mdi.TEMPERATURE));
        var series = new XYChart.Series<Number, Number>();
        series.setName("2024");
        series.getData().addAll(
                new XYChart.Data<>(1, 5),
                new XYChart.Data<>(2, 8),
                new XYChart.Data<>(3, 15),
                new XYChart.Data<>(4, 20),
                new XYChart.Data<>(5, 25));
        chart.getData().add(series);
        return chart;
    }

    private static Chart buildAreaChart(BundleRegistry registry) {
        var xAxis = new NumberAxis();
        var yAxis = new NumberAxis();
        var chart = new AreaChart<>(xAxis, yAxis);
        chart.setTitle(I18nUtils.getText(registry, DemoBundle.Mdi.REVENUE));
        var series = new XYChart.Series<Number, Number>();
        series.setName("2024");
        series.getData().addAll(
                new XYChart.Data<>(1, 300),
                new XYChart.Data<>(2, 450),
                new XYChart.Data<>(3, 400),
                new XYChart.Data<>(4, 600),
                new XYChart.Data<>(5, 550));
        chart.getData().add(series);
        return chart;
    }

    private static Chart buildStackedAreaChart(BundleRegistry registry) {
        var xAxis = new NumberAxis();
        var yAxis = new NumberAxis();
        var chart = new StackedAreaChart<>(xAxis, yAxis);
        chart.setTitle(I18nUtils.getText(registry, DemoBundle.Mdi.STACKED_REVENUE));
        var s1 = new XYChart.Series<Number, Number>();
        s1.setName(String.format(I18nUtils.getText(registry, DemoBundle.Mdi.REGION), "A"));
        s1.getData().addAll(
                new XYChart.Data<>(1, 200),
                new XYChart.Data<>(2, 300),
                new XYChart.Data<>(3, 250));
        var s2 = new XYChart.Series<Number, Number>();
        s2.setName(String.format(I18nUtils.getText(registry, DemoBundle.Mdi.REGION), "B"));
        s2.getData().addAll(
                new XYChart.Data<>(1, 100),
                new XYChart.Data<>(2, 150),
                new XYChart.Data<>(3, 200));
        chart.getData().addAll(s1, s2);
        return chart;
    }

    private static Chart buildScatterChart(BundleRegistry registry) {
        var xAxis = new NumberAxis();
        var yAxis = new NumberAxis();
        var chart = new ScatterChart<>(xAxis, yAxis);
        chart.setTitle(I18nUtils.getText(registry, DemoBundle.Mdi.DISTRIBUTION));
        var series = new XYChart.Series<Number, Number>();
        series.setName(String.format(I18nUtils.getText(registry, DemoBundle.Mdi.GROUP), "A"));
        series.getData().addAll(
                new XYChart.Data<>(1, 4),
                new XYChart.Data<>(2, 7),
                new XYChart.Data<>(3, 3),
                new XYChart.Data<>(4, 9),
                new XYChart.Data<>(5, 6));
        chart.getData().add(series);
        return chart;
    }

    private final CheckBox alwaysOnTopCheckBox = new CheckBox();

    private final CheckBox resizableCheckBox = new CheckBox();

    private final CheckBox minimizableCheckBox = new CheckBox();

    private final CheckBox maximizableCheckBox = new CheckBox();

    private final CheckBox closableCheckBox = new CheckBox();

    public DemoWindowView(VM viewModel, StylesheetRegistry stylesheetRegistry) {
        super(viewModel, stylesheetRegistry);
    }

    @Override
    public void requestFocus() {

    }

    @Override
    protected void build() {
        super.build();
        var registry = getViewModel().getBundleRegistry();
        alwaysOnTopCheckBox.setText(I18nUtils.getText(registry, DemoBundle.Mdi.ALWAYS_ON_TOP));
        resizableCheckBox.setText(I18nUtils.getText(registry, DemoBundle.Mdi.RESIZABLE));
        minimizableCheckBox.setText(I18nUtils.getText(registry, DemoBundle.Mdi.MINIMIZABLE));
        maximizableCheckBox.setText(I18nUtils.getText(registry, DemoBundle.Mdi.MAXIMIZABLE));
        closableCheckBox.setText(I18nUtils.getText(registry, DemoBundle.Mdi.CLOSABLE));
        resizableCheckBox.setSelected(true);
        minimizableCheckBox.setSelected(true);
        maximizableCheckBox.setSelected(true);
        closableCheckBox.setSelected(true);
        var hBox = new HBox(alwaysOnTopCheckBox, resizableCheckBox, minimizableCheckBox, maximizableCheckBox,
                closableCheckBox);
        hBox.setSpacing(Spacing.getHorizontal());
        getContentBox().setPadding(new Insets(Spacing.getVertical(), Spacing.getHorizontal(),
                Spacing.getVertical(), Spacing.getHorizontal()));
        getContentBox().setSpacing(Spacing.getVertical());
        var chart = switch (getViewModel().getContentIndex()) {
            case 0 -> buildPieChart(registry);
            case 1 -> buildBarChart(registry);
            case 2 -> buildStackedBarChart(registry);
            case 3 -> buildLineChart(registry);
            case 4 -> buildAreaChart(registry);
            case 5 -> buildStackedAreaChart(registry);
            case 6 -> buildScatterChart(registry);
            default -> null;
        };
        VBox.setVgrow(chart, Priority.ALWAYS);
        getContentBox().getChildren().addAll(chart, hBox);
    }

    @Override
    protected void addListeners() {
        super.addListeners();
        alwaysOnTopCheckBox.selectedProperty()
                .addListener((ov, oldV, newV) -> getViewModel().alwaysOnTopProperty().set(newV));
        minimizableCheckBox.selectedProperty()
                .addListener((ov, oldV, newV) -> getViewModel().minimizableProperty().set(newV));
        maximizableCheckBox.selectedProperty()
                .addListener((ov, oldV, newV) -> getViewModel().maximizableProperty().set(newV));
        resizableCheckBox.selectedProperty()
                .addListener((ov, oldV, newV) -> getViewModel().resizableProperty().set(newV));
        closableCheckBox.selectedProperty()
                .addListener((ov, oldV, newV) -> getViewModel().closableProperty().set(newV));
    }
}
