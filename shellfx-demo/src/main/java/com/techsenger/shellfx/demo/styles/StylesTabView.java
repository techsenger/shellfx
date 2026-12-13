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

package com.techsenger.shellfx.demo.styles;

import atlantafx.base.theme.Styles;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.ShellView;
import com.techsenger.shellfx.core.page.DefaultPageDescriptor;
import com.techsenger.shellfx.core.page.PageDescriptor;
import com.techsenger.shellfx.core.page.PageFactory;
import com.techsenger.shellfx.core.page.PageItem;
import com.techsenger.shellfx.core.page.PageParams;
import com.techsenger.shellfx.core.page.PageView;
import com.techsenger.shellfx.core.tab.AbstractTabView;
import com.techsenger.shellfx.demo.DemoComponentFactory;
import com.techsenger.shellfx.demo.i18n.DemoBundle;
import com.techsenger.shellfx.layout.pagehost.BasePageHostConfig;
import com.techsenger.shellfx.layout.pagehost.PageHostParams;
import com.techsenger.shellfx.layout.pagehost.PageHostView;
import com.techsenger.shellfx.layout.pagehost.PageHostViewModel;
import com.techsenger.shellfx.material.style.StyleClasses;
import java.util.List;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 *
 * @author Pavel Castornii
 */
public class StylesTabView<VM extends StylesTabViewModel<?>> extends AbstractTabView<VM> {

    public class Composer extends AbstractTabView<VM>.Composer {

        private static final class VariantPageFactory implements PageFactory<PageItem> {

            private final BundleRegistry registry;

            VariantPageFactory(BundleRegistry registry) {
                this.registry = registry;
            }

            @Override
            public PageView<?> create(PageItem t) {
                return DemoComponentFactory.createVariantPage(new PageParams(null, t), registry);
            }
        }

        private static final class SetPageFactory implements PageFactory<PageItem> {

            private final String styleName;

            private final BundleRegistry registry;

            SetPageFactory(String styleName, BundleRegistry registry) {
                this.styleName = styleName;
                this.registry = registry;
            }

            @Override
            public PageView<?> create(PageItem t) {
                return DemoComponentFactory.createSetPage(styleName, new PageParams(null, t), registry);
            }
       }

        @Override
        public void compose() {
            super.compose();

            var registry = getShell().getContext().getBundleRegistry();
            var params = new PageHostParams(new BasePageHostConfig(), registry);
            var pageHostViewModel = new PageHostViewModel<>(params);
            var pageHost = new PageHostView<>(pageHostViewModel) {
                {
                    getPageListView().getStyleClass().add(Styles.DENSE);
                }
            };
            pageHost.initialize();

            List<PageDescriptor> pages = List.of(
                    new DefaultPageDescriptor(I18nUtils.getText(registry, DemoBundle.Styles.DENSITY_VARIANTS),
                            new VariantPageFactory(registry)),
                    new DefaultPageDescriptor(I18nUtils.getText(registry, DemoBundle.Styles.DEFAULT_SET),
                            new SetPageFactory(null, registry)),
                    new DefaultPageDescriptor(I18nUtils.getText(registry, DemoBundle.Styles.SMALL_SET),
                            new SetPageFactory(StyleClasses.DENSITY_S, registry)),
                    new DefaultPageDescriptor(I18nUtils.getText(registry, DemoBundle.Styles.EXTRA_SMALL_SET),
                            new SetPageFactory(StyleClasses.DENSITY_XS, registry)));
            pageHost.getComposer().setPages(pages);
            getModifiableChildren().add(pageHost);

            getContentBox().getChildren().add(pageHost.getNode());
            VBox.setVgrow(pageHost.getNode(), Priority.ALWAYS);
            pageHostViewModel.selectPage(0);
            pageHostViewModel.setDividerPosition(0.25);
        }
    }

    public StylesTabView(VM viewModel, ShellView<?> shell) {
        super(viewModel, shell);
    }

    @Override
    public void requestFocus() {

    }

    @Override
    public Composer getComposer() {
        return (Composer) super.getComposer();
    }

    @Override
    protected Composer createComposer() {
        return new StylesTabView.Composer();
    }
}
