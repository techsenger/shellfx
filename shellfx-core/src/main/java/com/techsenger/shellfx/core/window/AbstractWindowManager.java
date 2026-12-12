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

package com.techsenger.shellfx.core.window;

import com.techsenger.annotations.Nullable;
import com.techsenger.annotations.Unmodifiable;
import com.techsenger.patternfx.mvvm.ChildView;
import com.techsenger.patternfx.mvvm.ParentView;
import com.techsenger.patternfx.mvvm.ViewUtils;
import com.techsenger.shellfx.core.dialog.DialogView;
import com.techsenger.shellfx.core.popup.PopupView;
import static com.techsenger.shellfx.core.window.WindowArrangement.CASCADE;
import static com.techsenger.shellfx.core.window.WindowArrangement.TILE_HORIZONTAL;
import static com.techsenger.shellfx.core.window.WindowArrangement.TILE_VERTICAL;
import com.techsenger.shellfx.material.Anchors;
import com.techsenger.shellfx.material.BoundsAnchors;
import com.techsenger.shellfx.material.EdgeAnchors;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import javafx.animation.Interpolator;
import javafx.animation.Transition;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 *
 * @author Pavel Castornii
 */
public abstract class AbstractWindowManager implements WindowManager {

    private enum SpecialState {
        MAXIMIZED, MINIMIZED
    }

    private record WindowBounds(double x, double y, double width, double height) {

    }

    private static final class RestoreInfo {

        private SpecialState state;

        private final WindowBounds bounds;

        private RestoreInfo(SpecialState state, WindowBounds bounds) {
            this.state = state;
            this.bounds = bounds;
        }
    }

    private static final class WindowPane extends AnchorPane {

        private static double clamp(double value, double min, double max) {
            return Math.max(min, Math.min(value, max));
        }

        private static boolean isAnchored(Node child) {
            return AnchorPane.getTopAnchor(child) != null || AnchorPane.getBottomAnchor(child) != null
                    || AnchorPane.getLeftAnchor(child) != null || AnchorPane.getRightAnchor(child) != null;
        }

        // Reacts to the window being shown or hidden; kept here to be removed together with the window.
        private @Nullable ChangeListener<Boolean> visibilityListener;

        // The place beside a rectangle, which the manager keeps up while the pane is laid out. Null when the window is
        // anchored to the edges or floating.
        private @Nullable BoundsAnchors boundsAnchors;

        // Centers a dialog that was added invisible, as soon as it is shown for the first time. Null when there is
        // nothing to align: the dialog was aligned already or was added visible.
        private @Nullable Runnable aligner;

        private WindowPane(Node... nodes) {
            super(nodes);
        }

        /**
         * Finds where the window goes beside its rectangle: on the preferred side of it, or on the opposite side if
         * the window does not fit on the preferred one and fits on the opposite one.
         *
         * @return the position, or {@code null} if the window is not placed beside a rectangle
         */
        private @Nullable Point2D placeBesideBounds(double width, double height, double availableWidth,
                double availableHeight) {
            if (boundsAnchors == null) {
                return null;
            }
            // the rectangle is in the coordinates of the container, which is the parent of the pane
            var rectangle = parentToLocal(boundsAnchors.bounds());
            var gap = boundsAnchors.gap();
            return switch (boundsAnchors.side()) {
                case BOTTOM -> {
                    var y = rectangle.getMaxY() + gap;
                    var fits = y + height <= availableHeight || rectangle.getMinY() - gap - height < 0;
                    yield new Point2D(rectangle.getMinX(), fits ? y : rectangle.getMinY() - gap - height);
                }
                case TOP -> {
                    var y = rectangle.getMinY() - gap - height;
                    var fits = y >= 0 || rectangle.getMaxY() + gap + height > availableHeight;
                    yield new Point2D(rectangle.getMinX(), fits ? y : rectangle.getMaxY() + gap);
                }
                case RIGHT -> {
                    var x = rectangle.getMaxX() + gap;
                    var fits = x + width <= availableWidth || rectangle.getMinX() - gap - width < 0;
                    yield new Point2D(fits ? x : rectangle.getMinX() - gap - width, rectangle.getMinY());
                }
                case LEFT -> {
                    var x = rectangle.getMinX() - gap - width;
                    var fits = x >= 0 || rectangle.getMaxX() + gap + width > availableWidth;
                    yield new Point2D(fits ? x : rectangle.getMaxX() + gap, rectangle.getMinY());
                }
            };
        }

        /**
         * Ignores this pane's window and reports only its own insets, so the window's current width — which for
         * an unanchored child is otherwise mirrored straight into {@code AnchorPane}'s computed minimum — can never
         * inflate the minimum size this pane reports to its own container.
         *
         * @param height ignored; the result does not depend on it
         */
        @Override
        protected double computeMinWidth(double height) {
            return snappedLeftInset() + snappedRightInset();
        }

        /**
         * Ignores this pane's window and reports only its own insets, for the same reason as
         * {@link #computeMinWidth(double)}, applied to height instead of width.
         *
         * @param width ignored; the result does not depend on it
         */
        @Override
        protected double computeMinHeight(double width) {
            return snappedTopInset() + snappedBottomInset();
        }

