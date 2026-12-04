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

package com.techsenger.shellfx.shared.navigation;

import com.techsenger.annotations.Nullable;
import com.techsenger.annotations.Unmodifiable;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.collections.ObservableList;

/**
 * A navigation history that can only be read: the entries a component has navigated to, oldest first, with the
 * position of the current one. A component exposes its history this way, so that only the component moves in it.
 *
 * @param <T> the type of the entries, for example the URI of a directory
 * @author Pavel Castornii
 */
public interface ReadOnlyNavigationHistory<T> {

    int getMaxSize();

    @Unmodifiable ObservableList<T> getEntries();

    /**
     * Returns the position of the current entry in the entries.
     *
     * @return the position, or {@code -1} if the history is empty
     */
    int getIndex();

    ReadOnlyIntegerProperty indexProperty();

    /**
     * Returns the entry the owner is at now.
     *
     * @return the entry, or {@code null} if the history is empty
     */
    @Nullable T getCurrent();

    boolean isBackAvailable();

    ReadOnlyBooleanProperty backAvailableProperty();

    boolean isForwardAvailable();

    ReadOnlyBooleanProperty forwardAvailableProperty();

    /**
     * Returns the entry at the position, for example to navigate to an entry chosen from a list of the history.
     *
     * @param position the position in the entries
     * @return the entry, or {@code null} if there is no entry at the position
     */
    @Nullable T getEntry(int position);

    /**
     * Returns the entry before the current one, the one a move back leads to.
     *
     * @return the entry, or {@code null} if there is none
     */
    @Nullable T getBack();

    /**
     * Returns the entry after the current one, the one a move forward leads to.
     *
     * @return the entry, or {@code null} if there is none
     */
    @Nullable T getForward();
}
