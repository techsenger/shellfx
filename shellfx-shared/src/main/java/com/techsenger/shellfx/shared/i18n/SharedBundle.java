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

package com.techsenger.shellfx.shared.i18n;

import com.techsenger.shellfx.base.i18n.TextBundle;
import com.techsenger.shellfx.base.i18n.TextKey;

/**
 * The bundle of the texts of the shared module: the keys of its texts, grouped by their prefixes and
 * listed in the order of the bundle files.
 *
 * @author Pavel Castornii
 */
public final class SharedBundle implements TextBundle {

    /**
     * The texts of the find components.
     */
    public static final class Find {

        public static final TextKey LABEL = new TextKey(SharedBundle.class, "find.label");

        public static final TextKey MATCH_CASE = new TextKey(SharedBundle.class, "find.matchCase");

        public static final TextKey NEXT = new TextKey(SharedBundle.class, "find.next");

        public static final TextKey PREVIOUS = new TextKey(SharedBundle.class, "find.previous");

        public static final TextKey WHOLE_WORD = new TextKey(SharedBundle.class, "find.wholeWord");

        public static final TextKey REGULAR_EXPRESSION = new TextKey(SharedBundle.class, "find.regularExpression");

        public static final TextKey HIGHLIGHT_ALL = new TextKey(SharedBundle.class, "find.highlightAll");

        private Find() {
            // empty
        }
    }

    private SharedBundle() {
        // empty
    }
}
