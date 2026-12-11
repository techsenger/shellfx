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

package com.techsenger.shellfx.dialogs.color;

import java.util.Locale;

/**
 * Formats and parses the opacity as the color chooser shows it: in percent, without decimal places.
 *
 * @author Pavel Castornii
 */
final class AlphaUtils {

    private static final String UNIT = "%";

    /**
     * Returns the text of an opacity in percent with the unit, for example {@code 100%}.
     *
     * @param alpha the opacity, from 0 to 1
     * @return the text of the opacity
     */
    static String format(double alpha) {
        return formatNumber(alpha) + UNIT;
    }

    /**
     * Returns the text of an opacity in percent without the unit, as it ends the text of the values.
     *
     * @param alpha the opacity, from 0 to 1
     * @return the text of the number
     */
    static String formatNumber(double alpha) {
        return String.format(Locale.ROOT, "%.0f", alpha * 100);
    }

    /**
     * Parses an opacity typed by the user, in percent, with or without the unit.
     *
     * @param text the typed text
     * @return the opacity, clamped to the range from 0 to 1
     * @throws NumberFormatException if the text is not a number
     */
    static double parse(String text) {
        var number = text.trim();
        if (number.endsWith(UNIT)) {
            number = number.substring(0, number.length() - UNIT.length()).trim();
        }
        return ColorConversions.clamp(Double.parseDouble(number) / 100);
    }

    private AlphaUtils() {
        // empty
    }
}
