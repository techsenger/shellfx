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

module com.techsenger.shellfx.base {
    requires com.techsenger.annotations;
    requires com.techsenger.patternfx.core;
    requires org.slf4j;

    exports com.techsenger.shellfx.base.bundle;
    exports com.techsenger.shellfx.base.icon;
    exports com.techsenger.shellfx.base.registries;
    exports com.techsenger.shellfx.base.registrar;
    exports com.techsenger.shellfx.base.registry;
}
