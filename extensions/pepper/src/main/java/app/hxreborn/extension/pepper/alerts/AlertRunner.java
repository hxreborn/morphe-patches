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

import java.util.List;

import android.content.Context;
import android.util.Log;

import app.hxreborn.extension.pepper.auth.SigningCredentials;

final class AlertRunner {

    private static final String LOG_TAG = "hxPepper";

    private static final Object RUN_LOCK = new Object();

    private AlertRunner() {
    }

    static void run(Context context) {
        synchronized (RUN_LOCK) {
            LocalAlertStore store = new LocalAlertStore(context);
            if (store.isEmpty()) {
                AlertScheduler.ensureScheduled(context);
                return;
            }
            SigningCredentials credentials = store.credentials();
            if (credentials == null) {
                Log.w(LOG_TAG, "Signing material is not stored yet, open the app once while online");
                return;
            }
            List<AlertMatch> matches = AlertPoller.poll(store,
                    new DealSearch(context, credentials, context.getString(LocalAlerts.domainResourceId())),
                    AccountAlerts.keywordsOf(AccountAlerts.of(context).alerts()));
            for (AlertMatch match : matches) {
                AlertNotifications.post(context, match);
            }
        }
    }

}
