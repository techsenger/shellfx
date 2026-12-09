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

package com.techsenger.shellfx.devtools;

import com.techsenger.annotations.Nullable;
import com.techsenger.connectorfx.Connector;
import com.techsenger.connectorfx.Highlight;
import com.techsenger.shellfx.core.config.ConfigUtils;
import com.techsenger.shellfx.core.settings.SettingsListener;
import com.techsenger.shellfx.core.settings.ShellSettings;
import com.techsenger.shellfx.layout.dockhost.TabDockComposer;
import com.techsenger.shellfx.layout.dockhost.TabDockViewModel;
import com.techsenger.shellfx.material.theme.Theme;
import com.techsenger.toolkit.fx.color.ColorUtils;
import java.util.List;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/**
 *
 * @author Pavel Castornii
 */
public class DevToolsTabDockViewModel<C extends TabDockComposer> extends TabDockViewModel<C>
        implements DevToolsTabDockPort {

    private final BooleanProperty selectionSelected = new SimpleBooleanProperty();

    private final ShellSettings settings;

    private final Connector connector;

    private final int shellWindowUid;

    private final Selector selector;

    private final SettingsListener settingsListener = this::updateHighlight;

    private @Nullable Theme highlightTheme;

    private DevToolsHostType hostType;

    public DevToolsTabDockViewModel(DevToolsTabDockParams params) {
        super(params);
        this.hostType = params.getHostType();
        this.settings = params.getSettings();
        this.connector = params.getConnector();
        this.shellWindowUid = params.getShellWindowUid();
        this.selector = new Selector(this.connector, getDescriptor().getLogPrefix());
        this.selectionSelected.addListener((ov, oldV, newV) -> this.selector.setSelectionVisible(newV));
    }

    @Override
    public boolean isSelectionSelected() {
        return selectionSelected.get();
    }

    public void setSelectionSelected(boolean selectionSelected) {
        this.selectionSelected.set(selectionSelected);
    }

    @Override
    public BooleanProperty selectionSelectedProperty() {
        return selectionSelected;
    }

    @Override
    public Connector getConnector() {
        return connector;
    }

    @Override
    public Selector getSelector() {
        return this.selector;
    }

    @Override
    public DevToolsHostType getHostType() {
        return hostType;
    }

    public void setHostType(DevToolsHostType hostType) {
        this.hostType = hostType;
        switch (hostType) {
            case SPLIT_SPACE -> {
                setClosable(true);
                setMinimizable(true);
            }
            case WINDOW -> {
                setClosable(false);
                setMinimizable(false);
            }
            case OTHER -> {
                setClosable(true);
                setMinimizable(false);
            }
            default -> throw new AssertionError();
        }
    }

    @Override
    protected DevToolsTabDockParams getParams() {
        return (DevToolsTabDockParams) super.getParams();
    }

    protected void onSelect() {
        var opts = connector.getOptions();
        if (!opts.isInspectMode()) {
            if (!isSelectionSelected()) {
                setSelectionSelected(true);
            }
            this.selector.clearSelection();
            opts.setInspectMode(true); // enable the mode only after clearing selection
        }
    }

    protected void onWindowSelected(int uid) {
        this.selector.selectWindow(uid);
    }

    protected Highlight createHighlight(Theme theme) {
        var pal = theme.getPalette();
        var baseBounds = Highlight.BoundsHighlight.builder()
                .fill(ColorUtils.toHex(pal.getSelectionBgColor()))
                .stroke(ColorUtils.toHex(pal.getSelectionBorderColor()))
                .strokeType("INSIDE")
                .opacity(0.5)
                .strokeDashArray(List.of(3.0, 3.0))
                .build();
        var inParentBounds = Highlight.BoundsHighlight.builder()
                .stroke(ColorUtils.toHex(pal.getSelectionBorderColor()))
                .strokeType("INSIDE")
                .opacity(0.8)
                .build();
        var baseline = Highlight.BaselineHighlight.builder()
                .stroke(ColorUtils.toHex(pal.getSelectionBorderColor()))
                .opacity(0.75)
                .build();
        return new Highlight(baseBounds, baseBounds, inParentBounds, baseline);
    }

    @Override
    protected void postInitialize() {
        // must happen before super.postInitialize(), since it composes the child tabs, and some of them
        // synchronously query the connector/selector while initializing
        setHostType(hostType);
        this.connector.start();
        updateHighlight();
        this.settings.addListener(this.settingsListener);
        // we start with shell window
        this.selector.setSelectedWindowUid(shellWindowUid);
        super.postInitialize();
    }

    @Override
    protected void postDeinitialize() {
        super.postDeinitialize();
        this.connector.stop();
        this.settings.removeListener(this.settingsListener);
    }

    @Override
    protected DevToolsTabDockConfig getConfig() {
        return (DevToolsTabDockConfig) super.getConfig();
    }

    @Override
    protected void loadStateFromConfig() {
        super.loadStateFromConfig();
        setSelectionSelected(getConfig().isSelectionSelected());
    }

    @Override
    protected void observeStateForConfig() {
        super.observeStateForConfig();
        var config = getConfig();
        ConfigUtils.observe(selectionSelected, config, DevToolsTabDockConfig::setSelectionSelected);
    }

    private void updateHighlight() {
        var theme = this.settings.getAppearance().getTheme();
        if (theme == this.highlightTheme) {
            return;
        }
        this.highlightTheme = theme;
        var highlight = createHighlight(theme);
        this.connector.setHighlight(highlight);
    }
}
