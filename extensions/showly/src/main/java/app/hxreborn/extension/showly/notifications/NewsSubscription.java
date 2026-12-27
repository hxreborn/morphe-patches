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
package app.hxreborn.extension.showly.notifications;

import java.util.Map;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;

@SuppressWarnings("unused")
public final class NewsSubscription {

    static final String TOKEN_STORE = "com.google.android.gms.appid";

    static final String TOKEN_KEY_MARKER = "|T|";

    static final String UNSUBSCRIBE = "U";

    static final String NO_OPERATION = "";

    static final String PREFERENCES = "hxreborn_news_subscription";

    @SuppressLint("StaticFieldLeak")
    private static volatile Context application;

    private NewsSubscription() {
    }

    public static void setContext(Context context) {
        application = context.getApplicationContext();
    }

    public static String operationFor(String topic) {
        String token = pushToken();
        if (token == null || token.equals(unsubscribedTokens().getString(topic, null))) {
            return NO_OPERATION;
        }
        return UNSUBSCRIBE;
    }

    public static void saveUnsubscribed(String topic) {
        unsubscribedTokens().edit().putString(topic, pushToken()).apply();
    }

    private static SharedPreferences unsubscribedTokens() {
        return application.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    private static String pushToken() {
        SharedPreferences store = application.getSharedPreferences(TOKEN_STORE, Context.MODE_PRIVATE);
        for (Map.Entry<String, ?> entry : store.getAll().entrySet()) {
            if (entry.getKey().contains(TOKEN_KEY_MARKER)) {
                return String.valueOf(entry.getValue());
            }
        }
        return null;
    }

}
