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
package app.hxreborn.extension.pepper.alerts;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.util.Log;

import app.hxreborn.extension.pepper.auth.AccountToken;

final class AccountAlerts {

    private static final String LOG_TAG = "hxPepper";

    private static final String ALERTS_QUERY = "SELECT subscribed_keyword_alerts_label, "
            + "subscribed_keyword_alerts_temperature, subscribed_keyword_alerts_min_price, "
            + "subscribed_keyword_alerts_max_price FROM subscribed_keyword_alerts";

    private static final String TOKEN_QUERY = "SELECT authenticated_user_key, authenticated_user_value "
            + "FROM authenticated_user WHERE authenticated_user_key IN ('access_token', 'access_token_secret') "
            + "AND authenticated_user_value != ''";

    private static final String ACCESS_TOKEN_KEY = "access_token";

    private static final int LABEL_COLUMN = 0;

    private static final int TEMPERATURE_COLUMN = 1;

    private static final int MIN_PRICE_COLUMN = 2;

    private static final int MAX_PRICE_COLUMN = 3;

    private final File alertsDatabase;

    private final File userDatabase;

    AccountAlerts(File alertsDatabase, File userDatabase) {
        this.alertsDatabase = alertsDatabase;
        this.userDatabase = userDatabase;
    }

    static AccountAlerts of(Context context) {
        return new AccountAlerts(context.getDatabasePath(LocalAlerts.alertsDatabaseName()),
                context.getDatabasePath(LocalAlerts.userDatabaseName()));
    }

    boolean isSignedIn() {
        return token() != null;
    }

    AccountToken token() {
        if (!this.userDatabase.exists()) {
            return null;
        }
        String token = null;
        String secret = null;
        try (SQLiteDatabase db = openReadOnly(this.userDatabase); Cursor cursor = db.rawQuery(TOKEN_QUERY, null)) {
            while (cursor.moveToNext()) {
                if (ACCESS_TOKEN_KEY.equals(cursor.getString(0))) {
                    token = cursor.getString(1);
                } else {
                    secret = cursor.getString(1);
                }
            }
        } catch (SQLiteException ex) {
            Log.w(LOG_TAG, "Signed-in user could not be read", ex);
            return null;
        }
        return (token != null && secret != null) ? new AccountToken(token, secret) : null;
    }

    List<LocalAlert> alerts() {
        if (!this.alertsDatabase.exists()) {
            return Collections.emptyList();
        }
        List<LocalAlert> alerts = new ArrayList<>();
        try (SQLiteDatabase db = openReadOnly(this.alertsDatabase); Cursor cursor = db.rawQuery(ALERTS_QUERY, null)) {
            while (cursor.moveToNext()) {
                alerts.add(new LocalAlert(UUID.randomUUID().toString(), cursor.getString(LABEL_COLUMN),
                        optionalInt(cursor, MIN_PRICE_COLUMN), optionalInt(cursor, MAX_PRICE_COLUMN),
                        cursor.getInt(TEMPERATURE_COLUMN)));
            }
        } catch (SQLiteException ex) {
            Log.w(LOG_TAG, "Account alerts could not be read", ex);
            return Collections.emptyList();
        }
        return alerts;
    }

    static Set<String> keywordsOf(List<LocalAlert> alerts) {
        Set<String> keywords = new HashSet<>();
        for (LocalAlert alert : alerts) {
            keywords.add(alert.normalizedKeyword());
        }
        return keywords;
    }

    private static SQLiteDatabase openReadOnly(File database) {
        return SQLiteDatabase.openDatabase(database.getPath(), null, SQLiteDatabase.OPEN_READONLY);
    }

    private static Integer optionalInt(Cursor cursor, int column) {
        return cursor.isNull(column) ? null : Integer.valueOf(cursor.getInt(column));
    }

}
