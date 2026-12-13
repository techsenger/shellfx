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

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.core.dialog.AbstractDialogView;
import com.techsenger.shellfx.core.dialog.DialogView;
import com.techsenger.shellfx.core.registries.StylesheetRegistry;
import com.techsenger.shellfx.core.window.AbstractFrameWindowView;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.dialogs.DialogsComponentFactory;
import com.techsenger.shellfx.dialogs.i18n.DialogsBundle;
import com.techsenger.shellfx.dialogs.style.DialogIcons;
import com.techsenger.shellfx.material.button.ResultButton;
import com.techsenger.shellfx.material.icon.FontIconView;
import com.techsenger.shellfx.material.style.Spacing;
import com.techsenger.shellfx.material.style.StyleClasses;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.animation.PauseTransition;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.robot.Robot;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
import javafx.util.StringConverter;

/**
 * The color chooser dialog: the square area with the vertical strip and the current and the old colors under them on
 * the left; the model, the sliders of the channels, the opacity, the text of the values and the hexadecimal text on
 * the right.
 *
 * @author Pavel Castornii
 */
public class ColorChooserDialogView<VM extends ColorChooserDialogViewModel<?>> extends AbstractDialogView<VM> {

    /**
     * The width of the text fields of a channel and of the opacity, in characters.
     */
    private static final int CHANNEL_VALUE_COLUMN_COUNT = 5;

    /**
     * The index of the row of the first channel in the grid, the row under the model.
     */
    private static final int FIRST_CHANNEL_ROW = 1;

    /**
     * The time the windows need to disappear from the screen after they are hidden, before the snapshot is taken.
     */
    private static final Duration PICK_DELAY = Duration.seconds(1);

    public class Composer extends AbstractFrameWindowView<VM>.Composer implements ColorChooserDialogComposer {

        @Override
        public ColorEyedropperDialogPort openEyedropperDialog(ColorEyedropperDialogParams params) {
            var eyedropper = createEyedropperDialog(params);
            addDialog(eyedropper);
            return eyedropper.getViewModel();
        }

        protected ColorEyedropperDialogView<?> createEyedropperDialog(ColorEyedropperDialogParams params) {
            return DialogsComponentFactory.createColorEyedropperDialog(getStylesheetRegistry(), params);
        }

        private void addDialog(DialogView<?> dialog) {
            if (dialog.getViewModel().getWindowType() == WindowType.NESTED) {
                var parent = getParent();
                if (parent != null) {
                    parent.getComposer().addDialog(dialog);
                }
            } else {
                var owner = findShownOwner();
                if (owner != null) {
                    dialog.getWindow().initOwner(owner);
                }
            }
        }

        /**
         * Returns the nearest owner of the chooser that is shown, skipping the chooser and the palette, which are
         * hidden while the user picks a color; an owned window is closed with its owner.
         */
        private @Nullable Window findShownOwner() {
            var owner = getWindow().getOwner();
            while (owner != null && !owner.isShowing()) {
                owner = owner instanceof Stage stage ? stage.getOwner() : null;
            }
            return owner;
        }
    }

    private final ColorSquare square = new ColorSquare();

    private final ColorSlider verticalSlider = new ColorSlider(Orientation.VERTICAL, false);

    private final ColorSwatch newSwatch = new ColorSwatch();

    private final ColorSwatch oldSwatch = new ColorSwatch();

    private final Label newLabel = new Label();

    private final Label oldLabel = new Label();

    private final Label modelLabel = new Label();

    private final ComboBox<ColorModel> modelComboBox = new ComboBox<>();

    private final Label hexLabel = new Label();

    private final TextField hexField = new TextField();

    private final Button pickButton = new Button(null, new FontIconView(DialogIcons.EYEDROPPER));

    private final GridPane swatchPane = new GridPane();

    private final ColorPane colorPane = new ColorPane(square, verticalSlider, swatchPane);

    private final Label valueLabel = new Label();

    private final TextField valueField = new TextField();

    private final Label alphaLabel = new Label();

    private final ColorSlider alphaSlider = new ColorSlider(Orientation.HORIZONTAL, true);

    private final TextField alphaField = new TextField();

    private final GridPane valuePane = new GridPane();

