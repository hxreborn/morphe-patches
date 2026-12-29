/*
 * Copyright 2026 Morphe.
 * Copyright © 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from MorpheApp/morphe-manager:
 * https://github.com/MorpheApp/morphe-manager/commit/158e4305bad40e2424e165a9df6d3a767cb88f72
 * Commit 158e4305bad40e2424e165a9df6d3a767cb88f72 (2026-12-27),
 * app/src/main/java/app/morphe/manager/domain/translation/ContentTranslator.kt
 * https://github.com/MorpheApp/morphe-manager/commit/92139f210a79dfb2867c2a2c109728df06c8ff92
 * Commit 92139f210a79dfb2867c2a2c109728df06c8ff92 (2026-12-23),
 * app/src/main/java/app/morphe/manager/domain/translation/TranslationLanguage.kt
 * Changed for this project in 2026.
 */
package app.hxreborn.extension.shared.patchesmenu.update;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import android.text.TextUtils;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.streams.Streams;

final class GoogleTranslator implements TextTranslator {

    static final long REST_AFTER_REFUSAL_MS = 30L * 60L * 1000L;

    private static final int HTTP_TOO_MANY_REQUESTS = 429;

    private static final long MAX_RESPONSE_BYTES = 256L * RepositoryFiles.BYTES_PER_KIBIBYTE;

    private static final String UTF_8 = StandardCharsets.UTF_8.name();

    private static final String LINE_BREAK = "\n";

    private static final String ZERO_WIDTH_SPACE = "\u200b";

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

    private final Transport transport;

    private final CheckClock clock;

    private final Map<GoogleService, Long> restingUntilElapsedMs = new EnumMap<>(GoogleService.class);

    GoogleTranslator(Transport transport, CheckClock clock) {
        this.transport = transport;
        this.clock = clock;
    }

    static String languageCode(List<Locale> readerLanguages) {
        for (Locale reader : readerLanguages) {
            String code = languageCode(reader);
            if (code != null) {
                return code;
            }
        }
        return null;
    }

    private static String languageCode(Locale reader) {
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

    @Override
    public synchronized List<String> translate(List<String> phrases, String language) throws IOException {
        for (GoogleService service : GoogleService.values()) {
            Long restingUntil = this.restingUntilElapsedMs.get(service);
            if (restingUntil != null && this.clock.elapsedMs() < restingUntil) {
                continue;
            }
            try {
                List<String> translations = ask(service, phrases, language);
                if (translations != null) {
                    return translations;
                }
            } catch (SocketTimeoutException ex) {
                throw ex;
            } catch (IOException ex) {
                Log.w(SettingsRows.LOG_TAG, service + " translation could not be reached", ex);
            }
        }
        throw new IOException("Google did not translate");
    }

    private List<String> ask(GoogleService service, List<String> phrases, String language) throws IOException {
        TransportResponse response = this.transport.post(service.urlPrefix + URLEncoder.encode(language, UTF_8),
                form(service, phrases));
        try {
            if (response.status == HTTP_TOO_MANY_REQUESTS) {
                this.restingUntilElapsedMs.put(service, this.clock.elapsedMs() + REST_AFTER_REFUSAL_MS);
            }
            if (response.status != HttpURLConnection.HTTP_OK) {
                Log.w(SettingsRows.LOG_TAG, service + " translation answered with status " + response.status);
                return null;
            }
            InputStream body = new CappedInputStream(response.body, MAX_RESPONSE_BYTES, this.clock,
                    this.clock.elapsedMs() + RepositoryFiles.REQUEST_DEADLINE_MS);
            List<String> translations = read(service, new String(Streams.readAll(body), StandardCharsets.UTF_8));
            if (service == GoogleService.GTX && translations != null && translations.size() != phrases.size()
                    && phrases.size() > 1) {
                return askInHalves(service, phrases, language);
            }
            if (translations == null || translations.size() != phrases.size() || translations.contains("")) {
                Log.w(SettingsRows.LOG_TAG, service + " translation answer is unreadable or incomplete");
                return null;
            }
            return translations;
        } finally {
            response.close();
        }
    }

    private List<String> askInHalves(GoogleService service, List<String> phrases, String language) throws IOException {
        int middle = phrases.size() / 2;
        List<String> first = ask(service, phrases.subList(0, middle), language);
        List<String> second = (first != null) ? ask(service, phrases.subList(middle, phrases.size()), language) : null;
        if (second == null) {
            return null;
        }
        List<String> translations = new ArrayList<>(first);
        translations.addAll(second);
        return translations;
    }

    private static String form(GoogleService service, List<String> phrases) throws IOException {
        if (service == GoogleService.GTX) {
            return "q=" + URLEncoder.encode(TextUtils.join(LINE_BREAK, phrases), UTF_8);
        }
        StringBuilder form = new StringBuilder();
        for (String phrase : phrases) {
            if (form.length() > 0) {
                form.append('&');
            }
            form.append("q=").append(URLEncoder.encode(phrase, UTF_8));
        }
        return form.toString();
    }

    private static List<String> read(GoogleService service, String body) {
        try {
            JSONArray answer = new JSONArray(body);
            List<String> translations = new ArrayList<>();
            if (service == GoogleService.GTX) {
                for (String line : joinedSentences(answer.getJSONArray(0)).split(LINE_BREAK, -1)) {
                    translations.add(clean(line));
                }
                return translations;
            }
            for (int index = 0; index < answer.length(); index++) {
                Object translation = answer.get(index);
                if (!(translation instanceof String)) {
                    return null;
                }
                translations.add(clean((String) translation));
            }
            return translations;
        } catch (JSONException ex) {
            return null;
        }
    }

    private static String joinedSentences(JSONArray sentences) throws JSONException {
        StringBuilder text = new StringBuilder();
        for (int index = 0; index < sentences.length(); index++) {
            Object translation = sentences.getJSONArray(index).get(0);
            if (!(translation instanceof String)) {
                throw new JSONException("Sentence " + index + " is not text");
            }
            text.append((String) translation);
        }
        return text.toString();
    }

    static String clean(String translation) {
        return translation.replace(ZERO_WIDTH_SPACE, "").trim();
    }

}
