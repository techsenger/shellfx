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

package com.techsenger.shellfx.storage.ui.place;

import com.techsenger.annotations.Nullable;
import com.techsenger.shellfx.base.icon.FontIcon;
import com.techsenger.shellfx.storage.base.StorageFile;

/**
 * A place of the places area: a directory the user goes to in one click, shown with its own label and icon.
 *
 * @param icon the icon shown next to {@link #label}, or {@code null} for a place whose icon comes from its storage.
 * @param label the display text, independent of {@link StorageFile#getName()} since the label of a personal place
 *     (e.g. &quot;Home&quot;) need not match the actual name of the directory.
 * @param directory the directory the place leads to.
 * @author Pavel Castornii
 */
public record Place(@Nullable FontIcon<?> icon, String label, StorageFile directory) {

}