        /**
         * Keeps a non-maximized window fully within this pane's current area, repositioning it first and, only if
         * that is not enough, shrinking it — nothing else re-fits a window once this pane shrinks (e.g. the host
         * window restored from maximized, or a Tile/Cascade arrangement computed against a larger, previous size).
         * A maximized window (identified by having anchor constraints) is left to {@code AnchorPane}'s own
         * anchor-based sizing.
         */
        @Override
        protected void layoutChildren() {
            super.layoutChildren();
            if (getChildren().isEmpty()) {
                return;
            }
            var child = getChildren().get(0);
            if (isAnchored(child)) {
                return;
            }
            var availableWidth = getWidth() - snappedLeftInset() - snappedRightInset();
            var availableHeight = getHeight() - snappedTopInset() - snappedBottomInset();
            var bounds = child.getLayoutBounds();
            var width = Math.min(bounds.getWidth(), availableWidth);
            var height = Math.min(bounds.getHeight(), availableHeight);
            var preferred = placeBesideBounds(width, height, availableWidth, availableHeight);
            var x = clamp(preferred == null ? child.getLayoutX() : preferred.getX(), 0, availableWidth - width);
            var y = clamp(preferred == null ? child.getLayoutY() : preferred.getY(), 0, availableHeight - height);
            if (x != child.getLayoutX() || y != child.getLayoutY()
                    || width != bounds.getWidth() || height != bounds.getHeight()) {
                child.resizeRelocate(x, y, width, height);
            }
        }
    }

    private enum MinimizeDirection {

        /**
         * Window collapses into the slot: shrink height first (anchored at bottom), then fly to the slot.
         */
        TO_SLOT,

        /**
         * Window expands from the slot: fly from the slot first, then expand height (anchored at bottom).
         */
        FROM_SLOT
    }

    private static final double MINIMIZED_WINDOW_WIDTH = 250;

    private static final Duration ANIMATION_DURATION = Duration.millis(250);

    private static final double DIALOG_Y_OFFSET = -50.0;

    private static @Nullable WindowPane getWindowPane(WindowView<?> window) {
        // a popup is a window too, but it sits in a pane of its own
        if (window.getNode() != null && window.getNode().getParent() instanceof WindowPane pane) {
            return pane;
        } else {
            return null;
        }
    }

    private static boolean isModal(WindowView<?> window) {
        // only a window with a title bar can be modal
        return window.getViewModel() instanceof FrameWindowPort frame && frame.isModal();
    }

    /**
     * Calculates cascading layout positions for windows within a container.
     * Windows are ordered from bottom to top — index 0 is the bottommost window.
     *
     * @param containerWidth  the width of the container StackPane
     * @param containerHeight the height of the container StackPane
     * @param windowCount     the number of windows to arrange
     * @return list of window bounds ordered from bottom (index 0) to top (index n-1)
     */
    private static List<WindowBounds> cascade(double containerWidth, double containerHeight, int windowCount) {
        if (windowCount <= 0) {
            return List.of();
        }

        // Window occupies ~65% of the container
        double windowWidth  = Math.round(containerWidth  * 0.65);
        double windowHeight = Math.round(containerHeight * 0.65);

        // Step between windows; title bar height is a good natural offset (~4.5% of container height)
        double step = Math.max(Math.round(containerHeight * 0.045), 24);

        // If windows would overflow the container, shrink the step to fit
        if (windowWidth + step * (windowCount - 1) > containerWidth
                || windowHeight + step * (windowCount - 1) > containerHeight) {
            step = Math.max((int) Math.min(
                    (containerWidth  - windowWidth)  / Math.max(windowCount - 1, 1),
                    (containerHeight - windowHeight) / Math.max(windowCount - 1, 1)
            ), 1);
        }

        var result = new ArrayList<WindowBounds>(windowCount);
        for (int i = 0; i < windowCount; i++) {
            result.add(new WindowBounds(step * i, step * i, windowWidth, windowHeight));
        }
        return result;
    }

    /**
     * Calculates vertical tile layout — windows are placed side by side in columns.
     * All windows get equal width and full container height. The last window absorbs
     * any remainder from integer division, so it may be slightly larger or smaller
     * than the others. There are no gaps between windows.
     *
     * @param containerWidth  the width of the container StackPane
     * @param containerHeight the height of the container StackPane
     * @param windowCount     the number of windows to arrange
     * @return list of window bounds ordered from left (index 0) to right (index n-1)
     */
    private static List<WindowBounds> tileVertical(double containerWidth, double containerHeight, int windowCount) {
        if (windowCount <= 0) {
            return List.of();
        }

        int totalWidth = (int) containerWidth;
        int winWidth = totalWidth / windowCount;

        var result = new ArrayList<WindowBounds>(windowCount);
        for (int i = 0; i < windowCount; i++) {
            int x = winWidth * i;
            int w = (i == windowCount - 1) ? totalWidth - x : winWidth;
            result.add(new WindowBounds(x, 0, w, containerHeight));
        }
        return result;
    }

    /**
     * Calculates horizontal tile layout — windows are stacked in rows.
     * All windows get full container width and equal height. The last window absorbs
     * any remainder from integer division, so it may be slightly larger or smaller
     * than the others. There are no gaps between windows.
     *
     * @param containerWidth  the width of the container StackPane
     * @param containerHeight the height of the container StackPane
     * @param windowCount     the number of windows to arrange
     * @return list of window bounds ordered from top (index 0) to bottom (index n-1)
     */
    private static List<WindowBounds> tileHorizontal(double containerWidth, double containerHeight, int windowCount) {
        if (windowCount <= 0) {
            return List.of();
        }

        int totalHeight = (int) containerHeight;
        int winHeight = totalHeight / windowCount;

        var result = new ArrayList<WindowBounds>(windowCount);
        for (int i = 0; i < windowCount; i++) {
            int y = winHeight * i;
            int h = (i == windowCount - 1) ? totalHeight - y : winHeight;
            result.add(new WindowBounds(0, y, containerWidth, h));
        }
        return result;
    }

