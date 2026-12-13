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
import com.techsenger.shellfx.core.registries.StylesheetRegistry;
import com.techsenger.shellfx.dialogs.i18n.DialogsBundle;
import com.techsenger.shellfx.material.button.ResultButton;
import com.techsenger.shellfx.material.style.Spacing;
import com.techsenger.toolkit.fx.value.ValueUtils;
import java.util.List;
import java.util.Locale;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Cursor;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.robot.Robot;
import javafx.stage.Screen;
import javafx.util.StringConverter;

/**
 * The color eyedropper dialog: the snapshot of a screen on the left, which the user zooms with the wheel holding
 * Ctrl and clicks to pick a color; the screen, the zoom, the magnifier and the hexadecimal text of the color under
 * the cursor on the right.
 *
 * @author Pavel Castornii
 */
public class ColorEyedropperDialogView<VM extends ColorEyedropperDialogViewModel<?>> extends AbstractDialogView<VM> {

    private static final double PREF_VIEWPORT_WIDTH = 640;

    private static final double PREF_VIEWPORT_HEIGHT = 400;

    private static final int FIELD_COLUMN_COUNT = 8;

    private static String formatZoom(double zoom) {
        return Math.round(zoom * 100) + "%";
    }

    private static double toScrollValue(double offset, double range) {
        if (range <= 0) {
            return 0;
        }
        return Math.max(0, Math.min(1, offset / range));
    }

    private static int toPixel(double position, double zoom) {
        return (int) Math.floor(position / zoom);
    }

    private static @Nullable Color readColor(@Nullable WritableImage image, int x, int y) {
        if (image == null || x < 0 || y < 0 || x >= image.getWidth() || y >= image.getHeight()) {
            return null;
        }
        return image.getPixelReader().getColor(x, y);
    }

    private static int toByte(double value) {
        return (int) Math.round(value * 255);
    }

    private final ImageView imageView = new ImageView();

    /**
     * Keeps the snapshot in the center when it is smaller than the viewport.
     */
    private final StackPane imagePane = new StackPane(imageView);

    private final ScrollPane scrollPane = new ScrollPane(imagePane);

    private final Label screenLabel = new Label();

    private final ComboBox<Screen> screenComboBox = new ComboBox<>();

    private final Label zoomLabel = new Label();

    private final ComboBox<Double> zoomComboBox = new ComboBox<>();

    private final Label magnifierLabel = new Label();

    private final ColorMagnifier magnifier = new ColorMagnifier();

    private final Label colorLabel = new Label();

    private final ColorSwatch colorSwatch = new ColorSwatch();

    private final Label hexLabel = new Label();

    private final TextField hexField = new TextField();

    private final GridPane valuePane = new GridPane();

    private final VBox rightBox = new VBox(valuePane);

    private final HBox mainBox = new HBox(scrollPane, rightBox);

    private final ResultButton cancelButton = new ResultButton(ColorEyedropperDialogButtons.CANCEL);

    private @Nullable WritableImage image;

    public ColorEyedropperDialogView(VM viewModel, StylesheetRegistry stylesheetRegistry) {
        super(viewModel, stylesheetRegistry);
    }

    @Override
    public void requestFocus() {
        scrollPane.requestFocus();
    }

    @Override
    protected void build() {
        super.build();
        var registry = getViewModel().getBundleRegistry();
        screenLabel.setText(I18nUtils.getText(registry, DialogsBundle.Color.SCREEN));
        zoomLabel.setText(I18nUtils.getText(registry, DialogsBundle.Color.ZOOM));
        magnifierLabel.setText(I18nUtils.getText(registry, DialogsBundle.Color.MAGNIFIER));
        colorLabel.setText(I18nUtils.getText(registry, DialogsBundle.Color.COLOR));
        hexLabel.setText(I18nUtils.getText(registry, DialogsBundle.Color.HEX));
        cancelButton.setText(I18nUtils.getText(registry, DialogsBundle.CANCEL));
        imageView.setSmooth(false);
        imageView.setPreserveRatio(false);
        imageView.setCursor(Cursor.CROSSHAIR);
        scrollPane.getStyleClass().add("snapshot-pane");
        scrollPane.setPrefViewportWidth(PREF_VIEWPORT_WIDTH);
        scrollPane.setPrefViewportHeight(PREF_VIEWPORT_HEIGHT);
        HBox.setHgrow(scrollPane, Priority.ALWAYS);
        buildValuePane();
        rightBox.setMinWidth(Region.USE_PREF_SIZE);
        mainBox.setSpacing(Spacing.getHorizontal());
        mainBox.getStyleClass().add("color-eyedropper-dialog");
        var css = ColorEyedropperDialogView.class.getResource("color-eyedropper-dialog.css");
        if (css != null) {
            mainBox.getStylesheets().add(css.toExternalForm());
        }
        VBox.setVgrow(mainBox, Priority.ALWAYS);
        getContentBox().getChildren().add(mainBox);
        registerButtons(cancelButton);
        getButtonWidthGroup().add(cancelButton);
        getFocusTrap().activate();
    }

