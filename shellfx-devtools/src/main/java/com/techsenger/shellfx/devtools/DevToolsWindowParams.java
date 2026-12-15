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

import com.techsenger.shellfx.core.ShellContextAccess;
import com.techsenger.shellfx.core.window.FrameWindowParams;
import com.techsenger.shellfx.core.window.WindowType;
import java.util.Objects;

/**
 *
 * @author Pavel Castornii
 */
public class DevToolsWindowParams extends FrameWindowParams {

    public DevToolsWindowParams(DevToolsWindowConfig config, ShellContextAccess contextAccess) {
        super(config, contextAccess, WindowType.TOP_LEVEL, false);
    }

    @Override
    public DevToolsWindowConfig getConfig() {
        return (DevToolsWindowConfig) super.getConfig();
    }

    @Override
    public void validate() {
        super.validate();
        Objects.requireNonNull(getConfig());
    }
}