    /**
     * Calculates grid layout positions for windows within a container.
     * The number of columns and rows is derived from the container's aspect ratio —
     * wider containers get more columns, taller containers get more rows.
     * If the last row is incomplete, its windows are stretched to fill the full width.
     * The last window in an incomplete row absorbs any remainder from integer division.
     *
     * @param containerWidth  the width of the container StackPane
     * @param containerHeight the height of the container StackPane
     * @param windowCount     the number of windows to arrange
     * @return list of window bounds ordered left-to-right, top-to-bottom (index 0 is top-left)
     */
    private static List<WindowBounds> tileGrid(double containerWidth, double containerHeight, int windowCount) {
        if (windowCount <= 0) {
            return List.of();
        }
        if (windowCount == 1) {
            return List.of(new WindowBounds(0, 0, containerWidth, containerHeight));
        }

        double aspectRatio = containerWidth / containerHeight;

        // derive columns from aspect ratio, then rows from columns
        int cols = (int) Math.round(Math.sqrt(windowCount * aspectRatio));
        cols = Math.max(1, Math.min(cols, windowCount));
        int rows = (int) Math.ceil((double) windowCount / cols);

        int totalWidth  = (int) containerWidth;
        int totalHeight = (int) containerHeight;
        int winWidth    = totalWidth  / cols;
        int winHeight   = totalHeight / rows;

        int lastRowCount = windowCount % cols == 0 ? cols : windowCount % cols;
        int lastRowWinWidth = totalWidth / lastRowCount;

        var result = new ArrayList<WindowBounds>(windowCount);
        for (int i = 0; i < windowCount; i++) {
            int row = i / cols;
            int col = i % cols;
            boolean isLastRow = (row == rows - 1);

            int x;
            int w;
            if (isLastRow) {
                int posInRow = i - (rows - 1) * cols;
                x = lastRowWinWidth * posInRow;
                w = (posInRow == lastRowCount - 1) ? totalWidth - x : lastRowWinWidth;
            } else {
                x = winWidth * col;
                w = (col == cols - 1) ? totalWidth - x : winWidth;
            }

            int y = winHeight * row;
            int h = (row == rows - 1) ? totalHeight - y : winHeight;

            result.add(new WindowBounds(x, y, w, h));
        }
        return result;
    }

    private static Optional<WindowView<?>> findComponentWindow(ParentView<?> component, StackPane windowPane) {
        while (component != null) {
            if (component instanceof WindowView<?> window && !(window instanceof PopupView<?>)) {
                var bgPane = getWindowPane(window);
                if (bgPane != null && bgPane.getParent() == windowPane) {
                    return Optional.of(window);
                }
                if (window.getViewModel().getWindowType() == WindowType.TOP_LEVEL) {
                    // a TOP_LEVEL window has no parent window container to climb into
                    return Optional.empty();
                }
            }
            component = component instanceof ChildView<?> child ? child.getComposer().getParent() : null;
        }
        return Optional.empty();
    }

    private static void animateMaximize(Region windowNode, WindowBounds from, WindowBounds to, Runnable onFinished) {
        windowNode.setLayoutX(from.x());
        windowNode.setLayoutY(from.y());
        windowNode.setMinSize(from.width(), from.height());
        windowNode.setMaxSize(from.width(), from.height());

        Transition t = new Transition() {
            {
                setCycleDuration(ANIMATION_DURATION);
                setInterpolator(Interpolator.EASE_BOTH);
            }
            @Override
            protected void interpolate(double frac) {
                // round to whole pixels to avoid layout jitter from sub-pixel size/position changes
                double w = Math.round(from.width()  + (to.width()  - from.width())  * frac);
                double h = Math.round(from.height() + (to.height() - from.height()) * frac);
                double x = Math.round(from.x() + (to.x() - from.x()) * frac);
                double y = Math.round(from.y() + (to.y() - from.y()) * frac);

                windowNode.setMinSize(w, h);
                windowNode.setMaxSize(w, h);
                windowNode.setLayoutX(x);
                windowNode.setLayoutY(y);
            }
        };

        t.setOnFinished(e -> {
            windowNode.setMinSize(to.width(), to.height());
            windowNode.setMaxSize(to.width(), to.height());
            if (onFinished != null) {
                onFinished.run();
            }
        });

        t.play();
    }

    /**
     * Two-phase minimize/restore animation between a window's normal bounds and its minimized slot.
     *
     * @param from      starting bounds ({@code TO_SLOT}: normal bounds; {@code FROM_SLOT}: slot bounds)
     * @param to        target bounds ({@code TO_SLOT}: slot bounds; {@code FROM_SLOT}: normal bounds)
     * @param direction whether the window is collapsing into the slot or expanding from it
     */
    private static void animateMinimize(Region windowNode, WindowBounds from, WindowBounds to,
            MinimizeDirection direction, Runnable onFinished) {

        windowNode.setLayoutX(from.x());
        windowNode.setLayoutY(from.y());
        windowNode.setMinSize(from.width(), from.height());
        windowNode.setMaxSize(from.width(), from.height());

        // pick anchor corner of 'from' closest to 'to' direction
        boolean anchorLeft = to.x() <= from.x();
        boolean anchorTop  = to.y() <= from.y();

        double anchorX = anchorLeft ? from.x() : from.x() + from.width();
        double anchorY = anchorTop  ? from.y() : from.y() + from.height();

        double targetAnchorX = anchorLeft ? to.x() : to.x() + to.width();
        double targetAnchorY = anchorTop  ? to.y() : to.y() + to.height();

        Transition t = new Transition() {
            {
                setCycleDuration(ANIMATION_DURATION);
                setInterpolator(Interpolator.EASE_BOTH);
            }
            @Override
            protected void interpolate(double frac) {
                // round to whole pixels to avoid layout jitter from sub-pixel size/position changes
                double w = Math.round(from.width()  + (to.width()  - from.width())  * frac);
                double h = Math.round(from.height() + (to.height() - from.height()) * frac);
                double curAnchorX = Math.round(anchorX + (targetAnchorX - anchorX) * frac);
                double curAnchorY = Math.round(anchorY + (targetAnchorY - anchorY) * frac);
                double x = anchorLeft ? curAnchorX : curAnchorX - w;
                double y = anchorTop  ? curAnchorY : curAnchorY - h;

                windowNode.setMinSize(w, h);
                windowNode.setMaxSize(w, h);
                windowNode.setLayoutX(x);
                windowNode.setLayoutY(y);
            }
        };

        t.setOnFinished(e -> {
            windowNode.setMinSize(to.width(), to.height());
            windowNode.setMaxSize(to.width(), to.height());
            if (onFinished != null) {
                onFinished.run();
            }
        });

        t.play();
    }

