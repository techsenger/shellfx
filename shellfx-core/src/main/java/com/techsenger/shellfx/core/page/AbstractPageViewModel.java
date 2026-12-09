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

package com.techsenger.shellfx.core.page;

import com.techsenger.annotations.Nullable;
import com.techsenger.patternfx.mvvm.ChildComposer;
import com.techsenger.shellfx.core.area.AbstractAreaViewModel;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;

/**
 *
 * @author Pavel Castornii
 */
public abstract class AbstractPageViewModel<C extends ChildComposer> extends AbstractAreaViewModel<C>
        implements PageViewModel<C> {

    private final ReadOnlyBooleanWrapper selected = new ReadOnlyBooleanWrapper();

    private final PageItem item;

    public AbstractPageViewModel(PageParams params) {
        super(params);
        this.item = params.getItem();
    }

    @Override
    public boolean isSelected() {
        return selected.get();
    }

    @Override
    public void setSelected(boolean selected) {
        this.selected.set(selected);
    }

    @Override
    public ReadOnlyBooleanProperty selectedProperty() {
        return this.selected.getReadOnlyProperty();
    }

    @Override
    public PageItem getItem() {
        return item;
    }

    @Override
    protected PageParams getParams() {
        return (PageParams) super.getParams();
    }

    @Override
    protected @Nullable PageConfig getConfig() {
        return (PageConfig) super.getConfig();
    }
}
