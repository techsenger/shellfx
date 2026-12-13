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

package com.techsenger.shellfx.storage.ui;

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.storage.ui.i18n.StorageUiBundle;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileSystemLoopException;
import java.nio.file.NoSuchFileException;
import java.nio.file.NotDirectoryException;

/**
 * Tells the user why an operation of a storage failed, in the same words for every client of the storages.
 *
 * @author Pavel Castornii
 */
public final class StorageErrors {

    private StorageErrors() {
        // empty
    }

    /**
     * Describes the reason of a failure by the type of the exception. The text goes after the action that failed,
     * e.g. {@code "Couldn't open 'x': " + describe(cause)}.
     *
     * @param registry the registry of the texts
     * @param cause the exception the operation failed with, or {@code null} if it is not known
     * @return the reason as a short phrase without the final period
     */
    public static String describe(BundleRegistry registry, @Nullable Exception cause) {
        if (cause == null) {
            return I18nUtils.getText(registry, StorageUiBundle.UNKNOWN_ERROR);
        }
        return switch (cause) {
            case NoSuchFileException e -> I18nUtils.getText(registry, StorageUiBundle.NOT_FOUND_ERROR);
            case AccessDeniedException e -> I18nUtils.getText(registry, StorageUiBundle.ACCESS_DENIED_ERROR);
            case NotDirectoryException e -> I18nUtils.getText(registry, StorageUiBundle.NOT_DIRECTORY_ERROR);
            case FileSystemLoopException e -> I18nUtils.getText(registry, StorageUiBundle.LINK_LOOP_ERROR);
            default -> cause.getMessage() != null ? cause.getMessage() : cause.getClass().getSimpleName();
        };
    }
}