    private final List<RadioButton> channelButtons = new ArrayList<>();

    private final List<Label> channelLabels = new ArrayList<>();

    private final List<ColorSlider> channelSliders = new ArrayList<>();

    private final List<TextField> channelFields = new ArrayList<>();

    private final Map<ColorSlider, ColorChannel> channelsBySlider = new HashMap<>();

    private final ToggleGroup toggleGroup = new ToggleGroup();

    private final VBox rightBox = new VBox(valuePane);

    private final ColorChooserPane mainBox = new ColorChooserPane(colorPane, rightBox);

    private final ResultButton cancelButton = new ResultButton(ColorChooserDialogButtons.CANCEL);

    private final ResultButton okButton = new ResultButton(ColorChooserDialogButtons.OK);

    /**
     * The model whose channels the rows show.
     */
    private @Nullable ColorModel shownModel;

    public ColorChooserDialogView(VM viewModel, StylesheetRegistry stylesheetRegistry) {
        super(viewModel, stylesheetRegistry);
    }

    @Override
    public void requestFocus() {
        modelComboBox.requestFocus();
    }

    @Override
    public Composer getComposer() {
        return (Composer) super.getComposer();
    }

    @Override
    protected Composer createComposer() {
        return new ColorChooserDialogView.Composer();
    }

    @Override
    protected void build() {
        super.build();
        var registry = getViewModel().getBundleRegistry();
        newLabel.setText(I18nUtils.getText(registry, DialogsBundle.Color.NEW));
        oldLabel.setText(I18nUtils.getText(registry, DialogsBundle.Color.OLD));
        modelLabel.setText(I18nUtils.getText(registry, DialogsBundle.Color.MODEL));
        hexLabel.setText(I18nUtils.getText(registry, DialogsBundle.Color.HEX));
        valueLabel.setText(I18nUtils.getText(registry, DialogsBundle.Color.VALUE));
        alphaLabel.setText(I18nUtils.getText(registry, DialogsBundle.Color.ALPHA));
        cancelButton.setText(I18nUtils.getText(registry, DialogsBundle.CANCEL));
        okButton.setText(I18nUtils.getText(registry, DialogsBundle.OK));
        newSwatch.getStyleClass().add("new-swatch");
        oldSwatch.getStyleClass().add("old-swatch");
        // the colors touch each other, whatever width their whole cells take
        oldSwatch.setFillWidth(true);
        newSwatch.setFillWidth(true);
        oldSwatch.setColor(getViewModel().getOldColor());
        buildSwatchPane();
        buildValuePane();
        rightBox.setSpacing(Spacing.getVertical());
        rightBox.getStyleClass().add("color-box");
        mainBox.getStyleClass().add("color-chooser-dialog");
        var css = ColorChooserDialogView.class.getResource("color-chooser-dialog.css");
        if (css != null) {
            mainBox.getStylesheets().add(css.toExternalForm());
        }
        VBox.setVgrow(mainBox, Priority.ALWAYS);
        getContentBox().getChildren().add(mainBox);
        pickButton.getStyleClass().addAll(StyleClasses.SQUARE, StyleClasses.SIZE_M);
        getLeftBottomBox().getChildren().add(pickButton);
        registerButtons(cancelButton, okButton);
        getButtonWidthGroup().add(cancelButton, okButton);
        getFocusTrap().activate();
    }

    @Override
    protected void bind() {
        super.bind();
        var viewModel = getViewModel();
        // the widgets get the state of the view model first, as a bound wrapper takes the value of its widget
        modelComboBox.setValue(viewModel.getModel());
        viewModel.modelWrapper().bind(modelComboBox.valueProperty());
        updateFixedChannel(viewModel.getFixedChannel());
        viewModel.fixedChannelWrapper().bind(Bindings.createIntegerBinding(
                () -> channelButtons.indexOf(toggleGroup.getSelectedToggle()), toggleGroup.selectedToggleProperty()));
        alphaSlider.valueProperty().bindBidirectional(viewModel.alphaProperty());
    }

