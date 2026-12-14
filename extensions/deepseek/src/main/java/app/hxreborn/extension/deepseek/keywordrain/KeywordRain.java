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
package app.hxreborn.extension.deepseek.keywordrain;

import android.app.Activity;
import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class KeywordRain {

    private static final ResumedActivityTracker TRACKER = new ResumedActivityTracker();

    private KeywordRain() {
    }

    public static void install(Application application) {
        application.registerActivityLifecycleCallbacks(TRACKER);
    }

    public static void onSend(String prompt, String action) {
        if (action != null) {
            return;
        }
        try {
            String emoji = RainRules.parse(PatchSettings.activeText(PatchSettings.KEYWORD_RAIN)).emojiFor(prompt);
            if (emoji != null) {
                new Handler(Looper.getMainLooper()).post(() -> rain(emoji));
            }
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Emoji rain could not read the sent message", ex);
        }
    }

    static String saved() {
        return PatchSettings.text(PatchSettings.KEYWORD_RAIN);
    }

    static boolean save(String typed) {
        String previous = saved();
        if (PatchSettings.setText(PatchSettings.KEYWORD_RAIN, RainRules.parse(typed).toText())) {
            return true;
        }
        PatchSettings.setText(PatchSettings.KEYWORD_RAIN, previous);
        return false;
    }

    private static void rain(String emoji) {
        Activity activity = TRACKER.resumed();
        if (activity == null) {
            return;
        }
        try {
            RainView.start(activity, emoji);
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Emoji rain could not start", ex);
        }
    }

}
