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

import com.techsenger.patternfx.mvvm.ChildComposer;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.page.AbstractPageViewModel;
import com.techsenger.shellfx.core.page.PageParams;

/**
 *
 * @author Pavel Castornii
 */
public class VariantPageViewModel<C extends ChildComposer> extends AbstractPageViewModel<C> {

    private final BundleRegistry bundleRegistry;

    public VariantPageViewModel(PageParams params, BundleRegistry bundleRegistry) {
        super(params);
        this.bundleRegistry = bundleRegistry;
    }

    public BundleRegistry getBundleRegistry() {
        return bundleRegistry;
    }
}