    @Override
    protected void addListeners() {
        super.addListeners();
        var viewModel = getViewModel();
        viewModel.modelSource().addListener((colorModel) -> {
            if (viewModel.getModels().contains(colorModel)) {
                modelComboBox.setValue(colorModel);
            }
        });
        viewModel.fixedChannelSource().addListener((index) -> updateFixedChannel(index));
        updateColor();
        viewModel.colorSource().addListener((color) -> updateColor());
        addCommitListener(hexField, this::commitHex);
        addCommitListener(valueField, this::commitValue);
        addCommitListener(alphaField, this::commitAlpha);
    }

    @Override
    protected void addHandlers() {
        super.addHandlers();
        var viewModel = getViewModel();
        square.setOnValueChanged(viewModel::onSquareChanged);
        pickButton.setOnAction((e) -> {
            viewModel.onPickStarted();
            var pause = new PauseTransition(PICK_DELAY);
            pause.setOnFinished((f) -> viewModel.onPickReady(findScreen()));
            pause.play();
        });
    }

    /**
     * Returns the screen under the cursor, or the primary screen if none is.
     */
    private Screen findScreen() {
        var position = new Robot().getMousePosition();
        var screens = Screen.getScreensForRectangle(position.getX(), position.getY(), 1, 1);
        return screens.isEmpty() ? Screen.getPrimary() : screens.get(0);
    }

    /**
     * Builds the row with the old and the current colors, which touch each other, and their labels above them.
     */
    private void buildSwatchPane() {
        var column = new ColumnConstraints();
        column.setPercentWidth(50);
        column.setHgrow(Priority.ALWAYS);
        swatchPane.getColumnConstraints().addAll(column, column);
        swatchPane.setVgap(Spacing.getVertical());
        for (var swatch : List.of(newSwatch, oldSwatch)) {
            swatch.setPrefWidth(0);
            swatch.setMaxWidth(Double.MAX_VALUE);
        }
        newLabel.setMinWidth(Region.USE_PREF_SIZE);
        oldLabel.setMinWidth(Region.USE_PREF_SIZE);
        swatchPane.add(oldLabel, 0, 0);
        swatchPane.add(newLabel, 1, 0);
        swatchPane.add(oldSwatch, 0, 1);
        swatchPane.add(newSwatch, 1, 1);
    }

    /**
     * Builds one grid for all the rows, so that the labels, the sliders and the fields of all of them are in line: the
     * model, the channels, the opacity, the text of the values and the hexadecimal text.
     */
    private void buildValuePane() {
        var buttonColumn = new ColumnConstraints();
        var labelColumn = new ColumnConstraints();
        var sliderColumn = new ColumnConstraints();
        sliderColumn.setHgrow(Priority.ALWAYS);
        var fieldColumn = new ColumnConstraints();
        valuePane.getColumnConstraints().addAll(buttonColumn, labelColumn, sliderColumn, fieldColumn);
        valuePane.setHgap(Spacing.getHorizontal());
        valuePane.setVgap(Spacing.getVertical());
        valuePane.setAlignment(Pos.TOP_LEFT);
        var viewModel = getViewModel();
        modelComboBox.setItems(FXCollections.observableArrayList(viewModel.getModels()));
        modelComboBox.setConverter(new StringConverter<>() {

            @Override
            public String toString(@Nullable ColorModel model) {
                return model == null ? "" : model.getName().getText();
            }

            @Override
            public ColorModel fromString(String text) {
                throw new UnsupportedOperationException("The list of the models is not editable");
            }
        });
        modelComboBox.setMaxWidth(Double.MAX_VALUE);
        hexField.setMaxWidth(Double.MAX_VALUE);
        valueField.setMaxWidth(Double.MAX_VALUE);
        alphaField.setPrefColumnCount(CHANNEL_VALUE_COLUMN_COUNT);
        alphaField.setAlignment(Pos.CENTER_RIGHT);
        alphaSlider.setPrefWidth(0);
        // the labels are never cut
        for (var label : List.of(modelLabel, valueLabel, hexLabel, alphaLabel)) {
            label.setMinWidth(Region.USE_PREF_SIZE);
        }
        // the labels of the rows without a radio button start at the left edge, like the radio buttons
        valuePane.add(modelLabel, 0, 0, 2, 1);
        valuePane.add(modelComboBox, 2, 0, 2, 1);
        var rowCount = viewModel.getModels().stream().mapToInt((model) -> model.getChannels().size()).max().orElse(0);
        for (var i = 0; i < rowCount; i++) {
            var index = i;
            var button = new RadioButton();
            button.setToggleGroup(toggleGroup);
            button.setFocusTraversable(false);
            channelButtons.add(button);
            var label = new Label();
            label.setMinWidth(Region.USE_PREF_SIZE);
            channelLabels.add(label);
            var slider = new ColorSlider(Orientation.HORIZONTAL, false);
            slider.setPrefWidth(0);
            channelSliders.add(slider);
            var textField = new TextField();
            textField.setPrefColumnCount(CHANNEL_VALUE_COLUMN_COUNT);
            textField.setAlignment(Pos.CENTER_RIGHT);
            addCommitListener(textField, () -> commitChannel(index));
            channelFields.add(textField);
            valuePane.addRow(FIRST_CHANNEL_ROW + i, button, label, slider, textField);
        }
        // the rows below the channels get their places when the model is shown
        valuePane.add(alphaLabel, 0, 0, 2, 1);
        valuePane.add(alphaSlider, 2, 0);
        valuePane.add(alphaField, 3, 0);
        valuePane.add(valueLabel, 0, 0, 2, 1);
        valuePane.add(valueField, 2, 0, 2, 1);
        valuePane.add(hexLabel, 0, 0, 2, 1);
        valuePane.add(hexField, 2, 0, 2, 1);
    }

