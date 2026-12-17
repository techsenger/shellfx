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

import java.text.Collator;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * The languages ShellFX is translated into; the text of a language is its own name written by hand, e.g.
 * {@code Deutsch}, so it does not depend on the locale data of the JVM.
 *
 * @author Pavel Castornii
 */
public enum Language {

    ALBANIAN("Shqip", Locale.of("sq")),

    BELARUSIAN("Беларуская", Locale.of("be")),

    BULGARIAN("Български", Locale.of("bg")),

    CATALAN("Català", Locale.of("ca")),

    CROATIAN("Hrvatski", Locale.of("hr")),

    CZECH("Čeština", Locale.of("cs")),

    DANISH("Dansk", Locale.of("da")),

    DUTCH("Nederlands", Locale.of("nl")),

    ENGLISH("English", Locale.of("en")),

    ESTONIAN("Eesti", Locale.of("et")),

    FILIPINO("Filipino", Locale.of("fil")),

    FINNISH("Suomi", Locale.of("fi")),

    FRENCH("Français", Locale.of("fr")),

    GERMAN("Deutsch", Locale.of("de")),

    GREEK("Ελληνικά", Locale.of("el")),

    HUNGARIAN("Magyar", Locale.of("hu")),

    INDONESIAN("Bahasa Indonesia", Locale.of("id")),

    ITALIAN("Italiano", Locale.of("it")),

    KAZAKH("Қазақша", Locale.of("kk")),

    LATVIAN("Latviešu", Locale.of("lv")),

    LITHUANIAN("Lietuvių", Locale.of("lt")),

    MALAY("Bahasa Melayu", Locale.of("ms")),

    NORWEGIAN("Norsk", Locale.of("nb")),

    POLISH("Polski", Locale.of("pl")),

    PORTUGUESE("Português", Locale.of("pt", "BR")),

    ROMANIAN("Română", Locale.of("ro")),

    RUSSIAN("Русский", Locale.of("ru")),

    SERBIAN("Српски", Locale.of("sr")),

    SLOVAK("Slovenčina", Locale.of("sk")),

    SLOVENIAN("Slovenščina", Locale.of("sl")),

    SPANISH("Español", Locale.of("es")),

    SWAHILI("Kiswahili", Locale.of("sw")),

    SWEDISH("Svenska", Locale.of("sv")),

    TURKISH("Türkçe", Locale.of("tr")),

    UKRAINIAN("Українська", Locale.of("uk")),

    UZBEK("Oʻzbekcha", Locale.of("uz")),

    VIETNAMESE("Tiếng Việt", Locale.of("vi"));

    /**
     * Returns the language of a locale, whatever its country is.
     *
     * @param locale the locale
     * @return the language or {@link #ENGLISH} if there is no language of the locale
     */
    public static Language of(Locale locale) {
        return Arrays.stream(values())
                .filter(l -> l.locale.getLanguage().equals(locale.getLanguage()))
                .findFirst()
                .orElse(ENGLISH);
    }

    /**
     * Sorts languages in the order a user looks for them: by their own names, or by their English names if the own
     * name is not written in Latin letters.
     *
     * @param languages the languages to sort, which are not changed
     * @return a new sorted list
     */
    public static List<Language> sort(Collection<Language> languages) {
        return languages.stream()
                .sorted(Comparator.comparing(Language::getSortName, Collator.getInstance(Locale.ROOT)))
                .toList();
    }

    private final String name;

    private final Locale locale;

    Language(String name, Locale locale) {
        this.name = name;
        this.locale = locale;
    }

    public Locale getLocale() {
        return locale;
    }

    @Override
    public String toString() {
        return name;
    }

    private String getSortName() {
        var script = Character.UnicodeScript.of(name.codePointAt(0));
        return script == Character.UnicodeScript.LATIN ? name : name();
    }
}
