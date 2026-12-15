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

package com.techsenger.shellfx.dialogs.text;

import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.window.WindowComposer;
import com.techsenger.shellfx.dialogs.i18n.DialogsBundle;

/**
 * Collects a multiline text.
 *
 * @author Pavel Castornii
 */
public class LongTextDialogViewModel<C extends WindowComposer> extends AbstractTextDialogViewModel<C>
        implements LongTextDialogPort {

    public LongTextDialogViewModel(LongTextDialogParams params) {
        super(params);
    }

    public BundleRegistry getBundleRegistry() {
        return getParams().getContextAccess().getBundleRegistry();
    }

    @Override
    protected LongTextDialogParams getParams() {
        return (LongTextDialogParams) super.getParams();
    }

    @Override
    protected LongTextDialogConfig getConfig() {
        return (LongTextDialogConfig) super.getConfig();
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        setTitle(I18nUtils.getText(getBundleRegistry(), DialogsBundle.Text.LONG_TITLE));
        setMinWidth(400);
        setMinHeight(250);
    }
}
