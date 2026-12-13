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

package com.techsenger.shellfx.dialogs.alert;

import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.icon.Icon;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.close.CloseCheckResult;
import com.techsenger.shellfx.core.close.ClosePreparationResult;
import com.techsenger.shellfx.core.dialog.AbstractDialogViewModel;
import com.techsenger.shellfx.core.window.WindowComposer;
import static com.techsenger.shellfx.dialogs.alert.AlertDialogType.CONFIRMATION;
import static com.techsenger.shellfx.dialogs.alert.AlertDialogType.ERROR;
import static com.techsenger.shellfx.dialogs.alert.AlertDialogType.INFO;
import static com.techsenger.shellfx.dialogs.alert.AlertDialogType.WARNING;
import com.techsenger.shellfx.dialogs.i18n.DialogsBundle;
import com.techsenger.shellfx.dialogs.style.DialogIcons;
import java.util.function.Consumer;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 *
 * @author Pavel Castornii
 */
public class AlertDialogViewModel<C extends WindowComposer> extends AbstractDialogViewModel<C>
        implements AlertDialogPort {

    private final AlertDialogType dialogType;

    private final StringProperty message = new SimpleStringProperty();

    private final ObjectProperty<Icon<?>> messageIcon = new SimpleObjectProperty<>();

    public AlertDialogViewModel(AlertDialogParams params) {
        super(params);
        this.dialogType = params.getDialogType();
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

    @Override
    public AlertDialogType getDialogType() {
        return dialogType;
    }

    @Override
    public String getMessage() {
        return message.get();
    }

    @Override
    public void setMessage(String message) {
        this.message.set(message);
    }

    @Override
    public StringProperty messageProperty() {
        return message;
    }

    @Override
    public Icon<?> getMessageIcon() {
        return messageIcon.get();
    }

    @Override
    public void setMessageIcon(Icon<?> messageIcon) {
        this.messageIcon.set(messageIcon);
    }

    @Override
    public ObjectProperty<Icon<?>> messageIconProperty() {
        return messageIcon;
    }

    @Override
    protected AlertDialogParams getParams() {
        return (AlertDialogParams) super.getParams();
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        switch (dialogType) {
            case INFO:
                setTitle(I18nUtils.getText(getBundleRegistry(), DialogsBundle.Alert.INFO_TITLE));
                setMessageIcon(DialogIcons.INFO);
            break;
            case ERROR:
                setTitle(I18nUtils.getText(getBundleRegistry(), DialogsBundle.Alert.ERROR_TITLE));
                setMessageIcon(DialogIcons.ERROR);
            break;
            case WARNING:
                setTitle(I18nUtils.getText(getBundleRegistry(), DialogsBundle.Alert.WARNING_TITLE));
                setMessageIcon(DialogIcons.WARNING);
            break;
            case CONFIRMATION:
                setTitle(I18nUtils.getText(getBundleRegistry(), DialogsBundle.Alert.CONFIRM_TITLE));
                setMessageIcon(DialogIcons.QUESTION);
                break;
            default:
                throw new AssertionError("Unknown type - " + dialogType);
        }
        if (dialogType != AlertDialogType.CONFIRMATION) {
            setRightButtons(AlertDialogButtons.OK);
            setButtonDefault(AlertDialogButtons.OK, true);
        } else {
            setRightButtons(AlertDialogButtons.NO, AlertDialogButtons.YES);
            setButtonDefault(AlertDialogButtons.YES, true);
        }
        setOnResult((result) -> closeSafely());
        setMinWidth(450);
        setMaxWidth(600);
        setMinHeight(150);
        setResizable(false);
    }
}