    /**
     * Finds the first free slot for a minimized window, scanning row by row starting from the bottom-left corner and
     * moving right, then upward.
     *
     * <p>A slot is considered free if its rectangle does not intersect (even partially) with any of the given
     * {@code minimizedWindowBounds}.
     *
     * @param minimizedWindowBounds bounds of windows already minimized (in {@code StackPane} coordinates)
     * @param containerWidth        width of the {@code StackPane}
     * @param containerHeight       height of the {@code StackPane}
     * @param slotWidth              width of a minimized window slot
     * @param slotHeight             height of a minimized window slot
     * @return bounds of the first free slot
     */
    private static WindowBounds findFirstFreeSlot(List<WindowBounds> minimizedWindowBounds, double containerWidth,
            double containerHeight, double slotWidth, double slotHeight) {

        int cols = Math.max(1, (int) Math.floor(containerWidth / slotWidth));
        int rows = Math.max(1, (int) Math.floor(containerHeight / slotHeight));

        for (int row = 0; row < rows; row++) {
            double y = containerHeight - (row + 1) * slotHeight;
            for (int col = 0; col < cols; col++) {
                double x = col * slotWidth;

                WindowBounds candidate = new WindowBounds(x, y, slotWidth, slotHeight);

                WindowBounds blocker = null;
                for (WindowBounds existing : minimizedWindowBounds) {
                    if (intersects(candidate, existing)) {
                        blocker = existing;
                        break;
                    }
                }

                if (blocker == null) {
                    return candidate;
                }
            }
        }

        double y = containerHeight - (rows + 1) * slotHeight;
        WindowBounds fallback = new WindowBounds(0, y, slotWidth, slotHeight);
        return fallback;
    }

    private static boolean intersects(WindowBounds a, WindowBounds b) {
        return a.x() < b.x() + b.width()
            && a.x() + a.width() > b.x()
            && a.y() < b.y() + b.height()
            && a.y() + a.height() > b.y();
    }


    private final ObservableList<WindowView<?>> modifiableWindows = FXCollections.observableArrayList();

    private final @Unmodifiable ObservableList<WindowView<?>> windows =
            FXCollections.unmodifiableObservableList(modifiableWindows);

    private final Supplier<StackPane> stackPane;

    private int modalCount = 0;

    private boolean containerBlocked;

    // The last window in z-order.
    private WindowView<?> lastWindow;

    // The anchors set by the client; kept apart from the AnchorPane constraints, which a maximized or minimized window
    // replaces, and independent of whether the window has been added to the manager yet.
    private final Map<WindowView<?>, Anchors> anchorsByWindow = new HashMap<>();

    private final EventHandler<Event> eventBlocker = event -> {
        if (!isEventTargetInsideModal(event) && !isEventTargetInsidePopupAboveModal(event)) {
            event.consume();
        }
    };

    // A press or a scroll outside an auto-hiding popup hides it, and the event goes no further.
    private final EventHandler<Event> autoHidePointerFilter = event -> {
        if (hideAutoHidePopups(event, false)) {
            event.consume();
        }
    };

    // Escape hides the topmost auto-hiding popup.
    private final EventHandler<KeyEvent> autoHideKeyFilter = event -> {
        if (event.getCode() == KeyCode.ESCAPE && hideAutoHidePopups(event, true)) {
            event.consume();
        }
    };

    private final Map<WindowView<?>, RestoreInfo> restoreInfosByWindow = new HashMap<>();

    private @Nullable Scene autoHideScene;

    private final Supplier<ReadOnlyObjectProperty<@Nullable ParentView<?>>> focused;

    private boolean animationEnabled = true;

    /**
     * Since the focused component does not change when the window loses and regains focus, it is necessary to update
     * the active window manually.
     */
    private final ChangeListener<? super Boolean> focusedListener;

    public AbstractWindowManager(Supplier<StackPane> stackPane,
            Supplier<ReadOnlyObjectProperty<@Nullable ParentView<?>>> focused) {
        this.stackPane = stackPane;
        this.focused = focused;
        this.focusedListener = (ov, oldV, newV) ->  {
            if (newV) {
                if (lastWindow != null && focused.get().get() == lastWindow) {
                    activateWindow(lastWindow);
                }
            } else {
                getAutoHidePopups().forEach(popup -> popup.getViewModel().setVisible(false));
            }
        };
    }

    @Override
    public void addWindow(WindowView<?> windowView) {
        if (windowView instanceof AbstractWindowView<?> fxView) {
            fxView.setWindowManager(this);
        }
        modifiableWindows.add(windowView);
        doAddWindow(windowView, isModal(windowView));
        if (this.windows.size() == 1) {
            var scene = getStackPane().get().getScene();
            scene.getWindow().focusedProperty().addListener(focusedListener);
            scene.addEventFilter(MouseEvent.MOUSE_PRESSED, autoHidePointerFilter);
            scene.addEventFilter(ScrollEvent.SCROLL, autoHidePointerFilter);
            scene.addEventFilter(KeyEvent.KEY_PRESSED, autoHideKeyFilter);
            this.autoHideScene = scene;
        }
    }

