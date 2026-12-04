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

package com.techsenger.shellfx.storage.ui.view;

import com.techsenger.patternfx.mvvm.ParentView;
import com.techsenger.patternfx.mvvm.ParentViewModel;

/**
 * A view of a component that exposes a file of a storage for actions of other plugins and modules. They register their
 * controls for this type, so they work with any such component without depending on its module.
 *
 * @param <VM> the type of the view model of the component
 * @author Pavel Castornii
 */
public interface ActionFileOwnerView<VM extends ParentViewModel<?> & ActionFileOwnerPort> extends ParentView<VM> {

}
