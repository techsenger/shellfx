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

package com.techsenger.shellfx.demo.page;

import com.techsenger.patternfx.core.DefaultComponentName;
import com.techsenger.patternfx.mvvm.ComponentDescriptor;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.page.DefaultPageDescriptor;
import com.techsenger.shellfx.core.page.DefaultTreePageDescriptor;
import com.techsenger.shellfx.core.page.PageDescriptor;
import com.techsenger.shellfx.core.page.PageFactory;
import com.techsenger.shellfx.core.page.PageItem;
import com.techsenger.shellfx.core.page.PageParams;
import com.techsenger.shellfx.core.page.PageView;
import com.techsenger.shellfx.core.page.TreePageDescriptor;
import com.techsenger.shellfx.demo.i18n.DemoBundle;
import com.techsenger.shellfx.material.style.Spacing;
import java.util.List;
import javafx.geometry.Insets;

/**
 *
 * @author Pavel Castornii
 */
final class MenuFactory {

    /**
     * For demo one component is used both for tab and dialog. Besides the page can be shown differently, so this
     * factory is required.
     */
    private static class PageFactoryImpl implements PageFactory {

        private final PageHostParent pageHostParent;

        PageFactoryImpl(PageHostParent pageHostParent) {
            this.pageHostParent = pageHostParent;
        }

        @Override
        public PageView<?> create(PageItem item) {
            Insets padding;
            if (pageHostParent == PageHostParent.DIALOG) {
                padding = new Insets(0, Spacing.getHorizontal(), 0, Spacing.getHorizontal());
            } else {
                padding = new Insets(0, Spacing.getHorizontal(), Spacing.getVertical(), Spacing.getHorizontal());
            }
            var params = new PageParams(null, item);
            var viewModel = new DemoPageViewModel<>(params) {
                @Override
                protected ComponentDescriptor createDescriptor() {
                    return new ComponentDescriptor(new DefaultComponentName(item.getText()));
                }
            };
            var view = new DemoPageView<>(viewModel, padding);
            view.initialize();
            return view;
        }
    }

    static List<PageDescriptor> createFlatMenu(PageHostParent parentType, BundleRegistry registry) {
        return List.of(
                new DefaultPageDescriptor(getPageText(registry, 0), new PageFactoryImpl(parentType)),
                new DefaultPageDescriptor(getPageText(registry, 1), new PageFactoryImpl(parentType)),
                new DefaultPageDescriptor(getPageText(registry, 2), new PageFactoryImpl(parentType)),
                new DefaultPageDescriptor(getPageText(registry, 3), new PageFactoryImpl(parentType)),
                new DefaultPageDescriptor(getPageText(registry, 4), new PageFactoryImpl(parentType)),
                new DefaultPageDescriptor(getPageText(registry, 5), new PageFactoryImpl(parentType))
        );
    }

    static TreePageDescriptor createTreeMenu(PageHostParent parentType, BundleRegistry registry) {
        var root = new DefaultTreePageDescriptor();
        var item0 = new DefaultTreePageDescriptor(getPageText(registry, 0), new PageFactoryImpl(parentType));
        root.addChild(item0);
        var item1 = new DefaultTreePageDescriptor(getPageText(registry, 1), new PageFactoryImpl(parentType));
        item0.addChild(item1);
        var item2 = new DefaultTreePageDescriptor(getPageText(registry, 2), new PageFactoryImpl(parentType));
        item1.addChild(item2);

        var item3 = new DefaultTreePageDescriptor(getPageText(registry, 3), new PageFactoryImpl(parentType));
        root.addChild(item3);
        var item4 = new DefaultTreePageDescriptor(getPageText(registry, 4), new PageFactoryImpl(parentType));
        item3.addChild(item4);

        var item5 = new DefaultTreePageDescriptor(getPageText(registry, 5), new PageFactoryImpl(parentType));
        root.addChild(item5);
        return root;
    }

    private static String getPageText(BundleRegistry registry, int index) {
        return String.format(I18nUtils.getText(registry, DemoBundle.Page.PAGE), index);
    }

    private MenuFactory() {
        // empty
    }
}