    /**
     * Shows the rows of the channels of the model, with a radio button for a fixable channel, and the rows of the
     * opacity and the texts right under them; the rows of the channels the model does not have are hidden at the
     * bottom, where they keep their height, so the dialog keeps its height between the models.
     */
    private void updateModel(ColorModel model) {
        var channels = model.getChannels();
        var count = channels.size();
        for (var i = 0; i < channelButtons.size(); i++) {
            var shown = i < count;
            channelButtons.get(i).setVisible(shown && channels.get(i).fixable());
            channelLabels.get(i).setText(shown ? channels.get(i).name() : "");
            // a hidden row goes under the hexadecimal text, after the rows of the opacity and the texts
            var row = FIRST_CHANNEL_ROW + (shown ? i : i + 3);
            for (var node : List.<Node>of(channelButtons.get(i), channelLabels.get(i), channelSliders.get(i),
                    channelFields.get(i))) {
                GridPane.setRowIndex(node, row);
            }
            bindSlider(channelSliders.get(i), shown ? channels.get(i) : null);
            channelLabels.get(i).setVisible(shown);
            channelSliders.get(i).setVisible(shown);
            channelFields.get(i).setVisible(shown);
        }
        var row = FIRST_CHANNEL_ROW + count;
        for (var node : List.<Node>of(alphaLabel, alphaSlider, alphaField)) {
            GridPane.setRowIndex(node, row);
        }
        for (var node : List.<Node>of(valueLabel, valueField)) {
            GridPane.setRowIndex(node, row + 1);
        }
        for (var node : List.<Node>of(hexLabel, hexField)) {
            GridPane.setRowIndex(node, row + 2);
        }
        var hasSquare = model.getFixableChannels().length > 0;
        // the model stays; only the area and the strip are hidden
        square.setVisible(hasSquare);
        verticalSlider.setVisible(hasSquare);
        shownModel = model;
    }

    /**
     * Shows the current color: the model, the texts, the positions of the thumbs, the resulting colors in the area and
     * the ranges of the channels in the sliders.
     */
    private void updateColor() {
        var viewModel = getViewModel();
        var color = viewModel.getColor();
        var model = viewModel.getModel();
        if (model != shownModel) {
            updateModel(model);
        }
        newSwatch.setColor(viewModel.getCurrentColor());
        hexField.setText(viewModel.getHexText());
        valueField.setText(viewModel.getValueText());
        var rgb = model.getSrgb();
        alphaSlider.paint((alpha) -> ColorConversions.toColor(rgb).deriveColor(0, 1, 1, alpha));
        alphaField.setText(viewModel.getAlphaText());
        var channels = model.getChannels();
        var values = color.getValues();
        var fixedChannel = viewModel.getFixedChannel();
        if (fixedChannel >= 0) {
            updateSquare(model, values, fixedChannel);
        }
        for (var i = 0; i < channels.size(); i++) {
            var index = i;
            var channel = channels.get(i);
            channelSliders.get(i).paint((value) ->
                    ColorConversions.toColor(model.getValueConverter().toChannelRgb(index, value, values)));
            channelFields.get(i).setText(channel.format(values[i]));
        }
    }

