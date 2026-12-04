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

package com.techsenger.shellfx.layout.pagehost;

import com.techsenger.shellfx.core.area.AreaPort;
import com.techsenger.shellfx.core.page.PageContainerPort;
import com.techsenger.shellfx.core.page.PageItem;
import com.techsenger.shellfx.shared.navigation.ReadOnlyNavigationHistory;
import javafx.beans.property.ReadOnlyBooleanProperty;

/**
 * Provides full access to the component's client API.
 *
 * @author Pavel Castornii
 */
public interface PageHostPort extends AreaPort, PageContainerPort {

    interface ComposerAccess extends AreaPort.ComposerAccess, PageContainerPort.ComposerAccess {

    }

    @Override
    ComposerAccess getComposerAccess();

    boolean isFindMode();

    ReadOnlyBooleanProperty findModeProperty();

    /**
     * Returns the pages that have been shown, as a history that can only be read. Its back and forward availability
     * ignores the find mode, unlike that of this host.
     */
    ReadOnlyNavigationHistory<PageItem> getPageHistory();
}