    @Override
    public void removeWindow(WindowView<?> windowView) {
        if (modifiableWindows.remove(windowView)) {
            this.restoreInfosByWindow.remove(windowView);
            this.anchorsByWindow.remove(windowView);
            doRemoveWindow(windowView, isModal(windowView));
            if (windowView instanceof AbstractWindowView<?> fxView) {
                fxView.setWindowManager(null);
            }
            if (this.windows.size() == 0) {
                getStackPane().get().getScene().getWindow().focusedProperty().removeListener(focusedListener);
                if (this.autoHideScene != null) {
                    this.autoHideScene.removeEventFilter(MouseEvent.MOUSE_PRESSED, autoHidePointerFilter);
                    this.autoHideScene.removeEventFilter(ScrollEvent.SCROLL, autoHidePointerFilter);
                    this.autoHideScene.removeEventFilter(KeyEvent.KEY_PRESSED, autoHideKeyFilter);
                    this.autoHideScene = null;
                }
            }
        }
    }

    @Override
    public @Unmodifiable ObservableList<WindowView<?>> getWindows() {
        return windows;
    }

    @Override
    public boolean isContainerBlocked() {
        return containerBlocked;
    }

    @Override
    public void setAnchors(WindowView<?> window, @Nullable Anchors anchors) {
        if (anchors == null) {
            this.anchorsByWindow.remove(window);
        } else {
            this.anchorsByWindow.put(window, anchors);
        }
        applyAnchors(window);
    }

    @Override
    public @Nullable Anchors getAnchors(WindowView<?> window) {
        return this.anchorsByWindow.get(window);
    }

    @Override
    public void arrangeWindows(WindowArrangement arrangement) {
        if (this.windows.isEmpty()) {
            return;
        }

        // anchored windows are placed by the container, so only the floating ones are arranged
        List<WindowView<?>> windowsByZOder = getWindowsByZOrder().stream()
                .filter(w -> getAnchors(w) == null)
                .toList();
        if (windowsByZOder.isEmpty()) {
            return;
        }

        var stackPane = getStackPane().get();
        List<WindowBounds> bounds = switch (arrangement) {
            case CASCADE -> cascade(stackPane.getWidth(), stackPane.getHeight(), windowsByZOder.size());
            case TILE_VERTICAL -> tileVertical(stackPane.getWidth(), stackPane.getHeight(), windowsByZOder.size());
            case TILE_HORIZONTAL -> tileHorizontal(stackPane.getWidth(), stackPane.getHeight(), windowsByZOder.size());
            case TILE_GRID -> tileGrid(stackPane.getWidth(), stackPane.getHeight(), windowsByZOder.size());
            default -> throw new AssertionError();
        };

        this.animationEnabled = false;
        for (var i = 0; i < bounds.size(); i++) {
            var bound = bounds.get(i);
            var window = windowsByZOder.get(i);
            if (window.getViewModel() instanceof FrameWindowViewModel<?> frame) {
                if (frame.isMaximized()) {
                    frame.setMaximized(false);
                }
                if (frame.isMinimized()) {
                    frame.setMinimized(false);
                }
            }
            window.getNode().setLayoutX(bound.x);
            window.getNode().setLayoutY(bound.y);
            window.getViewModel().setWidth(bound.width);
            window.getViewModel().setHeight(bound.height);
        }
        this.animationEnabled = true;
    }

    @Override
    public void alignWindow(WindowView<?> window, WindowPosition pos, double xOffset, double yOffset) {
        var sp = getStackPane().get();
        sp.applyCss();
        sp.layout();
        var coordinates = WindowPositionResolver.resolve(pos,
                sp.getWidth() - sp.getPadding().getLeft() - sp.getPadding().getRight(),
                sp.getHeight() - sp.getPadding().getTop() - sp.getPadding().getBottom(),
                window.getNode().getWidth(), window.getNode().getHeight());
        window.getViewModel().setX(Math.round(coordinates.getX() + xOffset));
        window.getViewModel().setY(Math.round(coordinates.getY() + yOffset));
    }

    @Override
    public void alignWindowToStage(WindowView<?> window, WindowPosition pos,
            double xOffset, double yOffset) {
        var sp = getStackPane().get();
        var scene = sp.getScene();
        if (scene == null || !(scene.getWindow() instanceof Stage stage)) {
            throw new IllegalStateException("StackPane is not attached to a Stage");
        }
        sp.applyCss();
        sp.layout();

        // StackPane position in scene coordinates
        var spOriginInScene = sp.localToScene(0, 0);
        double spOffsetX = spOriginInScene.getX();
        double spOffsetY = spOriginInScene.getY();

        double spWidth = sp.getWidth() - sp.getPadding().getLeft() - sp.getPadding().getRight();
        double spHeight = sp.getHeight() - sp.getPadding().getTop() - sp.getPadding().getBottom();

        // resolve position relative to Stage/Scene bounds
        var coordinates = WindowPositionResolver.resolve(pos,
                scene.getWidth(), scene.getHeight(),
                window.getNode().getWidth(), window.getNode().getHeight());

        // convert from Scene coords to StackPane-local coords
        double x = coordinates.getX() - spOffsetX + xOffset;
        double y = coordinates.getY() - spOffsetY + yOffset;

        // clamp to StackPane bounds — not always achievable relative to Stage
        x = Math.max(0, Math.min(x, spWidth - window.getNode().getWidth()));
        y = Math.max(0, Math.min(y, spHeight - window.getNode().getHeight()));

        window.getViewModel().setX(Math.round(x));
        window.getViewModel().setY(Math.round(y));
    }

    @Override
    public void addDialog(DialogView<?> dialog) {
        addWindow(dialog);
        Runnable aligner = () -> alignWindowToStage(dialog, WindowPosition.CENTER, 0, DIALOG_Y_OFFSET);
        if (dialog.getViewModel().isVisible()) {
            aligner.run();
        } else {
            Objects.requireNonNull(getWindowPane(dialog)).aligner = aligner;
        }
    }