    /**
     * Selects the radio button of the channel; a channel that is not fixable is ignored, and no button is selected
     * if the model has no fixable channels.
     */
    private void updateFixedChannel(int index) {
        var model = getViewModel().getModel();
        var channels = model.getChannels();
        if (index >= 0 && index < channels.size() && channels.get(index).fixable()) {
            channelButtons.get(index).setSelected(true);
        } else if (model.getFixableChannels().length == 0) {
            toggleGroup.selectToggle(null);
        }
    }

    private void updateSquare(ColorModel model, double[] values, int selected) {
        var channels = model.getChannels();
        var squareChannels = getViewModel().getSquareChannels();
        var xChannel = channels.get(squareChannels[0]);
        var yChannel = channels.get(squareChannels[1]);
        var squareValues = values.clone();
        square.setRanges(xChannel.minimum(), xChannel.maximum(), yChannel.minimum(), yChannel.maximum());
        square.paint((x, y) -> {
            squareValues[squareChannels[0]] = x;
            squareValues[squareChannels[1]] = y;
            return ColorConversions.toColor(model.getValueConverter().toRgb(squareValues));
        });
        square.setValues(values[squareChannels[0]], values[squareChannels[1]]);
        bindSlider(verticalSlider, channels.get(selected));
        verticalSlider.paint((value) ->
                ColorConversions.toColor(model.getValueConverter().toChannelRgb(selected, value, values)));
    }

    /**
     * Binds the slider to the value of the channel, with the range of the channel, instead of the channel it was
     * bound to; without a channel the slider is just unbound.
     */
    private void bindSlider(ColorSlider slider, @Nullable ColorChannel channel) {
        var bound = channelsBySlider.get(slider);
        if (bound == channel) {
            return;
        }
        if (bound != null) {
            slider.valueProperty().unbindBidirectional(bound.valueWrapper());
            channelsBySlider.remove(slider);
        }
        if (channel != null) {
            slider.setRange(channel.minimum(), channel.maximum());
            slider.valueProperty().bindBidirectional(channel.valueWrapper());
            channelsBySlider.put(slider, channel);
        }
    }

    /**
     * Commits the text of the field when the user presses Enter or leaves the field.
     */
    private void addCommitListener(TextField textField, Runnable commit) {
        textField.setOnAction((e) -> commit.run());
        textField.focusedProperty().addListener((ov, oldV, newV) -> {
            if (!newV) {
                commit.run();
            }
        });
    }

    private void commitChannel(int index) {
        var viewModel = getViewModel();
        var channel = viewModel.getModel().getChannels().get(index);
        var textField = channelFields.get(index);
        // an unchanged text is not applied, so that the value is not rounded to the text when the user leaves it
        if (!textField.getText().equals(channel.format(viewModel.getColor().getValues()[index]))) {
            viewModel.onChannelEntered(index, textField.getText());
        }
        textField.setText(channel.format(viewModel.getColor().getValues()[index]));
    }

    private void commitValue() {
        var viewModel = getViewModel();
        if (!valueField.getText().equals(viewModel.getValueText())) {
            viewModel.onValueEntered(valueField.getText());
        }
        valueField.setText(viewModel.getValueText());
    }

    private void commitHex() {
        var viewModel = getViewModel();
        if (!hexField.getText().equals(viewModel.getHexText())) {
            viewModel.onHexEntered(hexField.getText());
        }
        hexField.setText(viewModel.getHexText());
    }

    private void commitAlpha() {
        var viewModel = getViewModel();
        if (!alphaField.getText().equals(viewModel.getAlphaText())) {
            viewModel.onAlphaEntered(alphaField.getText());
        }
        alphaField.setText(viewModel.getAlphaText());
    }
}
