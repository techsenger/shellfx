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

package com.techsenger.shellfx.devtools.node;

import com.techsenger.connectorfx.scenegraph.Element;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.close.CloseCheckResult;
import com.techsenger.shellfx.core.close.ClosePreparationResult;
import com.techsenger.shellfx.core.dialog.AbstractDialogViewModel;
import com.techsenger.shellfx.core.window.WindowComposer;
import com.techsenger.shellfx.devtools.UrlUtils;
import com.techsenger.shellfx.devtools.i18n.DevtoolsBundle;
import com.techsenger.shellfx.devtools.style.DevToolsIcons;
import java.util.function.Consumer;

/**
 *
 * @author Pavel Castornii
 */
public class ViewerDialogViewModel<C extends WindowComposer> extends AbstractDialogViewModel<C> {

    public ViewerDialogViewModel(ViewerDialogParams params) {
        super(params);
    }

    public BundleRegistry getBundleRegistry() {
        return getParams().getContextAccess().getBundleRegistry();
    }

    @Override
    public CloseCheckResult isReadyToClose() {
        return CloseCheckResult.READY;
    }

    @Override
    public void prepareToClose(Consumer<ClosePreparationResult> resultCallback) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public Element getNode() {
        return getParams().getNode();
    }

    public PropertyItem getItem() {
        return getParams().getItem();
    }

    public String getName() {
        return getItem().getAttribute().name();
    }

    public String getValue() {
        return getItem().getValueData().text();
    }

    public String getCss() {
        var css = getItem().getAttribute().cssProperty();
        return css != null ? css : "-";
    }

    public String getState() {
        return getItem().getAttribute().valueState().name();
    }

    public String getNameUrl() {
        return resolveNameUrl();
    }

    public String getCssUrl() {
        return resolveCssPropertyUrl();
    }

    @Override
    protected ViewerDialogParams getParams() {
        return (ViewerDialogParams) super.getParams();
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        setIcon(DevToolsIcons.VIEW);
        setTitle(I18nUtils.getText(getBundleRegistry(), DevtoolsBundle.Node.PROPERTY_VIEWER_TITLE));
        setOnResult((button) -> closeSafely());
        setRightButtons(ViewerDialogButtons.OK);
    }

    @Override
    protected ViewerDialogConfig getConfig() {
        return (ViewerDialogConfig) super.getConfig();
    }

    protected void onFollowLink(String url) {
        getParams().getLinkOpener().accept(url);
    }

    protected String resolveNameUrl() {
        var item = getItem();
        var declaringClassName = getParams().getDeclaringClassName();
        if (declaringClassName == null) {
            return UrlUtils.getFieldJavadocUrl(item);
        }
        return UrlUtils.getPropertyJavadocUrl(declaringClassName, item);
    }

    protected String resolveCssPropertyUrl() {
        if (getParams().getDeclaringClassName() == null || getItem().getAttribute().cssProperty() == null) {
            return null;
        }
        return UrlUtils.getCssPropertyJavadocUrl(getNode().getSimpleClassName());
    }
}