    @Override
    public void updateWindow(WindowView<?> windowView) {
        reorderAll();
    }

    @Override
    public void maximizeWindow(WindowView<?> window) {
        var restoreInfo = restoreInfosByWindow.get(window);
        if (restoreInfo != null) { // from minimized
            restoreInfo.state = SpecialState.MAXIMIZED;
            setMinimized(window, false);
        } else {
            createAndSaveRestoreInfo(SpecialState.MAXIMIZED, window);
            AnchorPane.clearConstraints(window.getNode());
        }
        var n = window.getNode();
        var from = new WindowBounds(n.getLayoutX(), n.getLayoutY(), n.getWidth(), n.getHeight());
        var sp = getStackPane().get();
        var width = sp.getWidth() - sp.getPadding().getRight() - sp.getPadding().getLeft();
        var height = sp.getHeight() - sp.getPadding().getTop() - sp.getPadding().getBottom();
        var to = new WindowBounds(0, 0, width, height);
        Runnable onFinished = () -> {
            n.setMaxSize(Region.USE_COMPUTED_SIZE, Region.USE_COMPUTED_SIZE);
            n.setMinSize(Region.USE_COMPUTED_SIZE, Region.USE_COMPUTED_SIZE);
            AnchorPane.setTopAnchor(n, 0.0);
            AnchorPane.setRightAnchor(n, 0.0);
            AnchorPane.setBottomAnchor(n, 0.0);
            AnchorPane.setLeftAnchor(n, 0.0);
        };
        if (animationEnabled) {
            animateMaximize(n, from, to, onFinished);
        } else {
            n.setLayoutX(to.x);
            n.setLayoutX(to.y);
            onFinished.run();
        }
        setMaximized(window, true);
    }

    @Override
    public void minimizeWindow(WindowView<?> window) {
        var restoreInfo = restoreInfosByWindow.get(window);
        if (restoreInfo != null) { // from maximized
            AnchorPane.clearConstraints(window.getNode());
            restoreInfo.state = SpecialState.MINIMIZED;
            setMaximized(window, false);
        } else {
            createAndSaveRestoreInfo(SpecialState.MINIMIZED, window);
            AnchorPane.clearConstraints(window.getNode());
        }
        var allMinimizedWindowBounds = this.windows.stream()
                .filter(w -> w != window && w.getViewModel() instanceof FrameWindowViewModel<?> f && f.isMinimized())
                .map(w -> {
                    var n = w.getNode();
                    return new WindowBounds(n.getLayoutX(), n.getLayoutY(), n.getWidth(), n.getHeight());
                })
                .toList();
        var width = getMinimizedWindowWidth();
        var height = getTitleBarHeight(window);
        var sp = getStackPane().get();
        var windowBounds = findFirstFreeSlot(allMinimizedWindowBounds, sp.getWidth(), sp.getHeight(), width, height);
        var n = window.getNode();
        if (this.animationEnabled) {
            var from = new WindowBounds(n.getLayoutX(), n.getLayoutY(), n.getWidth(), n.getHeight());
            animateMinimize(n, from, windowBounds, MinimizeDirection.TO_SLOT, null);
        } else {
            n.setLayoutX(windowBounds.x);
            n.setLayoutY(windowBounds.y);
            n.setMaxSize(windowBounds.width, windowBounds.height);
            n.setMinSize(windowBounds.width, windowBounds.height);
        }
        setMinimized(window, true);
    }

    @Override
    public void restoreWindow(WindowView<?> window) {
        var info = this.restoreInfosByWindow.remove(window);
        if (info != null) {
            if (info.state == SpecialState.MAXIMIZED) {
                AnchorPane.clearConstraints(window.getNode());
            }
            var restoredBounds = restoreBounds(info.bounds);
            // the anchors of the window are applied again as soon as it has got its normal bounds back
            Runnable reanchor = () -> applyAnchors(window);
            if (this.animationEnabled) {
                var n = window.getNode();
                var from = new WindowBounds(n.getLayoutX(), n.getLayoutY(), n.getWidth(), n.getHeight());
                if (info.state == SpecialState.MAXIMIZED) {
                    animateMaximize(n, from, restoredBounds, reanchor);
                } else {
                    animateMinimize(n, from, restoredBounds, MinimizeDirection.FROM_SLOT, reanchor);
                }
            } else {
                window.getNode().setLayoutX(restoredBounds.x);
                window.getNode().setLayoutY(restoredBounds.y);
                window.getViewModel().setWidth(restoredBounds.width);
                window.getViewModel().setHeight(restoredBounds.height);
                reanchor.run();
            }
            if (info.state == SpecialState.MAXIMIZED) {
                setMaximized(window, false);
            } else {
                setMinimized(window, false);
            }
        }
    }

    protected void deactivateAllWindows(@Nullable WindowView<?> exclude) {
        for (var window : windows) {
            if (window.getViewModel().isActive() && window != exclude) {
                window.getViewModel().setActive(false);
                break;
            }
        }
    }

    protected void activateWindow(WindowView<?> window) {
        if (!window.getViewModel().isActive()) {
            window.getViewModel().setActive(true);
        }
    }

    protected double getTitleBarHeight(WindowView<?> window) {
        if (window instanceof AbstractFrameWindowView<?> windowView) {
            return windowView.getTitleBar().getHeight() + windowView.getWindowBox().getPadding().getBottom()
                    + windowView.getWindowBox().getPadding().getTop();
        }
        return -1;
    }

    protected void setMaximized(WindowView<?> window, boolean maximized) {
        if (window instanceof AbstractFrameWindowView<?> windowView) {
            windowView.onMaximized(maximized);
        }
    }

    protected void setMinimized(WindowView<?> window, boolean minimized) {
        if (window instanceof AbstractFrameWindowView<?> windowView) {
            windowView.onMinimized(minimized);
        }
    }