    @Override
    protected void bind() {
        super.bind();
        imagePane.minWidthProperty().bind(Bindings.createDoubleBinding(
                () -> scrollPane.getViewportBounds().getWidth(), scrollPane.viewportBoundsProperty()));
        imagePane.minHeightProperty().bind(Bindings.createDoubleBinding(
                () -> scrollPane.getViewportBounds().getHeight(), scrollPane.viewportBoundsProperty()));
        // the color is as wide as the magnifier above it
        colorSwatch.maxWidthProperty().bind(magnifier.getFrame().widthProperty());
        getViewModel().screenWrapper().bind(screenComboBox.getSelectionModel().selectedItemProperty());
        getViewModel().zoomWrapper().bind(zoomComboBox.getSelectionModel().selectedItemProperty());
    }

    @Override
    protected void addListeners() {
        super.addListeners();
        var viewModel = getViewModel();
        viewModel.screenSource().addListener((screen) -> {
            screenComboBox.getSelectionModel().select(screen);
        });
        viewModel.zoomSource().addListener(this::selectZoom);
        // the snapshot is taken when the screen is selected
        viewModel.screenProperty().addListener((ov, oldV, newV) -> updateScreen(newV));
        ValueUtils.callAndAddListener(viewModel.zoomProperty(), (ov, oldV, newV) -> updateZoom(newV.doubleValue()));
        ValueUtils.callAndAddListener(viewModel.hoveredColorProperty(), (ov, oldV, newV) -> updateHoveredColor(newV));
    }

    @Override
    protected void addHandlers() {
        super.addHandlers();
        var viewModel = getViewModel();
        imageView.addEventHandler(MouseEvent.MOUSE_MOVED, this::onImageHovered);
        imageView.addEventHandler(MouseEvent.MOUSE_EXITED, (e) -> {
            viewModel.onColorHovered(null);
            magnifier.clear();
        });
        imageView.addEventHandler(MouseEvent.MOUSE_CLICKED, (e) -> {
            if (e.getButton() == MouseButton.PRIMARY && e.isStillSincePress()) {
                var zoom = viewModel.getZoom();
                var color = readColor(image, toPixel(e.getX(), zoom), toPixel(e.getY(), zoom));
                if (color != null) {
                    viewModel.onColorPicked(color);
                }
            }
        });
        scrollPane.addEventFilter(ScrollEvent.SCROLL, (e) -> {
            if (e.isControlDown() && e.getDeltaY() != 0) {
                viewModel.onZoomRequested(e.getDeltaY() > 0, e.getSceneX(), e.getSceneY());
                e.consume();
            }
        });
    }

