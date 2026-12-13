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

package com.techsenger.shellfx.layout.pagehost;

import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.area.AbstractAreaViewModel;
import com.techsenger.shellfx.core.config.ConfigUtils;
import com.techsenger.shellfx.core.page.PageItem;
import com.techsenger.shellfx.material.RequestSetter;
import com.techsenger.shellfx.shared.navigation.NavigationHistory;
import com.techsenger.shellfx.shared.navigation.ReadOnlyNavigationHistory;
import com.techsenger.toolkit.fx.value.ObservableSource;
import com.techsenger.toolkit.fx.value.SimpleObservableSource;
import java.util.Objects;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleWrapper;

/**
 *
 * @author Pavel Castornii
 */
public abstract class AbstractPageHostViewModel<C extends BasePageHostComposer> extends AbstractAreaViewModel<C>
        implements FindPageHostPort {

    private final ReadOnlyDoubleWrapper dividerPosition = new ReadOnlyDoubleWrapper();

    private final ObservableSource<Double> dividerPositionSource = new SimpleObservableSource<>();

    /**
     * The pages the user has opened. Nothing is added to it in the find mode. Items are kept, not indexes, because a
     * dynamic menu will be supported.
     */
    private final NavigationHistory<PageItem> history = new NavigationHistory<>();

    private final ReadOnlyBooleanWrapper findMode = new ReadOnlyBooleanWrapper();

    private final ReadOnlyBooleanWrapper backAvailable = new ReadOnlyBooleanWrapper();

    private final ReadOnlyBooleanWrapper forwardAvailable = new ReadOnlyBooleanWrapper();

    public AbstractPageHostViewModel(BasePageHostParams params) {
        super(params);
        // the history can't be used in the find mode
        backAvailable.bind(findMode.not().and(history.backAvailableProperty()));
        forwardAvailable.bind(findMode.not().and(history.forwardAvailableProperty()));
    }

    public double getDividerPosition() {
        return this.dividerPosition.get();
    }

    /**
     * Sets the position of the divider between this page host's content and its find panel. This is a request,
     * not a guarantee — the underlying {@code SplitPane} may adjust or ignore it; observe
     * {@link #dividerPositionProperty()} for the value actually applied.
     *
     * @param pos the requested divider position, between {@code 0} and {@code 1}
     */
    @RequestSetter
    public void setDividerPosition(double pos) {
        dividerPositionSource.next(pos);
    }

    public ReadOnlyDoubleProperty dividerPositionProperty() {
        return dividerPosition.getReadOnlyProperty();
    }

    public boolean isBackAvailable() {
        return backAvailable.get();
    }

    public ReadOnlyBooleanProperty backAvailableProperty() {
        return backAvailable.getReadOnlyProperty();
    }

    public boolean isForwardAvailable() {
        return forwardAvailable.get();
    }

    public ReadOnlyBooleanProperty forwardAvailableProperty() {
        return forwardAvailable.getReadOnlyProperty();
    }

    /**
     * Returns the pages that have been shown, as a history that can only be read. Its back and forward availability
     * ignores the find mode, unlike that of this host.
     */
    public ReadOnlyNavigationHistory<PageItem> getPageHistory() {
        return history;
    }

    public boolean isFindMode() {
        return findMode.get();
    }

    public ReadOnlyBooleanProperty findModeProperty() {
        return findMode.getReadOnlyProperty();
    }

    protected void onBack() {
        if (isBackAvailable()) {
            navigateHistory(history.getIndex() - 1);
        }
    }

    protected void onForward() {
        if (isForwardAvailable()) {
            navigateHistory(history.getIndex() + 1);
        }
    }

    protected boolean isCurrentPage(PageItem item) {
        var currentPage = getComposer().getSelectedPagePort();
        return currentPage != null && Objects.equals(currentPage.getItem(), item);
    }

    @Override
    protected void loadStateFromConfig() {
        super.loadStateFromConfig();
        setDividerPosition(getConfig().getDividerPosition());
    }

    @Override
    protected void observeStateForConfig() {
        super.observeStateForConfig();
        var config = getConfig();
        ConfigUtils.observe(dividerPosition, config, BasePageHostConfig::setDividerPosition);
    }

    @Override
    protected BasePageHostConfig getConfig() {
        return (BasePageHostConfig) super.getConfig();
    }

    /**
     * Framework contract: written directly by the View to report the actual divider position, intended
     * exclusively for {@code AbstractPageHostFxView}. Direct invocation by user code results in undefined
     * behavior.
     */
    ReadOnlyDoubleWrapper dividerPositionWrapper() {
        return dividerPosition;
    }

    /**
     * Framework contract: emits a requested divider position for the View to apply to the underlying widget,
     * intended exclusively for {@code AbstractPageHostFxView}. Direct invocation by user code results in
     * undefined behavior.
     */
    ObservableSource<Double> dividerPositionSource() {
        return dividerPositionSource;
    }

    /**
     * Adds the page to the history as the current one, unless it is the current one already or the find mode is on.
     */
    void addPageHistory(PageItem item) {
        if (!this.findMode.get()) {
            history.push(item);
        }
    }

    /**
     * Makes the entry of the history at the position the current one.
     */
    void setPageHistoryIndex(int index) {
        history.setIndex(index);
    }

    void setFindMode(boolean findMode) {
        this.findMode.set(findMode);
    }

    protected BundleRegistry getBundleRegistry() {
        return getParams().getBundleRegistry();
    }

    @Override
    protected BasePageHostParams getParams() {
        return (BasePageHostParams) super.getParams();
    }

    abstract void navigateHistory(int newIndex);
}
