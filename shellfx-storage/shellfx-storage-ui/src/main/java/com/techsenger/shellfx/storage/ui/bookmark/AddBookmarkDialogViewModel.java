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
import com.techsenger.shellfx.core.window.WindowComposer;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;

/**
 * Asks for the group, the name and the URI of a new bookmark of a directory, filled in from the directory. It changes
 * nothing itself: the owner creates the bookmark on {@code ADD}.
 *
 * @author Pavel Castornii
 */
public class AddBookmarkDialogViewModel<C extends WindowComposer> extends AbstractBookmarkDialogViewModel<C> {

    public AddBookmarkDialogViewModel(BookmarkDialogParams params) {
        super(params);
        setName(params.getDirectory().getName());
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        setTitle(I18nUtils.getText(getBundleRegistry(), StorageUiBundle.Bookmark.ADD_TITLE));
        setRightButtons(AddBookmarkDialogButtons.CANCEL, AddBookmarkDialogButtons.ADD);
        setButtonDefault(AddBookmarkDialogButtons.ADD, true);
        updateAddDisabled();
        groupProperty().addListener((ov, oldV, newV) -> updateAddDisabled());
        nameProperty().addListener((ov, oldV, newV) -> updateAddDisabled());
        uriProperty().addListener((ov, oldV, newV) -> updateAddDisabled());
        // the view selects the group, so it is chosen once the view listens
        if (!getGroups().isEmpty()) {
            setGroup(getGroups().get(0));
        }
    }

    private void updateAddDisabled() {
        var complete = !isGroupInvalid() && !isNameInvalid() && !isUriInvalid();
        setButtonDisabled(AddBookmarkDialogButtons.ADD, !complete);
    }
}
