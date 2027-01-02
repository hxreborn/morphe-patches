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
package hx.subtitles;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.content.Context;
import android.database.sqlite.SQLiteException;
import android.util.Log;
import hx.platform.AssetConfig;
import hx.platform.PatchSwitches;
import hx.util.Logs;

public final class SearchLanguages {

    public static final String HIDDEN_KEY = "hidden_subtitle_search_languages";

    private static final String ASSET = "hx_subtitle_search_languages";

    private static final String PERSIAN = "fa";

    private SearchLanguages() {
    }

    public static void installIfEnabled(Context context) {
        int panelId;
        try (InputStream asset = context.getAssets().open(ASSET)) {
            panelId = AssetConfig.parse(ASSET, asset).requireId("panel_id");
        } catch (FileNotFoundException ex) {
            return;
        } catch (IOException ex) {
            Log.e(Logs.TAG, "cannot read " + ASSET, ex);
            return;
        }
        Context application = context.getApplicationContext();
        PanelWatcher.register(context, panelId,
                (activity,
                        panel) -> new Thread(() -> apply(application, Collections.emptySet()), "hx-subtitle-languages")
                            .start());
        Log.i(Logs.TAG, "subtitle search languages installed");
    }

    public static List<SubtitleLanguage> offered(Context context) {
        Set<String> codes = hidden(context);
        codes.add(PERSIAN);
        try (LanguageTable table = LanguageTable.open(context)) {
            if (table != null) {
                codes.addAll(table.codes());
            }
        } catch (SQLiteException ex) {
            Log.e(Logs.TAG, "cannot read the subtitle search languages", ex);
        }
        List<SubtitleLanguage> offered = new ArrayList<>();
        for (SubtitleLanguage language : SubtitleLanguage.OFFERED) {
            if (codes.contains(language.code)) {
                offered.add(language);
            }
        }
        return offered;
    }

    public static HashSet<String> hidden(Context context) {
        return new HashSet<>(PatchSwitches.preferences(context).getStringSet(HIDDEN_KEY, Collections.emptySet()));
    }

    public static boolean saveHidden(Context context, Set<String> codes) {
        Set<String> hiddenBefore = hidden(context);
        if (!PatchSwitches.preferences(context).edit().putStringSet(HIDDEN_KEY, codes).commit()) {
            return false;
        }
        apply(context, hiddenBefore);
        return true;
    }

    static void apply(LanguageTable table, Set<String> hidden, Set<String> hiddenBefore) {
        for (SubtitleLanguage language : SubtitleLanguage.OFFERED) {
            if (hidden.contains(language.code)) {
                table.remove(language);
            } else if (PERSIAN.equals(language.code) || hiddenBefore.contains(language.code)) {
                table.add(language);
            }
        }
    }

    private static synchronized void apply(Context context, Set<String> hiddenBefore) {
        try (LanguageTable table = LanguageTable.open(context)) {
            if (table != null) {
                apply(table, hidden(context), hiddenBefore);
            }
        } catch (SQLiteException ex) {
            Log.e(Logs.TAG, "subtitle search languages not applied", ex);
        }
    }

}
