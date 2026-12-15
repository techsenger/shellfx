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

package com.techsenger.shellfx.demo.registrars;

import com.techsenger.shellfx.core.ShellView;
import com.techsenger.shellfx.core.dialog.DialogPort;
import com.techsenger.shellfx.demo.DemoComponentFactory;
import com.techsenger.shellfx.demo.dialogs.DialogsDialogParams;
import com.techsenger.shellfx.storage.ui.StorageShellContext;
import javafx.event.ActionEvent;

/**
 *
 * @author Pavel Castornii
 */
public class DialogsItemHandler extends AbstractItemHandler {

    private final StorageShellContext context;

    public DialogsItemHandler(ShellView<?> component, StorageShellContext context) {
        super(component);
        this.context = context;
    }

    @Override
    public void handle(ActionEvent event) {
        var shell = getComponent();
        var dialogParams = new DialogsDialogParams(null, context);
        var dialogView = DemoComponentFactory.createDialogsDialog(context, dialogParams);
        shell.getComposer().addDialog(dialogView);
        DialogPort port = dialogView.getViewModel();
        port.setVisible(true);
    }
}
