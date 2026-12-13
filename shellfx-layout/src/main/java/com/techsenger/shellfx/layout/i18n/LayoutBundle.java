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

package com.techsenger.shellfx.layout.i18n;

import com.techsenger.shellfx.base.i18n.TextBundle;
import com.techsenger.shellfx.base.i18n.TextKey;

/**
 * The bundle of the texts of the module: the keys of its texts. The texts of a package are grouped in the
 * class named after it, the texts of no single package are the constants of this class.
 *
 * @author Pavel Castornii
 */
public final class LayoutBundle implements TextBundle {

    /**
     * The texts of the {@code dockhost} package.
     */
    public static final class DockHost {

        public static final TextKey MINIMIZE = new TextKey(LayoutBundle.class, "dockHost.minimize");

        public static final TextKey CLOSE = new TextKey(LayoutBundle.class, "dockHost.close");

        private DockHost() {
            // empty
        }
    }

    /**
     * The texts of the {@code pagehost} package.
     */
    public static final class PageHost {

        public static final TextKey BACK = new TextKey(LayoutBundle.class, "pageHost.back");

        public static final TextKey FORWARD = new TextKey(LayoutBundle.class, "pageHost.forward");

        private PageHost() {
            // empty
        }
    }

    /**
     * The texts of the {@code tabhost} package.
     */
    public static final class TabHost {

        public static final TextKey CLOSE_TAB = new TextKey(LayoutBundle.class, "tabHost.closeTab");

        public static final TextKey CLOSE_ALL_TABS = new TextKey(LayoutBundle.class, "tabHost.closeAllTabs");

        public static final TextKey CLOSE_OTHER_TABS = new TextKey(LayoutBundle.class, "tabHost.closeOtherTabs");

        public static final TextKey CLOSE_TABS_TO_RIGHT = new TextKey(LayoutBundle.class, "tabHost.closeTabsToRight");

        public static final TextKey CLOSE_TABS_TO_LEFT = new TextKey(LayoutBundle.class, "tabHost.closeTabsToLeft");

        private TabHost() {
            // empty
        }
    }

    private LayoutBundle() {
        // empty
    }
}
