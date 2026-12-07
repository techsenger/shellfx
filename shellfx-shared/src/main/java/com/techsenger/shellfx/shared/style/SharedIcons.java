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

package com.techsenger.shellfx.shared.style;

import com.techsenger.shellfx.base.icon.FontIcon;
import com.techsenger.shellfx.material.icon.StyleFontIcon;

/**
 *
 * @author Pavel Castornii
 */
public interface SharedIcons {

    FontIcon<?> CHEVRON_UP = new StyleFontIcon("chevron-up-icon");

    FontIcon<?> CHEVRON_DOWN = new StyleFontIcon("chevron-down-icon");

    FontIcon<?> MATCH_CASE = new StyleFontIcon("match-case-icon");

    FontIcon<?> WHOLE_WORD = new StyleFontIcon("whole-word-icon");

    FontIcon<?> REG_EXP = new StyleFontIcon("reg-exp-icon");

    FontIcon<?> HIGHLIGHT = new StyleFontIcon("highlight-icon");

    FontIcon<?> ADD = new StyleFontIcon("add-icon");

    FontIcon<?> REMOVE = new StyleFontIcon("remove-icon");
}
