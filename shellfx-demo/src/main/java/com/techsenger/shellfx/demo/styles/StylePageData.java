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

package com.techsenger.shellfx.demo.styles;

import com.techsenger.shellfx.base.i18n.I18nUtils;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.demo.i18n.DemoBundle;
import java.util.List;
import java.util.Locale;

/**
 *
 * @author Pavel Castornii
 */
final class StylePageData {

    static final String DEFAULT_STYLE_NAME = "default";

    static final String TEXT = "ABCQWZabcfgjqry";

    static final List<String> TEXTS = List.of(TEXT, TEXT, TEXT, TEXT, TEXT);

    static List<Person> createPersons(BundleRegistry registry) {
        var female = I18nUtils.getText(registry, DemoBundle.Styles.FEMALE);
        var male = I18nUtils.getText(registry, DemoBundle.Styles.MALE);
        return List.of(
                new Person("Alice", "Martin", female, getCountry("US")),
                new Person("Bob", "Johnson", male, getCountry("GB")),
                new Person("Carol", "Williams", female, getCountry("FR")),
                new Person("David", "Brown", male, getCountry("DE")),
                new Person("Eva", "Davis", female, getCountry("JP")),
                new Person("Frank", "Miller", male, getCountry("AU")),
                new Person("Grace", "Wilson", female, getCountry("IT")),
                new Person("Henry", "Moore", male, getCountry("ES")),
                new Person("Isla", "Taylor", female, getCountry("IT")),
                new Person("Jack", "Anderson", male, getCountry("NL")));
    }

    /**
     * Returns the name of the country in the current locale.
     */
    static String getCountry(String code) {
        return Locale.of("", code).getDisplayCountry();
    }

    private StylePageData() {
        // empty
    }
}
