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
import java.util.List;

import android.util.Log;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

final class FallbackTranslator implements TextTranslator {

    static final long FALLBACK_FIRST_MS = 30L * 60L * 1000L;

    private final TextTranslator preferred;

    private final TextTranslator fallback;

    private final CheckClock clock;

    private Long fallbackFirstUntilElapsedMs;

    FallbackTranslator(TextTranslator preferred, TextTranslator fallback, CheckClock clock) {
        this.preferred = preferred;
        this.fallback = fallback;
        this.clock = clock;
    }

    @Override
    public synchronized List<String> translate(List<String> texts, String language) throws IOException {
        boolean fallbackFirst = this.fallbackFirstUntilElapsedMs != null
                && this.clock.elapsedMs() < this.fallbackFirstUntilElapsedMs;
        TextTranslator first = fallbackFirst ? this.fallback : this.preferred;
        TextTranslator second = fallbackFirst ? this.preferred : this.fallback;
        try {
            return first.translate(texts, language);
        } catch (IOException ex) {
            Log.w(SettingsRows.LOG_TAG, "Translation moves on to the other service", ex);
        }
        List<String> translations = second.translate(texts, language);
        this.fallbackFirstUntilElapsedMs = fallbackFirst ? null
                : Long.valueOf(this.clock.elapsedMs() + FALLBACK_FIRST_MS);
        return translations;
    }

}
