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

package com.techsenger.shellfx.storage.recent;

import com.techsenger.shellfx.storage.base.RecentStorage;
import com.techsenger.shellfx.storage.base.spi.RecentStorageService;

/**
 * Contributes the single {@link DefaultRecentStorage} instance to the file storage registry. The instance is static,
 * not per provider instance (the service loader creates a new one at every load), so the application can reach it
 * to restore, save and configure it. The static state is per class loader, which is what a module layer is.
 *
 * @author Pavel Castornii
 */
public final class RecentStorageProvider implements RecentStorageService {

    private static final DefaultRecentStorage INSTANCE = new DefaultRecentStorage();

    /**
     * Returns the instance that the registry gets from the service.
     *
     * @return the recent storage, the same for every call
     */
    public static DefaultRecentStorage getInstance() {
        return INSTANCE;
    }

    @Override
    public RecentStorage getStorage() {
        return INSTANCE;
    }
}
