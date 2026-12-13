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

import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.devtools.shared.ToolBarParams;
import com.techsenger.shellfx.shared.find.FindTrigger;
import java.util.Objects;

/**
 *
 * @author Pavel Castornii
 */
public class EventToolBarParams extends ToolBarParams {

    public EventToolBarParams(EventToolBarConfig config, BundleRegistry bundleRegistry, FindTrigger findTrigger,
            EventToolBarAwarePort toolBarAware, String findPrompt) {
        super(config, bundleRegistry, findTrigger, toolBarAware, findPrompt);
    }

    @Override
    public EventToolBarAwarePort getToolBarAware() {
        return (EventToolBarAwarePort) super.getToolBarAware();
    }

    @Override
    public EventToolBarConfig getConfig() {
        return (EventToolBarConfig) super.getConfig();
    }

    @Override
    public void validate() {
        super.validate();
        Objects.requireNonNull(getConfig());
    }
}
