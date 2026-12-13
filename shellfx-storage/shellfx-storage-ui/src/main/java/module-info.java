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

module com.techsenger.shellfx.storage.ui {
    requires com.techsenger.annotations;
    requires com.techsenger.toolkit.core;
    requires com.techsenger.toolkit.fx;
    requires com.techsenger.patternfx.core;
    requires com.techsenger.patternfx.mvvm;
    requires com.techsenger.shellfx.base;
    requires com.techsenger.shellfx.core;
    requires com.techsenger.shellfx.dialogs;
    requires com.techsenger.shellfx.material;
    requires com.techsenger.shellfx.shared;
    requires com.techsenger.shellfx.storage.base;
    requires atlantafx.base;
    requires javafx.controls;
    requires org.slf4j;
    requires com.google.errorprone.annotations;

    exports com.techsenger.shellfx.storage.ui;
    exports com.techsenger.shellfx.storage.ui.bookmark;
    exports com.techsenger.shellfx.storage.ui.chooser;
    exports com.techsenger.shellfx.storage.ui.i18n;
    exports com.techsenger.shellfx.storage.ui.location;
    exports com.techsenger.shellfx.storage.ui.place;
    exports com.techsenger.shellfx.storage.ui.registrars;
    exports com.techsenger.shellfx.storage.ui.slots;
    exports com.techsenger.shellfx.storage.ui.style;
    exports com.techsenger.shellfx.storage.ui.view;
}
