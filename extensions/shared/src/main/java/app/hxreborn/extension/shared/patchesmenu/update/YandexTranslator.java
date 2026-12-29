/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */
package app.hxreborn.extension.shared.patchesmenu.update;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.shared.streams.Streams;

final class YandexTranslator implements TextTranslator {

    static final String URL_PREFIX = "https://translate.yandex.net/api/v1/tr.json/translate?srv=android&format=text&lang=en-";

    private static final String REQUEST_ID_PARAMETER = "&ucid=";

    private static final long MAX_RESPONSE_BYTES = 256L * RepositoryFiles.BYTES_PER_KIBIBYTE;

    private static final String UTF_8 = StandardCharsets.UTF_8.name();

    private static final Map<String, String> YANDEX_CODES = Map.of("zh-CN", "zh", "pt-PT", "pt", "nb", "no", "iw", "he",
            "in", "id", "fil", "tl");

    private final Transport transport;

    private final CheckClock clock;

    YandexTranslator(Transport transport, CheckClock clock) {
        this.transport = transport;
        this.clock = clock;
    }

    @Override
    public List<String> translate(List<String> texts, String language) throws IOException {
        String known = YANDEX_CODES.get(language);
        String requestId = UUID.randomUUID().toString().replace("-", "");
        StringBuilder form = new StringBuilder();
        for (String text : texts) {
            form.append((form.length() > 0) ? "&text=" : "text=").append(URLEncoder.encode(text, UTF_8));
        }
        TransportResponse response = this.transport.post(URL_PREFIX
                + URLEncoder.encode((known != null) ? known : language, UTF_8) + REQUEST_ID_PARAMETER + requestId,
                form.toString());
        try {
            if (response.status != HttpURLConnection.HTTP_OK) {
                throw new IOException("Yandex answered with status " + response.status);
            }
            InputStream body = new CappedInputStream(response.body, MAX_RESPONSE_BYTES, this.clock,
                    this.clock.elapsedMs() + RepositoryFiles.REQUEST_DEADLINE_MS);
            List<String> translations = read(new String(Streams.readAll(body), StandardCharsets.UTF_8));
            if (translations.size() != texts.size() || translations.contains("")) {
                throw new IOException("Yandex answer is incomplete");
            }
            return translations;
        } finally {
            response.close();
        }
    }

    private static List<String> read(String body) throws IOException {
        try {
            JSONArray texts = new JSONObject(body).getJSONArray("text");
            List<String> translations = new ArrayList<>();
            for (int index = 0; index < texts.length(); index++) {
                Object translation = texts.get(index);
                translations.add((translation instanceof String) ? GoogleTranslator.clean((String) translation) : "");
            }
            return translations;
        } catch (JSONException ex) {
            throw new IOException("Yandex answer is unreadable", ex);
        }
    }

}
