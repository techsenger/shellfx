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

package com.techsenger.shellfx.storage.ui.bookmark;

import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.core.registries.StylesheetRegistry;
import com.techsenger.shellfx.material.button.ResultButton;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import com.techsenger.toolkit.fx.utils.NodeUtils;

/**
 * The view of the dialog that adds a bookmark of a directory.
 *
 * @author Pavel Castornii
 */
public class AddBookmarkDialogView<VM extends AddBookmarkDialogViewModel<?>> extends AbstractBookmarkDialogView<VM> {

    private final ResultButton cancelButton = new ResultButton(AddBookmarkDialogButtons.CANCEL);

    private final ResultButton addButton = new ResultButton(AddBookmarkDialogButtons.ADD);

    public AddBookmarkDialogView(VM viewModel, StylesheetRegistry stylesheetRegistry) {
        super(viewModel, stylesheetRegistry);
    }

    @Override
    public void requestFocus() {
        NodeUtils.requestFocus(getGroupComboBox());
    }

    @Override
    protected void build() {
        super.build();
        var registry = getViewModel().getBundleRegistry();
        cancelButton.setText(I18nUtils.getText(registry, StorageUiBundle.CANCEL));
        addButton.setText(I18nUtils.getText(registry, StorageUiBundle.Bookmark.ADD));
        registerButtons(cancelButton, addButton);
        getButtonWidthGroup().add(cancelButton, addButton);
        getFocusTrap().activate();
    }
}