    protected Supplier<StackPane> getStackPane() {
        return stackPane;
    }

    protected EventHandler<Event> getEventBlocker() {
        return eventBlocker;
    }

    protected abstract void onContainerBlocked(boolean blocked);

    protected void onModalAdded() {
        if (modalCount == 0) {
            this.containerBlocked = true;
            onContainerBlocked(this.containerBlocked);
        }
        modalCount++;
    }

    protected void onModalRemoved() {
        modalCount--;
        if (modalCount == 0) {
            this.containerBlocked = false;
            onContainerBlocked(this.containerBlocked);
        }
    }

    double getMinimizedWindowWidth() {
        return MINIMIZED_WINDOW_WIDTH;
    }

    void onStageUnfocused() {
        deactivateAllWindows(null);
    }

    void onFocusedComponentChanged(ParentView<?> component) {
        findComponentWindow(component, getStackPane().get()).ifPresent(w -> {
            if (!w.getViewModel().isActive()) {
                deactivateAllWindows(null);
                activateWindow(w);
                w.getNode().getParent().toFront();
            }
            reorderAll();
        });
    }

    private void createAndSaveRestoreInfo(SpecialState state, WindowView<?> window) {
        var n = window.getNode();
        var bounds = new WindowBounds(n.getLayoutX(), n.getLayoutY(), n.getWidth(), n.getHeight());
        var info = new RestoreInfo(state, bounds);
        this.restoreInfosByWindow.put(window, info);
    }

    private void onWindowShown(WindowView<?> window) {
        var bgPane = getWindowPane(window);
        if (bgPane != null) {
            bgPane.setVisible(true);
            bgPane.setManaged(true);
            // the place beside a rectangle depends on the size of the window, which is known only now
            bgPane.requestLayout();
            // a window shown again comes to the top, as a new one does
            bgPane.toFront();
        }
        if (isModal(window)) {
            onModalAdded();
        }
        // The pending action (centering a dialog) needs the window to be laid out, so it runs after the pane is shown.
        // It runs once, on the first show: when the window is shown again, it stays where it is.
        if (bgPane != null && bgPane.aligner != null) {
            var aligner = bgPane.aligner;
            bgPane.aligner = null;
            aligner.run();
        }
        reorderAll();
        // Only a modal window takes the focus itself, as it blocks everything else; the client calls requestFocus() to
        // give the focus to any other window, a popup included, or the user clicks it.
        if (isModal(window)) {
            focusLast();
        }
    }

    private void onWindowHidden(WindowView<?> window) {
        var bgPane = getWindowPane(window);
        if (bgPane != null) {
            bgPane.setVisible(false);
            bgPane.setManaged(false);
        }
        if (isModal(window)) {
            onModalRemoved();
        }
        reorderAll();
        if (!(window instanceof PopupView<?>)) {
            focusLast();
        }
    }

    private void applyAnchors(WindowView<?> window) {
        // a window that is not added yet has no pane, and a maximized or minimized one is placed by the manager
        if (getWindowPane(window) == null || this.restoreInfosByWindow.containsKey(window)) {
            return;
        }
        var anchors = this.anchorsByWindow.get(window);
        var node = window.getNode();
        var pane = Objects.requireNonNull(getWindowPane(window));
        var edges = anchors instanceof EdgeAnchors edgeAnchors ? edgeAnchors : null;
        AnchorPane.setTopAnchor(node, edges == null ? null : edges.getTop());
        AnchorPane.setRightAnchor(node, edges == null ? null : edges.getRight());
        AnchorPane.setBottomAnchor(node, edges == null ? null : edges.getBottom());
        AnchorPane.setLeftAnchor(node, edges == null ? null : edges.getLeft());
        pane.boundsAnchors = anchors instanceof BoundsAnchors boundsAnchors ? boundsAnchors : null;
        pane.requestLayout();
    }

    private void doAddWindow(WindowView<?> windowView, boolean modal) {
        //for every node a bg pane is created
        var bgPane = new WindowPane(windowView.getNode());
        bgPane.visibilityListener = (ov, oldV, newV) -> {
            if (newV) {
                onWindowShown(windowView);
            } else {
                onWindowHidden(windowView);
            }
        };
        windowView.getViewModel().visibleProperty().addListener(bgPane.visibilityListener);
        // the pane is shown by onWindowShown(), the same way as when the window becomes visible later
        bgPane.setVisible(false);
        bgPane.setManaged(false);
        if (!modal) {
            // Do not use setMouseTransparent(true) here — it propagates to all children, making them unresponsive to
            // mouse events regardless of their own settings. Instead, disable bounds-based picking so the pane itself
            // does not consume mouse events, while children remain fully interactive.
            bgPane.setPickOnBounds(false);
        }
        getStackPane().get().getChildren().add(bgPane);
        applyAnchors(windowView);
        if (windowView.getViewModel().isVisible()) {
            onWindowShown(windowView);
        }
    }

    private void doRemoveWindow(WindowView<?> windowView, boolean modal) {
        var bgPane = getWindowPane(windowView);
        if (bgPane != null && bgPane.visibilityListener != null) {
            windowView.getViewModel().visibleProperty().removeListener(bgPane.visibilityListener);
        }
        // an invisible window took no part in z-order, focus and modality, so its removal changes none of them
        var visible = windowView.getViewModel().isVisible();
        getStackPane().get().getChildren().remove(windowView.getNode().getParent());
        if (modal && visible) {
            onModalRemoved();
        }
        if (visible) {
            reorderAll();
            if (!(windowView instanceof PopupView<?>)) {
                focusLast();
            }
        }
    }

