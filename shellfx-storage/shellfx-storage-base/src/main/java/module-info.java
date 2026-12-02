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

module com.techsenger.shellfx.storage.base {
    requires org.slf4j;
    requires com.techsenger.annotations;
    requires com.techsenger.toolkit.core;
    requires com.techsenger.shellfx.base;
    requires com.techsenger.drivekit.core;
    requires dev.dirs;
    requires javafx.base;
    requires org.apache.tika.core;
    requires java.sql; // Tika uses java.sql.SQLException
    requires org.yaml.snakeyaml;

    exports com.techsenger.shellfx.storage.base;
    exports com.techsenger.shellfx.storage.base.async;
    exports com.techsenger.shellfx.storage.base.registries;
    exports com.techsenger.shellfx.storage.base.spi;

    uses com.techsenger.shellfx.storage.base.spi.SystemStorageService;
    uses com.techsenger.shellfx.storage.base.spi.RecentStorageService;
    uses com.techsenger.shellfx.storage.base.spi.CustomStorageService;
}