    private void buildValuePane() {
        var viewModel = getViewModel();
        var labelColumn = new ColumnConstraints();
        var valueColumn = new ColumnConstraints();
        valueColumn.setHgrow(Priority.ALWAYS);
        valuePane.getColumnConstraints().addAll(labelColumn, valueColumn);
        valuePane.setHgap(Spacing.getHorizontal());
        valuePane.setVgap(Spacing.getVertical());
        valuePane.setAlignment(Pos.TOP_LEFT);
        // the labels are never cut
        for (var label : List.of(screenLabel, zoomLabel, magnifierLabel, colorLabel, hexLabel)) {
            label.setMinWidth(Region.USE_PREF_SIZE);
        }
        screenComboBox.setItems(FXCollections.observableArrayList(viewModel.getScreens()));
        screenComboBox.setConverter(new StringConverter<>() {

            @Override
            public String toString(@Nullable Screen screen) {
                if (screen == null) {
                    return "";
                }
                var bounds = screen.getBounds();
                return String.format(Locale.ROOT, "#%d (%.0f × %.0f)", viewModel.getScreens().indexOf(screen) + 1,
                        bounds.getWidth(), bounds.getHeight());
            }

            @Override
            public Screen fromString(String text) {
                throw new UnsupportedOperationException("The list of the screens is not editable");
            }
        });
        screenComboBox.setMaxWidth(Double.MAX_VALUE);
        zoomComboBox.setItems(FXCollections.observableArrayList(viewModel.getZooms()));
        zoomComboBox.setConverter(new StringConverter<>() {

            @Override
            public String toString(@Nullable Double zoom) {
                return zoom == null ? "" : formatZoom(zoom);
            }

            @Override
            public Double fromString(String text) {
                throw new UnsupportedOperationException("The list of the zooms is not editable");
            }
        });
        zoomComboBox.setMaxWidth(Double.MAX_VALUE);
        hexField.setEditable(false);
        hexField.setPrefColumnCount(FIELD_COLUMN_COUNT);
        GridPane.setValignment(magnifierLabel, VPos.CENTER);
        valuePane.addRow(0, screenLabel, screenComboBox);
        valuePane.addRow(1, zoomLabel, zoomComboBox);
        valuePane.addRow(2, magnifierLabel, magnifier);
        colorSwatch.setPrefWidth(0);
        colorSwatch.setAlignment(Pos.TOP_CENTER);
        GridPane.setHalignment(colorSwatch, HPos.CENTER);
        valuePane.addRow(3, colorLabel, colorSwatch);
        valuePane.addRow(4, hexLabel, hexField);
    }

    /**
     * Takes the snapshot of the screen in its own pixels and shows it.
     */
    private void updateScreen(Screen screen) {
        image = new Robot().getScreenCapture(null, screen.getBounds(), false);
        imageView.setImage(image);
        updateZoom(getViewModel().getZoom());
        getViewModel().onColorHovered(null);
        magnifier.clear();
    }

    private void updateZoom(double zoom) {
        if (image == null) {
            return;
        }
        imageView.setFitWidth(image.getWidth() * zoom);
        imageView.setFitHeight(image.getHeight() * zoom);
    }

    private void updateHoveredColor(@Nullable Color color) {
        colorSwatch.setColor(color);
        if (color == null) {
            hexField.setText("");
        } else {
            hexField.setText(String.format(Locale.ROOT, "#%02X%02X%02X", toByte(color.getRed()),
                    toByte(color.getGreen()), toByte(color.getBlue())));
        }
    }

    /**
     * Selects the zoom of the request and, if the request has a point, keeps the pixel under it in its place.
     */
    private void selectZoom(ZoomRequest request) {
        var viewModel = getViewModel();
        var oldZoom = viewModel.getZoom();
        if (!request.hasPoint() || oldZoom <= 0) {
            zoomComboBox.getSelectionModel().select(request.zoom());
            return;
        }
        var viewport = scrollPane.getViewportBounds();
        var contentPoint = imagePane.sceneToLocal(request.x(), request.y());
        var imagePoint = imageView.sceneToLocal(request.x(), request.y());
        var cursorX = contentPoint.getX()
                - scrollPane.getHvalue() * Math.max(0, imagePane.getWidth() - viewport.getWidth());
        var cursorY = contentPoint.getY()
                - scrollPane.getVvalue() * Math.max(0, imagePane.getHeight() - viewport.getHeight());
        zoomComboBox.getSelectionModel().select(request.zoom());
        // the sizes are taken after the layout: the scroll bars may appear or disappear and change the viewport
        scrollPane.applyCss();
        scrollPane.layout();
        var newViewport = scrollPane.getViewportBounds();
        var scale = viewModel.getZoom() / oldZoom;
        var imageWidth = imageView.getFitWidth();
        var imageHeight = imageView.getFitHeight();
        var contentWidth = imagePane.getWidth();
        var contentHeight = imagePane.getHeight();
        var newX = (contentWidth - imageWidth) / 2 + imagePoint.getX() * scale;
        var newY = (contentHeight - imageHeight) / 2 + imagePoint.getY() * scale;
        scrollPane.setHvalue(toScrollValue(newX - cursorX, contentWidth - newViewport.getWidth()));
        scrollPane.setVvalue(toScrollValue(newY - cursorY, contentHeight - newViewport.getHeight()));
    }

    private void onImageHovered(MouseEvent event) {
        var zoom = getViewModel().getZoom();
        var x = toPixel(event.getX(), zoom);
        var y = toPixel(event.getY(), zoom);
        getViewModel().onColorHovered(readColor(image, x, y));
        if (image != null) {
            magnifier.show(image, x, y);
        }
    }
}
