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

package com.techsenger.shellfx.demo.i18n;

import com.techsenger.shellfx.base.i18n.TextBundle;
import com.techsenger.shellfx.base.i18n.TextKey;

/**
 * The bundle of the texts of the module: the keys of its texts. The texts of a package are grouped in the
 * class named after it, the texts of no single package are the constants of this class.
 *
 * @author Pavel Castornii
 */
public final class DemoBundle implements TextBundle {

    /**
     * The texts of the {@code area} package.
     */
    public static final class Area {

        public static final TextKey EXTRA_MENU = new TextKey(DemoBundle.class, "area.extraMenu");

        public static final TextKey FOO_DISABLED = new TextKey(DemoBundle.class, "area.fooDisabled");

        public static final TextKey BAR_INCLUDED = new TextKey(DemoBundle.class, "area.barIncluded");

        public static final TextKey BAR_DISABLED = new TextKey(DemoBundle.class, "area.barDisabled");

        public static final TextKey SHELL = new TextKey(DemoBundle.class, "area.shell");

        public static final TextKey TAB = new TextKey(DemoBundle.class, "area.tab");

        public static final TextKey NESTED_DIALOGS = new TextKey(DemoBundle.class, "area.nestedDialogs");

        public static final TextKey NESTED_POPUPS = new TextKey(DemoBundle.class, "area.nestedPopups");

        public static final TextKey USER_PERMISSIONS = new TextKey(DemoBundle.class, "area.userPermissions");

        public static final TextKey CREATE = new TextKey(DemoBundle.class, "area.create");

        public static final TextKey MOVE = new TextKey(DemoBundle.class, "area.move");

        public static final TextKey MINIMIZE = new TextKey(DemoBundle.class, "area.minimize");

        private Area() {
            // empty
        }
    }

    /**
     * The texts of the {@code browser} package.
     */
    public static final class Browser {

        public static final TextKey LABEL = new TextKey(DemoBundle.class, "browser.label");

        private Browser() {
            // empty
        }
    }

    /**
     * The texts of the {@code dialog} package.
     */
    public static final class Dialog {

        public static final TextKey TITLE = new TextKey(DemoBundle.class, "dialog.title");

        public static final TextKey COLOR = new TextKey(DemoBundle.class, "dialog.color");

        public static final TextKey NO_CLOSE_REQUEST = new TextKey(DemoBundle.class, "dialog.noCloseRequest");

        private Dialog() {
            // empty
        }
    }

    /**
     * The texts of the {@code dialogs} package.
     */
    public static final class Dialogs {

        public static final TextKey TITLE = new TextKey(DemoBundle.class, "dialogs.title");

        public static final TextKey TYPE_ADD_BOOKMARK = new TextKey(DemoBundle.class, "dialogs.typeAddBookmark");

        public static final TextKey TYPE_BOOKMARKS = new TextKey(DemoBundle.class, "dialogs.typeBookmarks");

        public static final TextKey TYPE_COLOR_CHOOSER = new TextKey(DemoBundle.class, "dialogs.typeColorChooser");

        public static final TextKey TYPE_COLOR_EYEDROPPER = new TextKey(DemoBundle.class,
                "dialogs.typeColorEyedropper");

        public static final TextKey TYPE_CONFIRMATION = new TextKey(DemoBundle.class, "dialogs.typeConfirmation");

        public static final TextKey TYPE_DEMO = new TextKey(DemoBundle.class, "dialogs.typeDemo");

        public static final TextKey TYPE_EDIT_BOOKMARK = new TextKey(DemoBundle.class, "dialogs.typeEditBookmark");

        public static final TextKey TYPE_ERROR = new TextKey(DemoBundle.class, "dialogs.typeError");

        public static final TextKey TYPE_INFO = new TextKey(DemoBundle.class, "dialogs.typeInfo");

        public static final TextKey TYPE_INFO_LONG = new TextKey(DemoBundle.class, "dialogs.typeInfoLong");

        public static final TextKey TYPE_LONG_TEXT = new TextKey(DemoBundle.class, "dialogs.typeLongText");

