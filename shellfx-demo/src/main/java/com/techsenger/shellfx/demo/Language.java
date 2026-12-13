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

package com.techsenger.shellfx.demo;

import java.util.Arrays;
import java.util.Locale;

/**
 * The languages the demo can be run in, in the alphabetical order of their English names, which are also their texts.
 *
 * @author Pavel Castornii
 */
public enum Language {

    ALBANIAN("Albanian", Locale.of("sq")),

    BELARUSIAN("Belarusian", Locale.of("be")),

    BULGARIAN("Bulgarian", Locale.of("bg")),

    CATALAN("Catalan", Locale.of("ca")),

    CROATIAN("Croatian", Locale.of("hr")),

    CZECH("Czech", Locale.of("cs")),

    DANISH("Danish", Locale.of("da")),

    DUTCH("Dutch", Locale.of("nl")),

    ENGLISH("English", Locale.of("en")),

    ESTONIAN("Estonian", Locale.of("et")),

    FILIPINO("Filipino", Locale.of("fil")),

    FINNISH("Finnish", Locale.of("fi")),

    FRENCH("French", Locale.of("fr")),

    GERMAN("German", Locale.of("de")),

    GREEK("Greek", Locale.of("el")),

    HUNGARIAN("Hungarian", Locale.of("hu")),

    INDONESIAN("Indonesian", Locale.of("id")),

    ITALIAN("Italian", Locale.of("it")),

    KAZAKH("Kazakh", Locale.of("kk")),

    LATVIAN("Latvian", Locale.of("lv")),

    LITHUANIAN("Lithuanian", Locale.of("lt")),

    MALAY("Malay", Locale.of("ms")),

    NORWEGIAN("Norwegian", Locale.of("nb")),

    POLISH("Polish", Locale.of("pl")),

    PORTUGUESE("Portuguese", Locale.of("pt", "BR")),

    ROMANIAN("Romanian", Locale.of("ro")),

    RUSSIAN("Russian", Locale.of("ru")),

    SERBIAN("Serbian", Locale.of("sr")),

    SLOVAK("Slovak", Locale.of("sk")),

    SLOVENIAN("Slovenian", Locale.of("sl")),

    SPANISH("Spanish", Locale.of("es")),

    SWAHILI("Swahili", Locale.of("sw")),

    SWEDISH("Swedish", Locale.of("sv")),

    TURKISH("Turkish", Locale.of("tr")),

    UKRAINIAN("Ukrainian", Locale.of("uk")),

    UZBEK("Uzbek", Locale.of("uz")),

    VIETNAMESE("Vietnamese", Locale.of("vi"));

    /**
     * Returns the language of a locale, whatever its country is.
     *
     * @param locale the locale
     * @return the language or {@link #ENGLISH} if the demo does not have the language of the locale
     */
    public static Language of(Locale locale) {
        return Arrays.stream(values())
                .filter(l -> l.locale.getLanguage().equals(locale.getLanguage()))
                .findFirst()
                .orElse(ENGLISH);
    }

    private final String englishName;

    private final Locale locale;

    Language(String englishName, Locale locale) {
        this.englishName = englishName;
        this.locale = locale;
    }

    public Locale getLocale() {
        return locale;
    }

    @Override
    public String toString() {
        return englishName;
    }
}
