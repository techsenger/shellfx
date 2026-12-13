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

package com.techsenger.shellfx.devtools.environment;

import com.techsenger.annotations.Unmodifiable;
import com.techsenger.connectorfx.KeyValue;
import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.core.close.CloseCheckResult;
import com.techsenger.shellfx.core.close.ClosePreparationResult;
import com.techsenger.shellfx.core.tab.AbstractTabViewModel;
import com.techsenger.shellfx.core.window.WindowType;
import com.techsenger.shellfx.devtools.DevToolsHostType;
import com.techsenger.shellfx.devtools.DevToolsTabDockPort;
import com.techsenger.shellfx.devtools.i18n.DevtoolsBundle;
import com.techsenger.shellfx.devtools.shared.ToolBarAwarePort;
import com.techsenger.shellfx.devtools.shared.TotalFindResult;
import com.techsenger.shellfx.dialogs.namevalue.NameValueDialogParams;
import com.techsenger.shellfx.material.UiExecutor;
import com.techsenger.shellfx.shared.find.FindResult;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.stream.Collectors;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 *
 * @author Pavel Castornii
 */
public class EnvironmentTabViewModel<C extends EnvironmentTabComposer> extends AbstractTabViewModel<C>
        implements ToolBarAwarePort {

    protected static String getText(BundleRegistry registry, EnvironmentCategory cat) {
        var key = switch (cat) {
            case ENVIRONMENT_VARIABLE -> DevtoolsBundle.Environment.VARIABLES;
            case PLATFORM -> DevtoolsBundle.Environment.PLATFORM;
            case SYSTEM_PROPERTY -> DevtoolsBundle.Environment.SYSTEM_PROPERTIES;
            default -> throw new AssertionError();
        };
        return I18nUtils.getText(registry, key);
    }

    private final ObservableList<EnvironmentItem> modifiableItems = FXCollections.observableArrayList();

    private final ObservableList<EnvironmentItem> items = FXCollections.unmodifiableObservableList(modifiableItems);

    private final DevToolsTabDockPort tabDock;

    private final Map<EnvironmentCategory, BooleanProperty> expandedByCategory;

    public EnvironmentTabViewModel(EnvironmentTabParams params) {
        super(params);
        this.tabDock = params.getTabDock();
        expandedByCategory = Arrays.stream(EnvironmentCategory.values())
                .collect(Collectors.toMap(e -> e, e -> new SimpleBooleanProperty()));
    }

    @Override
    public CloseCheckResult isReadyToClose() {
        return CloseCheckResult.READY;
    }

    @Override
    public void prepareToClose(Consumer<ClosePreparationResult> resultCallback) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public @Unmodifiable ObservableList<EnvironmentItem> getItems() {
        return items;
    }

    @Override
    public void onMatchCase(boolean selected) {
        // find result is refreshed by the runFind() triggered right after this returns
    }

    @Override
    public void onRefresh() {
        refresh();
    }

    @Override
    public CompletableFuture<FindResult> onFind() {
        return CompletableFuture.completedFuture(refresh());
    }

    @Override
    public void onFindCleared() {
        refresh();
    }

    @Override
    protected EnvironmentTabParams getParams() {
        return (EnvironmentTabParams) super.getParams();
    }

    @Override
    protected EnvironmentTabConfig getConfig() {
        return (EnvironmentTabConfig) super.getConfig();
    }

    @Override
    protected void postInitialize() {
        super.postInitialize();
        setTitle(I18nUtils.getText(getContextAccess().getBundleRegistry(), DevtoolsBundle.Environment.TITLE));
        setClosable(false);
        UiExecutor.execute(() -> refresh());
    }

    protected FindResult refresh() {
        var composer = getComposer();
        var e = this.tabDock.getConnector().getEnv();
        var items = new ArrayList<EnvironmentItem>();
        items.add(new DefaultEnvironmentItem(EnvironmentItemType.ROOT, "", null, true));
        var matcher = composer.getToolBarPort().createFindMatcher();
        var matchCount = 0;
        matchCount += addItems(items, matcher, EnvironmentCategory.PLATFORM,
                e.getPlatformPreferences(), e.getOtherPlatformProperties(), e.getConditionalFeatures());
        matchCount += addItems(items, matcher, EnvironmentCategory.SYSTEM_PROPERTY, e.getSystemProperties());
        matchCount += addItems(items, matcher, EnvironmentCategory.ENVIRONMENT_VARIABLE, e.getEnvVariables());
        setItems(items);
        return matcher != null ? new TotalFindResult(matchCount) : null;
    }

    protected void setItems(List<EnvironmentItem> items) {
        modifiableItems.setAll(items);
    }

    protected void onItemRequested(EnvironmentItem i) {
        if (i.getType() == EnvironmentItemType.PROPERTY) {
            WindowType windowType = WindowType.NESTED;
            if (tabDock.getHostType() == DevToolsHostType.WINDOW) {
                windowType = WindowType.TOP_LEVEL;
            }
            var params = new NameValueDialogParams(null, windowType, getContextAccess().getSettings(),
                    getContextAccess().getBundleRegistry());
            var dialog = getComposer().openNameValueDialog(params);
            dialog.setTitle(I18nUtils.getText(getContextAccess().getBundleRegistry(),
                    DevtoolsBundle.Environment.PROPERTY_DIALOG_TITLE));
            dialog.setName(i.getName());
            dialog.setValue(i.getValue());
            dialog.setVisible(true);
        }
    }

    @SafeVarargs
    private int addItems(List<EnvironmentItem> allItems, Matcher matcher, EnvironmentCategory cat,
            List<KeyValue>... lists) {
        var tempList = new ArrayList<EnvironmentItem>();
        for (var l : lists) {
            for (var kv : l) {
                if (matcher != null && !matcher.reset(kv.key()).find()) {
                    continue;
                }
                tempList.add(new DefaultEnvironmentItem(EnvironmentItemType.PROPERTY, kv.key(), kv.value(), false));
            }
        }
        if (!tempList.isEmpty()) {
            tempList.sort(Comparator.comparing(EnvironmentItem::getName));
            var expandedProperty = expandedByCategory.get(cat);
            var text = getText(getContextAccess().getBundleRegistry(), cat);
            allItems.add(new DefaultEnvironmentItem(EnvironmentItemType.CATEGORY, text, null, expandedProperty.get()) {

                @Override
                public void setExpanded(boolean expanded) {
                    expandedProperty.set(expanded);
                }
            });
            allItems.addAll(tempList);
        }
        return tempList.size();
    }
}