        public static final TextKey TYPE_NAME_VALUE = new TextKey(DemoBundle.class, "dialogs.typeNameValue");

        public static final TextKey TYPE_OPEN_FILE = new TextKey(DemoBundle.class, "dialogs.typeOpenFile");

        public static final TextKey TYPE_PAGE = new TextKey(DemoBundle.class, "dialogs.typePage");

        public static final TextKey TYPE_PROGRESS = new TextKey(DemoBundle.class, "dialogs.typeProgress");

        public static final TextKey TYPE_SAVE_FILE = new TextKey(DemoBundle.class, "dialogs.typeSaveFile");

        public static final TextKey TYPE_SAVE_FILE_SLOW = new TextKey(DemoBundle.class, "dialogs.typeSaveFileSlow");

        public static final TextKey TYPE_SELECT_FOLDER = new TextKey(DemoBundle.class, "dialogs.typeSelectFolder");

        public static final TextKey TYPE_TEXT = new TextKey(DemoBundle.class, "dialogs.typeText");

        public static final TextKey TYPE_TEXTS = new TextKey(DemoBundle.class, "dialogs.typeTexts");

        public static final TextKey TYPE_TEXT_CHOICE = new TextKey(DemoBundle.class, "dialogs.typeTextChoice");

        public static final TextKey TYPE_TREE_PAGE = new TextKey(DemoBundle.class, "dialogs.typeTreePage");

        public static final TextKey TYPE_WARNING = new TextKey(DemoBundle.class, "dialogs.typeWarning");

        public static final TextKey WINDOW_NESTED = new TextKey(DemoBundle.class, "dialogs.windowNested");

        public static final TextKey WINDOW_TOP_LEVEL = new TextKey(DemoBundle.class, "dialogs.windowTopLevel");

        public static final TextKey ALL_DONE = new TextKey(DemoBundle.class, "dialogs.allDone");

        public static final TextKey ATTENTION = new TextKey(DemoBundle.class, "dialogs.attention");

        public static final TextKey FAILED_TWICE = new TextKey(DemoBundle.class, "dialogs.failedTwice");

        public static final TextKey SURE = new TextKey(DemoBundle.class, "dialogs.sure");

        public static final TextKey SOME_NAME = new TextKey(DemoBundle.class, "dialogs.someName");

        public static final TextKey SOME_VALUE = new TextKey(DemoBundle.class, "dialogs.someValue");

        public static final TextKey SOME_TEXT = new TextKey(DemoBundle.class, "dialogs.someText");

        public static final TextKey FIRST = new TextKey(DemoBundle.class, "dialogs.first");

        public static final TextKey SECOND = new TextKey(DemoBundle.class, "dialogs.second");

        public static final TextKey THIRD = new TextKey(DemoBundle.class, "dialogs.third");

        public static final TextKey FIRST_LINE = new TextKey(DemoBundle.class, "dialogs.firstLine");

        public static final TextKey SECOND_LINE = new TextKey(DemoBundle.class, "dialogs.secondLine");

        public static final TextKey WORKING = new TextKey(DemoBundle.class, "dialogs.working");

        public static final TextKey NO_BOOKMARKS = new TextKey(DemoBundle.class, "dialogs.noBookmarks");

        private Dialogs() {
            // empty
        }
    }

    /**
     * The texts of the {@code mdi} package.
     */
    public static final class Mdi {

        public static final TextKey LANGUAGES = new TextKey(DemoBundle.class, "mdi.languages");

        public static final TextKey OTHER = new TextKey(DemoBundle.class, "mdi.other");

        public static final TextKey SALES = new TextKey(DemoBundle.class, "mdi.sales");

        public static final TextKey STACKED_SALES = new TextKey(DemoBundle.class, "mdi.stackedSales");

        public static final TextKey PRODUCT = new TextKey(DemoBundle.class, "mdi.product");

        public static final TextKey TEMPERATURE = new TextKey(DemoBundle.class, "mdi.temperature");

        public static final TextKey REVENUE = new TextKey(DemoBundle.class, "mdi.revenue");

        public static final TextKey STACKED_REVENUE = new TextKey(DemoBundle.class, "mdi.stackedRevenue");

