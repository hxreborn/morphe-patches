/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.readera.speech.highlight;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import app.hxreborn.extension.readera.PatchSettings;

@SuppressWarnings("unused")
public final class SpeechHighlight {

    public static final String TITLE = "Spoken sentence highlight color";

    public static final String PREFERENCE_KEY = "speech_highlight_color";

    private static final List<SpeechHighlightColor> COLORS = Collections
        .unmodifiableList(Arrays.asList(SpeechHighlightColor.values()));

    private static volatile SharedPreferences cachedPreferences;

    private SpeechHighlight() {
    }

    public static int argb(int stockArgb) {
        SharedPreferences preferences = cachedPreferences;
        if (preferences == null) {
            Context context = PatchSettings.application();
            if (context == null) {
                return stockArgb;
            }
            preferences = PatchSettings.preferences(context);
            cachedPreferences = preferences;
        }
        SpeechHighlightColor color = read(preferences);
        return (color == SpeechHighlightColor.STOCK) ? stockArgb : color.argb;
    }

    public static SpeechHighlightColor selected(Context context) {
        return read(PatchSettings.preferences(context));
    }

    public static boolean save(Context context, SpeechHighlightColor color) {
        return PatchSettings.preferences(context).edit().putString(PREFERENCE_KEY, color.name()).commit();
    }

    private static SpeechHighlightColor read(SharedPreferences preferences) {
        String name;
        try {
            name = preferences.getString(PREFERENCE_KEY, SpeechHighlightColor.STOCK.name());
        } catch (ClassCastException ex) {
            Log.w(PatchSettings.LOG_TAG, "Spoken sentence color has an invalid preference type", ex);
            return SpeechHighlightColor.STOCK;
        }
        for (SpeechHighlightColor color : COLORS) {
            if (color.name().equals(name)) {
                return color;
            }
        }
        return SpeechHighlightColor.STOCK;
    }

}
