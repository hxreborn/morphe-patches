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
package app.hxreborn.extension.protonvpn.guest.signin;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.util.Log;

import app.hxreborn.extension.protonvpn.settings.VpnSettings;

@SuppressWarnings("unused")
public final class TvGuestSignIn {

    private static final int REQUEST_GUEST = 0x4750;

    private static volatile boolean open;

    private TvGuestSignIn() {
    }

    public static boolean isOpen() {
        return open;
    }

    public static String appIdentity(String identity) {
        return open ? phoneIdentity() : identity;
    }

    static void open(Activity activity, Intent guestIntent) {
        open = true;
        try {
            activity.startActivityForResult(guestIntent, REQUEST_GUEST);
        } catch (ActivityNotFoundException ex) {
            open = false;
            Log.w(VpnSettings.LOG_TAG, "The guest sign-in screen could not be opened", ex);
        }
    }

    public static void onActivityResult(Activity activity, int requestCode, int resultCode) {
        onActivityResult(activity, requestCode, resultCode, mainActivityIntent(activity));
    }

    static void onActivityResult(Activity activity, int requestCode, int resultCode, Intent mainActivityIntent) {
        if (requestCode != REQUEST_GUEST) {
            return;
        }
        open = false;
        if (resultCode == Activity.RESULT_OK) {
            activity.setResult(Activity.RESULT_OK);
            activity.startActivity(mainActivityIntent.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER));
            activity.finish();
        }
    }

    static Intent guestIntent(Activity activity) {
        return null;
    }

    static Intent mainActivityIntent(Activity activity) {
        return null;
    }

    static String phoneIdentity() {
        return null;
    }

}
