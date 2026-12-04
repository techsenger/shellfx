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
import java.util.Objects;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * The entries a component has navigated to, oldest first, with the position of the current one, for Back and
 * Forward. It does not navigate itself: the owner navigates and then records or confirms the entry here.
 *
 * <p>Navigation may fail, so moving back or forward takes two steps: the owner takes the entry with
 * {@link #getBack()} or {@link #getForward()}, navigates to it and, only if that succeeds, confirms the move with
 * {@link #back()} or {@link #forward()}.
 *
 * @param <T> the type of the entries, for example the URI of a directory
 * @author Pavel Castornii
 */
public class NavigationHistory<T> implements ReadOnlyNavigationHistory<T> {

    /**
     * The number of the entries kept when no other is given.
     */
    public static final int DEFAULT_MAX_SIZE = 100;

    private final int maxSize;

    private final ObservableList<T> modifiableEntries = FXCollections.observableArrayList();

    private final ObservableList<T> entries = FXCollections.unmodifiableObservableList(modifiableEntries);

    private final ReadOnlyIntegerWrapper index = new ReadOnlyIntegerWrapper(-1);

    private final ReadOnlyBooleanWrapper backAvailable = new ReadOnlyBooleanWrapper();

    private final ReadOnlyBooleanWrapper forwardAvailable = new ReadOnlyBooleanWrapper();

    public NavigationHistory() {
        this(DEFAULT_MAX_SIZE);
    }

    /**
     * Creates an empty history.
     *
     * @param maxSize the number of the entries kept; the oldest one is dropped when a new one would exceed it
     * @throws IllegalArgumentException if the size is less than one
     */
    public NavigationHistory(int maxSize) {
        if (maxSize < 1) {
            throw new IllegalArgumentException("Max size must be positive: " + maxSize);
        }
        this.maxSize = maxSize;
    }

    @Override
    public int getMaxSize() {
        return maxSize;
    }

    @Override
    public @Unmodifiable ObservableList<T> getEntries() {
        return entries;
    }

    @Override
    public int getIndex() {
        return index.get();
    }

    @Override
    public ReadOnlyIntegerProperty indexProperty() {
        return index.getReadOnlyProperty();
    }

    @Override
    public @Nullable T getCurrent() {
        return getEntry(index.get());
    }

    @Override
    public boolean isBackAvailable() {
        return backAvailable.get();
    }

    @Override
    public ReadOnlyBooleanProperty backAvailableProperty() {
        return backAvailable.getReadOnlyProperty();
    }

    @Override
    public boolean isForwardAvailable() {
        return forwardAvailable.get();
    }

    @Override
    public ReadOnlyBooleanProperty forwardAvailableProperty() {
        return forwardAvailable.getReadOnlyProperty();
    }

    @Override
    public @Nullable T getEntry(int position) {
        if (position < 0 || position >= modifiableEntries.size()) {
            return null;
        }
        return modifiableEntries.get(position);
    }

    @Override
    public @Nullable T getBack() {
        return getEntry(index.get() - 1);
    }

    @Override
    public @Nullable T getForward() {
        return getEntry(index.get() + 1);
    }

    /**
     * Records a new navigation: the entries after the current one are dropped and the entry becomes the current
     * one. Nothing changes if the entry is the current one already.
     *
     * @param entry the entry the owner has navigated to
     */
    public void push(T entry) {
        Objects.requireNonNull(entry, "Entry can't be null");
        var position = index.get();
        if (entry.equals(getCurrent())) {
            return;
        }
        modifiableEntries.remove(position + 1, modifiableEntries.size());
        modifiableEntries.add(entry);
        position++;
        if (modifiableEntries.size() > maxSize) {
            modifiableEntries.remove(0);
            position--;
        }
        setIndex(position);
    }

    /**
     * Confirms that the owner has navigated to the entry before the current one.
     *
     * @throws IllegalStateException if there is no such entry
     */
    public void back() {
        if (!isBackAvailable()) {
            throw new IllegalStateException("There is no entry before the current one");
        }
        setIndex(index.get() - 1);
    }

    /**
     * Confirms that the owner has navigated to the entry after the current one.
     *
     * @throws IllegalStateException if there is no such entry
     */
    public void forward() {
        if (!isForwardAvailable()) {
            throw new IllegalStateException("There is no entry after the current one");
        }
        setIndex(index.get() + 1);
    }

    /**
     * Confirms that the owner has navigated to the entry at the position, without changing the entries.
     *
     * @param position the position in the entries
     * @throws IndexOutOfBoundsException if there is no entry at the position
     */
    public void setIndex(int position) {
        if (position < 0 || position >= modifiableEntries.size()) {
            throw new IndexOutOfBoundsException("No entry at " + position + ", the size is "
                    + modifiableEntries.size());
        }
        index.set(position);
        updateAvailability();
    }

    /**
     * Removes all the entries.
     */
    public void clear() {
        modifiableEntries.clear();
        index.set(-1);
        updateAvailability();
    }

    private void updateAvailability() {
        var position = index.get();
        backAvailable.set(position > 0);
        forwardAvailable.set(position >= 0 && position < modifiableEntries.size() - 1);
    }
}
