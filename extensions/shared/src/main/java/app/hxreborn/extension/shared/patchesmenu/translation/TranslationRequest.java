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
package app.hxreborn.extension.shared.patchesmenu.translation;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import app.hxreborn.extension.shared.patchesmenu.update.CappedInputStream;
import app.hxreborn.extension.shared.patchesmenu.update.CheckClock;
import app.hxreborn.extension.shared.patchesmenu.update.RepositoryFiles;
import app.hxreborn.extension.shared.patchesmenu.update.TransportResponse;
import app.hxreborn.extension.shared.streams.Streams;

final class TranslationRequest {

    private static final long MAX_ANSWER_BYTES = 256L * RepositoryFiles.BYTES_PER_KIBIBYTE;

    private static final String UTF_8 = StandardCharsets.UTF_8.name();

    private TranslationRequest() {
    }

    static String form(String key, List<String> values) throws IOException {
        StringBuilder form = new StringBuilder();
        for (String value : values) {
            form.append((form.length() > 0) ? "&" : "").append(key).append('=').append(URLEncoder.encode(value, UTF_8));
        }
        return form.toString();
    }

    static String readAnswer(TransportResponse response, CheckClock clock) throws IOException {
        InputStream body = new CappedInputStream(response.body, MAX_ANSWER_BYTES, clock,
                clock.elapsedMs() + RepositoryFiles.REQUEST_DEADLINE_MS);
        return new String(Streams.readAll(body), StandardCharsets.UTF_8);
    }

}
