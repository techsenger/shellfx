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

package com.techsenger.shellfx.layout.dockhost;

import com.techsenger.shellfx.core.area.AbstractAreaViewModel;
import com.techsenger.shellfx.material.RequestSetter;
import com.techsenger.toolkit.fx.value.ObservableSource;
import com.techsenger.toolkit.fx.value.SimpleObservableSource;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Side;
import static javafx.geometry.Side.BOTTOM;
import static javafx.geometry.Side.LEFT;
import static javafx.geometry.Side.RIGHT;

/**
 *
 * @author Pavel Castornii
 */
public class TabPopupViewModel<C extends TabPopupComposer> extends AbstractAreaViewModel<C>
        implements TabPopupPort {

    private final ObservableSource<Double> widthSource = new SimpleObservableSource<>();

    private final ObservableSource<Double> heightSource = new SimpleObservableSource<>();

    private boolean closing;

    private final ChangeListener<Number> centerWidthListener =
            (ov, oldV, newV) -> setWidth(validateWidth(getWidth()));

    private final ChangeListener<Number> centerHeightListener =
            (ov, oldV, newV) -> setHeight(validateHeight(getHeight()));

    public TabPopupViewModel(TabPopupParams params) {
        super(params);
    }

    @Override
    public Side getSide() {
        return getParams().getSide();
    }

    @Override
    public TabPopupPort.ComposerAccess getComposerAccess() {
        return getComposer();
    }

    @Override
    protected TabPopupParams getParams() {
        return (TabPopupParams) super.getParams();
    }

    @Override
    protected TabPopupConfig getConfig() {
        return (TabPopupConfig) super.getConfig();
    }

    @Override
    protected void loadStateFromConfig() {
        super.loadStateFromConfig();
        var config = getConfig();
        setWidth(validateWidth(config.getWidth()));
        setHeight(validateHeight(config.getHeight()));
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        getParams().getDockHost().centerWidthProperty().addListener(centerWidthListener);
        getParams().getDockHost().centerHeightProperty().addListener(centerHeightListener);
    }

    @Override
    protected void postDeinitialize() {
        super.postDeinitialize();
        getParams().getDockHost().centerWidthProperty().removeListener(centerWidthListener);
        getParams().getDockHost().centerHeightProperty().removeListener(centerHeightListener);
    }

    @RequestSetter
    protected void setWidth(double width) {
        widthSource.next(width);
    }

    @RequestSetter
    protected void setHeight(double height) {
        heightSource.next(height);
    }

    boolean isClosing() {
        return closing;
    }

    void setClosing(boolean closing) {
        this.closing = closing;
    }

    ObservableSource<Double> widthSource() {
        return widthSource;
    }

    ObservableSource<Double> heightSource() {
        return heightSource;
    }

    private double validateWidth(double width) {
        var side = getSide();
        var centerWidth = getParams().getDockHost().getCenterWidth();
        if (side == RIGHT || side == LEFT) {
            return Math.min(centerWidth, width);
        } else {
            return centerWidth;
        }
    }

    private double validateHeight(double height) {
        var centerHeight = getParams().getDockHost().getCenterHeight();
        if (getSide() == BOTTOM) {
            return Math.min(centerHeight, height);
        } else {
            return centerHeight;
        }
    }
}
