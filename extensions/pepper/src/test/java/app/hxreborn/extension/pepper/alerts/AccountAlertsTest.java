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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.database.sqlite.SQLiteDatabase;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public final class AccountAlertsTest {

    private static final String ALERTS_TABLE = "CREATE TABLE subscribed_keyword_alerts ("
            + "subscribed_keyword_alerts_label TEXT NOT NULL, subscribed_keyword_alerts_temperature INTEGER NOT NULL, "
            + "subscribed_keyword_alerts_min_price INTEGER, subscribed_keyword_alerts_max_price INTEGER)";

    private static final String USER_TABLE = "CREATE TABLE authenticated_user ("
            + "authenticated_user_key TEXT NOT NULL, authenticated_user_value TEXT)";

    private final File alertsFile = RuntimeEnvironment.getApplication().getDatabasePath("alerts-test.db");

    private final File userFile = RuntimeEnvironment.getApplication().getDatabasePath("user-test.db");

    @After
    public void deleteDatabases() {
        SQLiteDatabase.deleteDatabase(this.alertsFile);
        SQLiteDatabase.deleteDatabase(this.userFile);
    }

    @Test
    public void keywordsIgnoreCaseAndSurroundingSpaces() {
        LocalAlert upper = new LocalAlert("a", " PS5 Slim ", null, null, 0);
        LocalAlert lower = new LocalAlert("b", "ps5 slim", null, null, 0);

        assertEquals(Collections.singleton("ps5 slim"), AccountAlerts.keywordsOf(Arrays.asList(upper, lower)));
    }

    @Test
    public void missingAppDatabasesReadAsSignedOutWithoutAlerts() {
        AccountAlerts account = new AccountAlerts(this.alertsFile, this.userFile);

        assertFalse(account.isSignedIn());
        assertTrue(account.alerts().isEmpty());
    }

    @Test
    public void accountAlertsKeepKeywordTemperatureAndPrices() {
        try (SQLiteDatabase db = SQLiteDatabase.openOrCreateDatabase(this.alertsFile, null)) {
            db.execSQL(ALERTS_TABLE);
            db.execSQL("INSERT INTO subscribed_keyword_alerts VALUES ('lego', 100, NULL, 50)");
        }

        List<LocalAlert> alerts = new AccountAlerts(this.alertsFile, this.userFile).alerts();

        assertEquals(1, alerts.size());
        assertEquals("lego", alerts.get(0).getKeyword());
        assertEquals(100, alerts.get(0).getMinTemperature());
        assertNull(alerts.get(0).getMinPrice());
        assertEquals(Integer.valueOf(50), alerts.get(0).getMaxPrice());
    }

    @Test
    public void storedAccessTokenAndSecretMeanSignedIn() {
        try (SQLiteDatabase db = SQLiteDatabase.openOrCreateDatabase(this.userFile, null)) {
            db.execSQL(USER_TABLE);
            db.execSQL("INSERT INTO authenticated_user VALUES ('user_id', '1')");
        }
        AccountAlerts account = new AccountAlerts(this.alertsFile, this.userFile);
        assertFalse(account.isSignedIn());

        try (SQLiteDatabase db = SQLiteDatabase.openOrCreateDatabase(this.userFile, null)) {
            db.execSQL("INSERT INTO authenticated_user VALUES ('access_token', 'token')");
        }
        assertFalse(account.isSignedIn());

        try (SQLiteDatabase db = SQLiteDatabase.openOrCreateDatabase(this.userFile, null)) {
            db.execSQL("INSERT INTO authenticated_user VALUES ('access_token_secret', 'secret')");
        }

        assertTrue(account.isSignedIn());
        assertEquals("token", account.token().getToken());
        assertEquals("secret", account.token().getSecret());
    }

    @Test
    public void databaseWithoutTheTablesReadsAsEmpty() {
        SQLiteDatabase.openOrCreateDatabase(this.alertsFile, null).close();
        SQLiteDatabase.openOrCreateDatabase(this.userFile, null).close();
        AccountAlerts account = new AccountAlerts(this.alertsFile, this.userFile);

        assertFalse(account.isSignedIn());
        assertTrue(account.alerts().isEmpty());
    }

}
