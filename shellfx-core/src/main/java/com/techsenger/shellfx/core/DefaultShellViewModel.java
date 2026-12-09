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

package com.techsenger.shellfx.core;

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.core.close.CloseCheckResult;
import com.techsenger.shellfx.core.close.ClosePreparationResult;
import com.techsenger.shellfx.core.window.AbstractHostWindowViewModel;
import java.util.function.Consumer;

/**
 *
 * @author Pavel Castornii
 */
public class DefaultShellViewModel<C extends ShellComposer> extends AbstractHostWindowViewModel<C>
        implements ShellViewModel<C> {

    private final ShellContextAccess contextAccess;

    public DefaultShellViewModel(DefaultShellParams params) {
        super(params);
        this.contextAccess = params.getContextAccess();
    }

    @Override
    public ShellPort.ComposerAccess getComposerAccess() {
        return (ShellPort.ComposerAccess) super.getComposerAccess();
    }

    @Override
    public ShellContextAccess getContextAccess() {
        return this.contextAccess;
    }

    @Override
    public <T extends ShellContextAccess> T getContextAccess(Class<T> contextClass) {
        return (T) this.contextAccess;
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
    protected DefaultShellParams getParams() {
        return (DefaultShellParams) super.getParams();
    }

    @Override
    protected @Nullable ShellConfig getConfig() {
        return (ShellConfig) super.getConfig();
    }
}
