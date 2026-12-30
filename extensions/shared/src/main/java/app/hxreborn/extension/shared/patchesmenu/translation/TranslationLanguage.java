/*
 * Copyright 2026 Morphe.
 * Copyright © 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from MorpheApp/morphe-manager:
 * https://github.com/MorpheApp/morphe-manager/commit/92139f210a79dfb2867c2a2c109728df06c8ff92
 * Commit 92139f210a79dfb2867c2a2c109728df06c8ff92 (2026-12-23),
 * app/src/main/java/app/morphe/manager/domain/translation/TranslationLanguage.kt
 * Changed for this project in 2026.
 */
package app.hxreborn.extension.shared.patchesmenu.translation;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

final class TranslationLanguage {

    private static final String CHINESE = "zh";

    private static final String SIMPLIFIED_CHINESE = "zh-CN";

    private static final String TRADITIONAL_CHINESE = "zh-TW";

    private static final String TRADITIONAL_SCRIPT = "Hant";

    private static final Set<String> TRADITIONAL_CHINESE_REGIONS = Set.of("TW", "HK", "MO");

    private static final String PORTUGUESE = "pt";

    private static final String PORTUGAL = "PT";

    private static final String EUROPEAN_PORTUGUESE = "pt-PT";

    private static final String PUNJABI = "pa";

    private static final String PAKISTAN = "PK";

    private static final String ARABIC_SCRIPT = "Arab";

    private static final String SHAHMUKHI_PUNJABI = "pa-Arab";

    private static final Set<String> REFUSED_LANGUAGES = Set.of("ast", "brx", "ia", "kab", "ks", "nds", "pcm", "rm");

    private static final Map<String, String> CLOSEST_LANGUAGES = Map.of("nn", "no", "gsw", "de");

    private TranslationLanguage() {
    }

    static String code(List<Locale> readerLanguages) {
        for (Locale reader : readerLanguages) {
            String code = code(reader);
            if (code != null) {
                return code;
            }
        }
        return null;
    }

    private static String code(Locale reader) {
        String language = reader.getLanguage();
        if (language.isEmpty() || Locale.ENGLISH.getLanguage().equals(language)
                || REFUSED_LANGUAGES.contains(language)) {
            return null;
        }
        if (CHINESE.equals(language)) {
            boolean traditional = reader.getScript().isEmpty()
                    ? TRADITIONAL_CHINESE_REGIONS.contains(reader.getCountry())
                    : TRADITIONAL_SCRIPT.equals(reader.getScript());
            return traditional ? TRADITIONAL_CHINESE : SIMPLIFIED_CHINESE;
        }
        if (PORTUGUESE.equals(language) && PORTUGAL.equals(reader.getCountry())) {
            return EUROPEAN_PORTUGUESE;
        }
        if (PUNJABI.equals(language)
                && (ARABIC_SCRIPT.equals(reader.getScript()) || PAKISTAN.equals(reader.getCountry()))) {
            return SHAHMUKHI_PUNJABI;
        }
        String closest = CLOSEST_LANGUAGES.get(language);
        return (closest != null) ? closest : language;
    }

}
