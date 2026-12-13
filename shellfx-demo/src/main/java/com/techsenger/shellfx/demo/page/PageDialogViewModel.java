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

import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.close.CloseCheckResult;
import com.techsenger.shellfx.core.close.ClosePreparationResult;
import com.techsenger.shellfx.core.dialog.AbstractDialogViewModel;
import com.techsenger.shellfx.core.window.WindowComposer;
import com.techsenger.shellfx.demo.i18n.DemoBundle;
import java.util.function.Consumer;

/**
 *
 * @author Pavel Castornii
 */
public class PageDialogViewModel<C extends WindowComposer> extends AbstractDialogViewModel<C> {

    private final PageMenuType menuType;

    public PageDialogViewModel(PageDialogParams params) {
        super(params);
        this.menuType = params.getMenuType();
    }

    public BundleRegistry getBundleRegistry() {
        return getParams().getBundleRegistry();
    }

    @Override
    public CloseCheckResult isReadyToClose() {
        return CloseCheckResult.READY;
    }

    @Override
    public void prepareToClose(Consumer<ClosePreparationResult> resultCallback) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public PageMenuType getMenuType() {
        return menuType;
    }

    @Override
    protected PageDialogParams getParams() {
        return (PageDialogParams) super.getParams();
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        setTitle(I18nUtils.getText(getBundleRegistry(), DemoBundle.Page.DIALOG_TITLE));
        setOnResult((button) -> closeSafely());
        setRightButtons(PageDialogButtons.OK);
        setButtonDefault(PageDialogButtons.OK, true);
        setMinWidth(500);
        setMinHeight(400);
    }

    @Override
    protected PageDialogConfig getConfig() {
        return (PageDialogConfig) super.getConfig();
    }
}
