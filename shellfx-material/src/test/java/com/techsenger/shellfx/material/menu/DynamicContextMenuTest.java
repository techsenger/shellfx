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

package com.techsenger.shellfx.material.menu;

import com.techsenger.shellfx.test.FxTestSupport;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.stage.Stage;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Tests of {@link DynamicContextMenu}: showing is refused when no item is visible or a condition is false, and the
 * separators around empty groups are hidden. The menu is really shown over a headless window, so the tests look at
 * whether it ended up showing.
 *
 * @author Pavel Castornii
 */
class DynamicContextMenuTest {

    private static Stage owner;

    @BeforeAll
    static void startFx() throws InterruptedException {
        FxTestSupport.start();
        FxTestSupport.runOnFx(() -> {
            owner = new Stage();
            owner.setScene(new Scene(new Group(), 100, 100));
            owner.show();
        });
    }

    @AfterAll
    static void closeOwner() throws InterruptedException {
        FxTestSupport.runOnFx(() -> owner.hide());
    }

    /**
     * Tries to show the menu and tells whether it refused to be shown. A menu that was shown is hidden again.
     */
    private static boolean isShowingRefused(DynamicContextMenu menu) {
        menu.show(owner, 0, 0);
        var shown = menu.isShowing();
        menu.hide();
        return !shown;
    }

    @Test
    void menuWithoutItems_refusesToBeShown() throws InterruptedException {
        FxTestSupport.runOnFx(() -> {
            var menu = new DynamicContextMenu();

            assertThat(isShowingRefused(menu)).isTrue();
        });
    }

    @Test
    void menuWithVisibleItem_isShown() throws InterruptedException {
        FxTestSupport.runOnFx(() -> {
            var menu = new DynamicContextMenu(new MenuItem("a"));

            assertThat(isShowingRefused(menu)).isFalse();
        });
    }

    @Test
    void menuWithOnlyHiddenItemsAndSeparators_refusesToBeShown() throws InterruptedException {
        FxTestSupport.runOnFx(() -> {
            var hidden = new MenuItem("a");
            hidden.setVisible(false);
            var menu = new DynamicContextMenu(hidden, new SeparatorMenuItem());

            assertThat(isShowingRefused(menu)).isTrue();
        });
    }

    @Test
    void visibilityOfItems_isReadEveryTimeTheMenuIsShown() throws InterruptedException {
        FxTestSupport.runOnFx(() -> {
            var item = new MenuItem("a");
            var menu = new DynamicContextMenu(item);
            assertThat(isShowingRefused(menu)).isFalse();

            item.setVisible(false);
            assertThat(isShowingRefused(menu)).isTrue();

            item.setVisible(true);
            assertThat(isShowingRefused(menu)).isFalse();
        });
    }

    @Test
    void falseCondition_refusesShowingAndTrueConditionAllowsIt() throws InterruptedException {
        FxTestSupport.runOnFx(() -> {
            var menu = new DynamicContextMenu(new MenuItem("a"));
            var condition = new SimpleBooleanProperty(false);
            menu.addVisibleCondition(condition);
            assertThat(isShowingRefused(menu)).isTrue();

            condition.set(true);
            assertThat(isShowingRefused(menu)).isFalse();
        });
    }

    @Test
    void trueCondition_doesNotAllowMenuWithoutVisibleItems() throws InterruptedException {
        FxTestSupport.runOnFx(() -> {
            var menu = new DynamicContextMenu();
            menu.addVisibleCondition(new SimpleBooleanProperty(true));

            assertThat(isShowingRefused(menu)).isTrue();
        });
    }

    @Test
    void severalConditions_allMustBeTrue() throws InterruptedException {
        FxTestSupport.runOnFx(() -> {
            var menu = new DynamicContextMenu(new MenuItem("a"));
            var first = new SimpleBooleanProperty(true);
            var second = new SimpleBooleanProperty(false);
            menu.addVisibleCondition(first);
            menu.addVisibleCondition(second);
            assertThat(isShowingRefused(menu)).isTrue();

            second.set(true);
            assertThat(isShowingRefused(menu)).isFalse();

            first.set(false);
            assertThat(isShowingRefused(menu)).isTrue();
        });
    }

    @Test
    void nullValueOfCondition_countsAsFalse() throws InterruptedException {
        FxTestSupport.runOnFx(() -> {
            var menu = new DynamicContextMenu(new MenuItem("a"));
            menu.addVisibleCondition(new SimpleObjectProperty<Boolean>(null));

            assertThat(isShowingRefused(menu)).isTrue();
        });
    }

    @Test
    void removingCondition_makesTheMenuIndependentOfIt() throws InterruptedException {
        FxTestSupport.runOnFx(() -> {
            var menu = new DynamicContextMenu(new MenuItem("a"));
            var condition = new SimpleBooleanProperty(false);
            menu.addVisibleCondition(condition);
            assertThat(isShowingRefused(menu)).isTrue();

            menu.removeVisibleCondition(condition);

            assertThat(isShowingRefused(menu)).isFalse();
        });
    }

    @Test
    void removingUnknownCondition_doesNothing() throws InterruptedException {
        FxTestSupport.runOnFx(() -> {
            var menu = new DynamicContextMenu(new MenuItem("a"));

            menu.removeVisibleCondition(new SimpleBooleanProperty(false));

            assertThat(isShowingRefused(menu)).isFalse();
        });
    }

    @Test
    void addingSameConditionTwice_countsItOnce() throws InterruptedException {
        FxTestSupport.runOnFx(() -> {
            var menu = new DynamicContextMenu(new MenuItem("a"));
            var condition = new SimpleBooleanProperty(false);

            menu.addVisibleCondition(condition);
            menu.addVisibleCondition(condition);
            menu.removeVisibleCondition(condition);

            assertThat(isShowingRefused(menu)).isFalse();
        });
    }

    @Test
    void showingMenu_hidesSeparatorsAroundEmptyGroups() throws InterruptedException {
        FxTestSupport.runOnFx(() -> {
            var hiddenFirst = new MenuItem("a");
            hiddenFirst.setVisible(false);
            var visible = new MenuItem("b");
            var hiddenLast = new MenuItem("c");
            hiddenLast.setVisible(false);
            var firstSeparator = new SeparatorMenuItem();
            var secondSeparator = new SeparatorMenuItem();
            var menu = new DynamicContextMenu(hiddenFirst, firstSeparator, visible, secondSeparator, hiddenLast);

            isShowingRefused(menu);

            assertThat(firstSeparator.isVisible()).isFalse();
            assertThat(secondSeparator.isVisible()).isFalse();
        });
    }

    @Test
    void showingMenu_keepsSeparatorBetweenTwoVisibleGroups() throws InterruptedException {
        FxTestSupport.runOnFx(() -> {
            var separator = new SeparatorMenuItem();
            var menu = new DynamicContextMenu(new MenuItem("a"), separator, new MenuItem("b"));

            isShowingRefused(menu);

            assertThat(separator.isVisible()).isTrue();
        });
    }
}