        public static final TextKey REGION = new TextKey(DemoBundle.class, "mdi.region");

        public static final TextKey DISTRIBUTION = new TextKey(DemoBundle.class, "mdi.distribution");

        public static final TextKey GROUP = new TextKey(DemoBundle.class, "mdi.group");

        public static final TextKey ALWAYS_ON_TOP = new TextKey(DemoBundle.class, "mdi.alwaysOnTop");

        public static final TextKey RESIZABLE = new TextKey(DemoBundle.class, "mdi.resizable");

        public static final TextKey MINIMIZABLE = new TextKey(DemoBundle.class, "mdi.minimizable");

        public static final TextKey MAXIMIZABLE = new TextKey(DemoBundle.class, "mdi.maximizable");

        public static final TextKey CLOSABLE = new TextKey(DemoBundle.class, "mdi.closable");

        private Mdi() {
            // empty
        }
    }

    /**
     * The texts of the {@code page} package.
     */
    public static final class Page {

        public static final TextKey TAB_TITLE = new TextKey(DemoBundle.class, "page.tabTitle");

        public static final TextKey DIALOG_TITLE = new TextKey(DemoBundle.class, "page.dialogTitle");

        public static final TextKey PAGE = new TextKey(DemoBundle.class, "page.page");

        public static final TextKey TEST = new TextKey(DemoBundle.class, "page.test");

        private Page() {
            // empty
        }
    }

    /**
     * The texts of the {@code popup} package.
     */
    public static final class Popup {

        public static final TextKey TITLE = new TextKey(DemoBundle.class, "popup.title");

        private Popup() {
            // empty
        }
    }

    /**
     * The texts of the {@code registrars} package.
     */
    public static final class Registrars {

        public static final TextKey FILE = new TextKey(DemoBundle.class, "registrars.file");

        public static final TextKey MAIN_TAB = new TextKey(DemoBundle.class, "registrars.mainTab");

        public static final TextKey PAGE_TAB = new TextKey(DemoBundle.class, "registrars.pageTab");

        public static final TextKey TREE_PAGE_TAB = new TextKey(DemoBundle.class, "registrars.treePageTab");

        public static final TextKey DIALOGS = new TextKey(DemoBundle.class, "registrars.dialogs");

        public static final TextKey SETTINGS = new TextKey(DemoBundle.class, "registrars.settings");

        public static final TextKey EXIT = new TextKey(DemoBundle.class, "registrars.exit");

        public static final TextKey EXTRA = new TextKey(DemoBundle.class, "registrars.extra");

        public static final TextKey WINDOW = new TextKey(DemoBundle.class, "registrars.window");

        public static final TextKey CREATE_WINDOWS = new TextKey(DemoBundle.class, "registrars.createWindows");

        public static final TextKey CASCADE = new TextKey(DemoBundle.class, "registrars.cascade");

        public static final TextKey TILE_VERTICALLY = new TextKey(DemoBundle.class, "registrars.tileVertically");

        public static final TextKey TILE_HORIZONTALLY = new TextKey(DemoBundle.class, "registrars.tileHorizontally");

        public static final TextKey TILE_GRID = new TextKey(DemoBundle.class, "registrars.tileGrid");

        public static final TextKey WINDOW_TITLE = new TextKey(DemoBundle.class, "registrars.windowTitle");

        private Registrars() {
            // empty
        }
    }

    /**
     * The texts of the {@code settings} package.
     */
    public static final class Settings {

        public static final TextKey TITLE = new TextKey(DemoBundle.class, "settings.title");

        public static final TextKey THEME = new TextKey(DemoBundle.class, "settings.theme");

        public static final TextKey DENSITY = new TextKey(DemoBundle.class, "settings.density");

        public static final TextKey DENSITY_DEFAULT = new TextKey(DemoBundle.class, "settings.densityDefault");

        public static final TextKey DENSITY_SMALL = new TextKey(DemoBundle.class, "settings.densitySmall");

        public static final TextKey DENSITY_EXTRA_SMALL = new TextKey(DemoBundle.class, "settings.densityExtraSmall");

