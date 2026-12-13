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

package com.techsenger.shellfx.devtools.i18n;

import com.techsenger.shellfx.base.i18n.TextBundle;
import com.techsenger.shellfx.base.i18n.TextKey;

/**
 * The bundle of the texts of the module: the keys of its texts. The texts of a package are grouped in the
 * class named after it, the texts of no single package are the constants of this class.
 *
 * @author Pavel Castornii
 */
public final class DevtoolsBundle implements TextBundle {

    /**
     * The texts of the {@code component} package.
     */
    public static final class Component {

        public static final TextKey TITLE = new TextKey(DevtoolsBundle.class, "component.title");

        public static final TextKey INSPECTOR_DIALOG_TITLE =
                new TextKey(DevtoolsBundle.class, "component.inspectorDialogTitle");

        public static final TextKey NAME = new TextKey(DevtoolsBundle.class, "component.name");

        public static final TextKey CLASS = new TextKey(DevtoolsBundle.class, "component.class");

        public static final TextKey INTERFACES = new TextKey(DevtoolsBundle.class, "component.interfaces");

        public static final TextKey NAME_UUID = new TextKey(DevtoolsBundle.class, "component.nameUuid");

        public static final TextKey PROPERTY_CLASS_INTERFACE =
                new TextKey(DevtoolsBundle.class, "component.propertyClassInterface");

        private Component() {
            // empty
        }
    }

    /**
     * The texts of the {@code environment} package.
     */
    public static final class Environment {

        public static final TextKey TITLE = new TextKey(DevtoolsBundle.class, "environment.title");

        public static final TextKey PROPERTY_DIALOG_TITLE =
                new TextKey(DevtoolsBundle.class, "environment.propertyDialogTitle");

        public static final TextKey VARIABLES = new TextKey(DevtoolsBundle.class, "environment.variables");

        public static final TextKey PLATFORM = new TextKey(DevtoolsBundle.class, "environment.platform");

        public static final TextKey SYSTEM_PROPERTIES =
                new TextKey(DevtoolsBundle.class, "environment.systemProperties");

        private Environment() {
            // empty
        }
    }

    /**
     * The texts of the {@code event} package.
     */
    public static final class Event {

        public static final TextKey TITLE = new TextKey(DevtoolsBundle.class, "event.title");

        public static final TextKey START_STOP = new TextKey(DevtoolsBundle.class, "event.startStop");

        public static final TextKey CLEAR = new TextKey(DevtoolsBundle.class, "event.clear");

        public static final TextKey TOGGLE_FILTER = new TextKey(DevtoolsBundle.class, "event.toggleFilter");

        public static final TextKey SELECTED_NODE_ONLY = new TextKey(DevtoolsBundle.class, "event.selectedNodeOnly");

        public static final TextKey MATCHED_TOTAL = new TextKey(DevtoolsBundle.class, "event.matchedTotal");

        public static final TextKey TYPES = new TextKey(DevtoolsBundle.class, "event.types");

        public static final TextKey STATISTICS = new TextKey(DevtoolsBundle.class, "event.statistics");

        public static final TextKey SELECT_ALL = new TextKey(DevtoolsBundle.class, "event.selectAll");

        public static final TextKey DESELECT_ALL = new TextKey(DevtoolsBundle.class, "event.deselectAll");

        public static final TextKey MESSAGE = new TextKey(DevtoolsBundle.class, "event.message");

        private Event() {
            // empty
        }
    }

    /**
     * The texts of the {@code node} package.
     */
    public static final class Node {

        public static final TextKey PROPERTY_EDITOR_TITLE =
                new TextKey(DevtoolsBundle.class, "node.propertyEditorTitle");

        public static final TextKey NODES_TITLE = new TextKey(DevtoolsBundle.class, "node.nodesTitle");

        public static final TextKey PROPERTY_VIEWER_TITLE =
                new TextKey(DevtoolsBundle.class, "node.propertyViewerTitle");

        public static final TextKey PROPERTIES = new TextKey(DevtoolsBundle.class, "node.properties");

        public static final TextKey CSS_PROPERTY = new TextKey(DevtoolsBundle.class, "node.cssProperty");

        public static final TextKey VIEW = new TextKey(DevtoolsBundle.class, "node.view");

        public static final TextKey EDIT = new TextKey(DevtoolsBundle.class, "node.edit");

        public static final TextKey CANCEL = new TextKey(DevtoolsBundle.class, "node.cancel");

        public static final TextKey OK = new TextKey(DevtoolsBundle.class, "node.ok");

        public static final TextKey APPLY_FAILED = new TextKey(DevtoolsBundle.class, "node.applyFailed");

        private Node() {
            // empty
        }
    }

    /**
     * The texts of the {@code shared} package.
     */
    public static final class Shared {

        public static final TextKey REFRESH = new TextKey(DevtoolsBundle.class, "shared.refresh");

        private Shared() {
            // empty
        }
    }

    /**
     * The texts of the {@code stylesheet} package.
     */
    public static final class Stylesheet {

        public static final TextKey TITLE = new TextKey(DevtoolsBundle.class, "stylesheet.title");

        private Stylesheet() {
            // empty
        }
    }

    public static final TextKey SELECT_NODE = new TextKey(DevtoolsBundle.class, "selectNode");

    public static final TextKey TOGGLE_SELECTION = new TextKey(DevtoolsBundle.class, "toggleSelection");

    public static final TextKey OPTIONS = new TextKey(DevtoolsBundle.class, "options");

    public static final TextKey PROPERTY = new TextKey(DevtoolsBundle.class, "property");

    public static final TextKey VALUE = new TextKey(DevtoolsBundle.class, "value");

    public static final TextKey STATE = new TextKey(DevtoolsBundle.class, "state");

    private DevtoolsBundle() {
        // empty
    }
}
