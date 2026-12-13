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

import com.techsenger.connectorfx.Connector;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.settings.ShellSettings;
import com.techsenger.shellfx.layout.tabhost.TabHostParams;
import java.util.Objects;

/**
 *
 * @author Pavel Castornii
 */
public class DevToolsTabDockParams extends TabHostParams {

    private final DevToolsHostType hostType;

    private final ShellSettings settings;

    private final Connector connector;

    private final int shellWindowUid;

    public DevToolsTabDockParams(DevToolsTabDockConfig config, BundleRegistry bundleRegistry, DevToolsHostType hostType,
            ShellSettings settings, Connector connector, int shellWindowUid) {
        super(config, bundleRegistry);
        this.hostType = hostType;
        this.settings = settings;
        this.connector = connector;
        this.shellWindowUid = shellWindowUid;
    }

    public DevToolsHostType getHostType() {
        return hostType;
    }

    public ShellSettings getSettings() {
        return settings;
    }

    public Connector getConnector() {
        return connector;
    }

    public int getShellWindowUid() {
        return shellWindowUid;
    }

    @Override
    public DevToolsTabDockConfig getConfig() {
        return (DevToolsTabDockConfig) super.getConfig();
    }

    @Override
    public void validate() {
        super.validate();
        Objects.requireNonNull(hostType);
        Objects.requireNonNull(settings);
        Objects.requireNonNull(getConfig());
        Objects.requireNonNull(connector);
    }
}