        private Settings() {
            // empty
        }
    }

    /**
     * The texts of the {@code shared} package.
     */
    public static final class Shared {

        public static final TextKey TAB_TITLE = new TextKey(DemoBundle.class, "shared.tabTitle");

        private Shared() {
            // empty
        }
    }

    /**
     * The texts of the {@code storage} package.
     */
    public static final class Storage {

        public static final TextKey REFINE_FILES = new TextKey(DemoBundle.class, "storage.refineFiles");

        private Storage() {
            // empty
        }
    }

    /**
     * The texts of the {@code styles} package.
     */
    public static final class Styles {

        public static final TextKey TAB_TITLE = new TextKey(DemoBundle.class, "styles.tabTitle");

        public static final TextKey DENSITY_VARIANTS = new TextKey(DemoBundle.class, "styles.densityVariants");

        public static final TextKey DEFAULT_SET = new TextKey(DemoBundle.class, "styles.defaultSet");

        public static final TextKey SMALL_SET = new TextKey(DemoBundle.class, "styles.smallSet");

        public static final TextKey EXTRA_SMALL_SET = new TextKey(DemoBundle.class, "styles.extraSmallSet");

        public static final TextKey ICON_BUTTON = new TextKey(DemoBundle.class, "styles.iconButton");

        public static final TextKey TEXT_BUTTON = new TextKey(DemoBundle.class, "styles.textButton");

        public static final TextKey FIRST_NAME = new TextKey(DemoBundle.class, "styles.firstName");

        public static final TextKey LAST_NAME = new TextKey(DemoBundle.class, "styles.lastName");

        public static final TextKey GENDER = new TextKey(DemoBundle.class, "styles.gender");

        public static final TextKey COUNTRY = new TextKey(DemoBundle.class, "styles.country");

        public static final TextKey BIOGRAPHY = new TextKey(DemoBundle.class, "styles.biography");

        public static final TextKey MALE = new TextKey(DemoBundle.class, "styles.male");

        public static final TextKey FEMALE = new TextKey(DemoBundle.class, "styles.female");

        public static final TextKey SEARCH = new TextKey(DemoBundle.class, "styles.search");

        public static final TextKey ONE = new TextKey(DemoBundle.class, "styles.one");

        public static final TextKey TWO = new TextKey(DemoBundle.class, "styles.two");

        public static final TextKey THREE = new TextKey(DemoBundle.class, "styles.three");

        public static final TextKey FILES = new TextKey(DemoBundle.class, "styles.files");

        public static final TextKey ICON_AND_TEXT = new TextKey(DemoBundle.class, "styles.iconAndText");

        public static final TextKey ICON = new TextKey(DemoBundle.class, "styles.icon");

        public static final TextKey TEXT = new TextKey(DemoBundle.class, "styles.text");

        public static final TextKey ITEM = new TextKey(DemoBundle.class, "styles.item");

        public static final TextKey DEVELOPER = new TextKey(DemoBundle.class, "styles.developer");

        public static final TextKey DESIGNER = new TextKey(DemoBundle.class, "styles.designer");

        public static final TextKey MANAGER = new TextKey(DemoBundle.class, "styles.manager");

        public static final TextKey ANALYST = new TextKey(DemoBundle.class, "styles.analyst");

        public static final TextKey ALICE_BIOGRAPHY = new TextKey(DemoBundle.class, "styles.aliceBiography");

        private Styles() {
            // empty
        }
    }

    public static final TextKey APPLICATION = new TextKey(DemoBundle.class, "application");

    public static final TextKey LANGUAGE = new TextKey(DemoBundle.class, "language");

    public static final TextKey BROWSER = new TextKey(DemoBundle.class, "browser");

    public static final TextKey STYLES_ONLY = new TextKey(DemoBundle.class, "stylesOnly");

    public static final TextKey SHELL_TITLE = new TextKey(DemoBundle.class, "shellTitle");

    public static final TextKey MAIN_TAB_TITLE = new TextKey(DemoBundle.class, "mainTabTitle");

    private DemoBundle() {
        // empty
    }
}
