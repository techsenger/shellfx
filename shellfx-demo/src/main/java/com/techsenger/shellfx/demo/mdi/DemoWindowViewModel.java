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

package com.techsenger.shellfx.demo.mdi;

import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.close.CloseCheckResult;
import com.techsenger.shellfx.core.close.ClosePreparationResult;
import com.techsenger.shellfx.core.window.AbstractFrameWindowViewModel;
import com.techsenger.shellfx.core.window.WindowComposer;
import com.techsenger.shellfx.core.window.FrameWindowParams;
import java.util.function.Consumer;

/**
 *
 * @author Pavel Castornii
 */
public class DemoWindowViewModel<C extends WindowComposer> extends AbstractFrameWindowViewModel<C> {

    private final int contentIndex;

    private final BundleRegistry bundleRegistry;

    public DemoWindowViewModel(FrameWindowParams params, int contentIndex, BundleRegistry bundleRegistry) {
        super(params);
        this.bundleRegistry = bundleRegistry;
        this.contentIndex = contentIndex;
    }

    public int getContentIndex() {
        return contentIndex;
    }

    public BundleRegistry getBundleRegistry() {
        return bundleRegistry;
    }

    @Override
    public CloseCheckResult isReadyToClose() {
        return CloseCheckResult.READY;
    }

    @Override
    public void prepareToClose(Consumer<ClosePreparationResult> resultCallback) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        setMinimizable(true);
        setMaximizable(true);
    }
}
