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

package com.techsenger.shellfx.demo.dialogs;

import com.techsenger.shellfx.core.dialog.DialogPort;
import com.techsenger.shellfx.core.window.WindowComposer;
import com.techsenger.shellfx.demo.dialog.DemoDialogParams;
import com.techsenger.shellfx.demo.page.PageDialogParams;
import com.techsenger.shellfx.demo.storage.DemoFileStorage;
import com.techsenger.shellfx.dialogs.alert.AlertDialogParams;
import com.techsenger.shellfx.dialogs.alert.AlertDialogPort;
import com.techsenger.shellfx.dialogs.color.ColorChooserDialogParams;
import com.techsenger.shellfx.dialogs.color.ColorChooserDialogPort;
import com.techsenger.shellfx.dialogs.color.ColorEyedropperDialogParams;
import com.techsenger.shellfx.dialogs.color.ColorEyedropperDialogPort;
import com.techsenger.shellfx.dialogs.namevalue.NameValueDialogParams;
import com.techsenger.shellfx.dialogs.namevalue.NameValueDialogPort;
import com.techsenger.shellfx.dialogs.progress.ProgressDialogParams;
import com.techsenger.shellfx.dialogs.progress.ProgressDialogPort;
import com.techsenger.shellfx.dialogs.text.LongTextDialogParams;
import com.techsenger.shellfx.dialogs.text.LongTextDialogPort;
import com.techsenger.shellfx.dialogs.text.TextChoiceDialogParams;
import com.techsenger.shellfx.dialogs.text.TextChoiceDialogPort;
import com.techsenger.shellfx.dialogs.text.TextDialogParams;
import com.techsenger.shellfx.dialogs.text.TextDialogPort;
import com.techsenger.shellfx.dialogs.text.TextsDialogParams;
import com.techsenger.shellfx.dialogs.text.TextsDialogPort;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarkDialogParams;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarkDialogPort;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarksDialogParams;
import com.techsenger.shellfx.storage.ui.bookmark.BookmarksDialogPort;
import com.techsenger.shellfx.storage.ui.bookmark.EditBookmarkDialogPort;
import com.techsenger.shellfx.storage.ui.chooser.DirectoryChooserDialogParams;
import com.techsenger.shellfx.storage.ui.chooser.DirectoryChooserDialogPort;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogParams;
import com.techsenger.shellfx.storage.ui.chooser.FileChooserDialogPort;

/**
 *
 * @author Pavel Castornii
 */
public interface DialogsDialogComposer extends WindowComposer {

    AlertDialogPort openAlertDialog(AlertDialogParams params);

    NameValueDialogPort openNameValueDialog(NameValueDialogParams params);

    TextDialogPort openTextDialog(TextDialogParams params);

    TextsDialogPort openTextsDialog(TextsDialogParams params);

    TextChoiceDialogPort openTextChoiceDialog(TextChoiceDialogParams params);

    LongTextDialogPort openLongTextDialog(LongTextDialogParams params);

    ProgressDialogPort openProgressDialog(ProgressDialogParams params);

    ColorChooserDialogPort openColorChooserDialog(ColorChooserDialogParams params);

    ColorEyedropperDialogPort openColorEyedropperDialog(ColorEyedropperDialogParams params);

    FileChooserDialogPort openFileChooserDialog(FileChooserDialogParams params);

    FileChooserDialogPort openDemoFileChooserDialog(FileChooserDialogParams params, DemoFileStorage demoStorage);

    DirectoryChooserDialogPort openDirectoryChooserDialog(DirectoryChooserDialogParams params);

    BookmarkDialogPort openAddBookmarkDialog(BookmarkDialogParams params);

    EditBookmarkDialogPort openEditBookmarkDialog(BookmarkDialogParams params);

    BookmarksDialogPort openBookmarksDialog(BookmarksDialogParams params);

    DialogPort openPagedDialog(PageDialogParams params);

    DialogPort openDemoDialog(DemoDialogParams params);
}