    private void focusLast() {
        // popups never take the focus automatically
        if (this.lastWindow != null) {
            // there is a time gap, if a window is activated by focus, so it looks very stange
            // that's why we do manual activation here
            deactivateAllWindows(this.lastWindow);
            activateWindow(this.lastWindow);
            this.lastWindow.requestFocus();
        }
    }

    private void reorderPopups() {
        for (var popup : windows) {
            if (popup instanceof PopupView<?> && popup.getViewModel().isVisible()) {
                var pane = getWindowPane(popup);
                if (pane != null) {
                    pane.toFront();
                }
            }
        }
    }

    private @Nullable ChildView<?> getLastModal() {
        if (this.lastWindow != null && isModal(this.lastWindow)) {
            return this.lastWindow;
        }
        return null;
    }

    /**
     * Tells whether the event is aimed at a visible popup shown above the last modal component. Such a popup belongs
     * to the modal component, as a palette opened from a modal dialog does, so it stays usable.
     */
    private boolean isEventTargetInsidePopupAboveModal(Event event) {
        ChildView<?> modalComponent = getLastModal();
        if (!(modalComponent instanceof WindowView<?> modalWindow) || !windows.contains(modalWindow)) {
            return false;
        }
        for (var above : windows.subList(windows.indexOf(modalWindow) + 1, windows.size())) {
            if (above instanceof PopupView<?> && above.getViewModel().isVisible()
                    && isEventTargetInside(event, above.getNode())) {
                return true;
            }
        }
        return false;
    }

    private boolean isEventTargetInsideModal(Event event) {
        ChildView<?> modalComponent = getLastModal();
        return modalComponent != null && isEventTargetInside(event, modalComponent.getNode());
    }

    private boolean isEventTargetInside(Event event, Object node) {
        if (event.getTarget() instanceof Node target) {
            Node current = target;
            while (current != null) {
                if (current == node) {
                    return true;
                }
                current = current.getParent();
            }
        }
        return false;
    }

    /**
     * Returns the visible popups that hide themselves, in z-order from the lowest to the topmost.
     */
    private List<PopupView<?>> getAutoHidePopups() {
        var result = new ArrayList<PopupView<?>>();
        for (var window : windows) {
            if (window instanceof PopupView<?> popup && popup.getViewModel().isVisible()
                    && popup.getViewModel().isAutoHide()) {
                result.add(popup);
            }
        }
        return result;
    }

    /**
     * Hides the auto-hiding popups the event happened outside of; a popup is not hidden by an event inside it or
     * inside a popup above it, which may have been opened from it.
     *
     * @param topmostOnly whether to hide only the topmost of them, for an event that has no place, like a key press
     * @return whether a popup has been hidden
     */
    private boolean hideAutoHidePopups(Event event, boolean topmostOnly) {
        var popups = getAutoHidePopups();
        if (popups.isEmpty()) {
            return false;
        }
        if (topmostOnly) {
            popups.getLast().getViewModel().setVisible(false);
            return true;
        }
        var hidden = false;
        for (var popup : popups) {
            var inside = false;
            for (var above : windows.subList(windows.indexOf(popup), windows.size())) {
                if (above instanceof PopupView<?> && above.getViewModel().isVisible()
                        && isEventTargetInside(event, above.getNode())) {
                    inside = true;
                    break;
                }
            }
            if (!inside) {
                popup.getViewModel().setVisible(false);
                hidden = true;
            }
        }
        return hidden;
    }

    // Z-order:
    // Regular windows
    // Always-on-top windows
    // Modal windows
    // Popups (notifications, tooltips) — always on top of everything
    private void reorderAll() {
        reorderWindows();
        reorderPopups();
    }

    private void reorderWindows() {
        this.lastWindow = null;
        var windows = getWindowsByZOrder();
        List<WindowView<?>> modalWindows = new ArrayList<>();
        for (var w : windows) {
            this.lastWindow = w;
            var bgPane = getWindowPane(w);
            if (w.getViewModel().isAlwaysOnTop()) {
                if (bgPane != null) {
                    bgPane.toFront();
                }
            }
            if (isModal(w) && bgPane != null) {
                modalWindows.add(w);
            }
        }

        for (var w: modalWindows) {
            var bgPane = getWindowPane(w);
            if (bgPane != null) {
                bgPane.toFront();
            }
        }
        if (!modalWindows.isEmpty()) {
            this.lastWindow = modalWindows.getLast();
        }
    }

    private List<WindowView<?>> getWindowsByZOrder() {
        return getStackPane().get().getChildren().stream()
                .filter(n -> n.getClass() == WindowPane.class)
                .map(WindowPane.class::cast)
                .<WindowView<?>>map(n -> (WindowView<?>) ViewUtils.getView(n.getChildren().get(0)))
                .filter(w -> !(w instanceof PopupView<?>) && w.getViewModel().isVisible())
                .toList();
    }

    /**
     * Restores window bounds after unmaximizing, adjusting position and size to fit within the current container
     * dimensions.
     *
     * <p>The algorithm:
     * <ol>
     *   <li>If the window fits at its saved position — restore as-is.</li>
     *   <li>If the window fits but is out of bounds — clamp position to container edges.</li>
     *   <li>If the window is larger than the container — clamp size to container, position to 0.</li>
     * </ol>
     *
     * @param saved     the window bounds saved before maximizing
     * @param container the current container dimensions
     * @return corrected bounds that fit within the container
     */
    private WindowBounds restoreBounds(WindowBounds saved) {
        double containerWidth  = getStackPane().get().getWidth();
        double containerHeight = getStackPane().get().getHeight();

        double width  = Math.min(saved.width(),  containerWidth);
        double height = Math.min(saved.height(), containerHeight);

        double x = Math.max(0, Math.min(saved.x(), containerWidth  - width));
        double y = Math.max(0, Math.min(saved.y(), containerHeight - height));

        return new WindowBounds(x, y, width, height);
    }
}
