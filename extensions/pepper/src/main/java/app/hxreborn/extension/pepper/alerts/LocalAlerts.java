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

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.os.Parcelable;
import android.view.Menu;
import android.view.MenuItem;

@SuppressWarnings("unused")
public final class LocalAlerts {

    private static final int MENU_ITEM_ID = 0x68785041;

    private static final String MENU_TITLE = "Local keyword alerts";

    private static volatile Application application;

    private LocalAlerts() {
    }

    public static void initialize(final Application host) {
        application = host;
        new Thread(new Runnable() {
            @Override
            public void run() {
                AlertScheduler.ensureScheduled(host);
            }
        }, "hxAlertSchedule").start();
    }

    public static boolean handleSignInPrompt(Parcelable payload, int payloadKind) {
        Application context = application;
        if (context == null) {
            return false;
        }
        LocalAlert candidate = AlertPayloads.decode(payload, payloadKind);
        if (candidate == null) {
            return false;
        }
        LocalAlertStore store = new LocalAlertStore(context);
        LocalAlert saved = store.add(candidate);
        Intent screen = new Intent(context, LocalAlertsActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (saved == null) {
            screen.putExtra(LocalAlertsActivity.LIST_FULL_EXTRA, true);
        } else {
            screen.putExtra(LocalAlertsActivity.SAVED_KEYWORD_EXTRA, saved.getKeyword());
            AlertScheduler.ensureScheduled(context);
            AlertScheduler.requestImmediateRun(context);
        }
        context.startActivity(screen);
        return true;
    }

    public static void requestAppLaunchCheck(final Activity activity) {
        final Application context = activity.getApplication();
        new Thread(new Runnable() {
            @Override
            public void run() {
                AlertScheduler.requestAppLaunchCheck(context);
            }
        }, "hxAlertCheck").start();
    }

    public static void addMenuItem(Menu menu) {
        if (menu.findItem(MENU_ITEM_ID) == null) {
            menu.add(Menu.NONE, MENU_ITEM_ID, Menu.CATEGORY_SECONDARY, MENU_TITLE)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        }
    }

    public static boolean openFromMenu(Activity activity, MenuItem item) {
        if (item.getItemId() != MENU_ITEM_ID) {
            return false;
        }
        activity.startActivity(new Intent(activity, LocalAlertsActivity.class));
        return true;
    }

    public static void rememberConsumer(String key, String secret) {
        Application context = application;
        if (context != null && key != null && secret != null) {
            new LocalAlertStore(context).rememberConsumer(key, secret);
        }
    }

    public static void rememberCloudflareSecret(String secret) {
        Application context = application;
        if (context != null && secret != null) {
            new LocalAlertStore(context).rememberCloudflareSecret(secret);
        }
    }

    static int domainResourceId() {
        return 0;
    }

    static int smallIconResourceId() {
        return 0;
    }

    static int channelNameResourceId() {
        return 0;
    }

    static int channelDescriptionResourceId() {
        return 0;
    }

    static String keywordAlertChannelId() {
        return "";
    }

    static String alertsDatabaseName() {
        return "";
    }

    static String userDatabaseName() {
        return "";
    }

    static String keywordAlertMutation() {
        return "";
    }

}
