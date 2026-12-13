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

package com.techsenger.shellfx.base.i18n;

import com.techsenger.shellfx.base.registries.BundleRegistry;
import java.util.MissingResourceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Gets the texts of the bundles in the way every control wants them: a gap in the bundles is seen in the UI and is
 * logged, and never fails the control.
 *
 * @author Pavel Castornii
 */
public final class I18nUtils {

    private static final Logger logger = LoggerFactory.getLogger(I18nUtils.class);

    /**
     * Returns the text of a key.
     *
     * @param registry the registry of the bundles
     * @param textKey the address of the text
     * @return the text or, if there is no such bundle or text, the key in the form {@code !key!} so that the gap is
     *     seen in the UI; the gap is logged
     */
    public static String getText(BundleRegistry registry, TextKey textKey) {
        var bundle = registry.getBundle(textKey.bundleClass());
        if (bundle == null) {
            logger.warn("No bundle {} for the text {}", textKey.bundleClass().getName(), textKey.key());
        } else {
            try {
                return bundle.getString(textKey.key());
            } catch (MissingResourceException ex) {
                logger.warn("No text {} in the bundle {}", textKey.key(), textKey.bundleClass().getName());
            }
        }
        return "!" + textKey.key() + "!";
    }

    private I18nUtils() {
        // empty
    }
}
