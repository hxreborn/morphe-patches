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
package app.hxreborn.extension.protonmail.notifications;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import android.app.Notification;
import android.os.Build;
import android.util.Log;
import app.morphe.extension.shared.Utils;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.protonmail.uniffi.UniffiCalls;

@SuppressWarnings("unused")
public final class AccountNotifications {

    static final String EMAIL_CHANNEL_ID = "v7_email_channel_id";

    static final String ACCOUNTS_KEY = "account_notifications_accounts";

    static final String ENABLED_KEY_PREFIX = "account_notifications_enabled_";

    private static final String TAG = "AccountNotifications";

    private static final String GET_ACCOUNTS = "getAccounts";

    private static final String LOGGED_IN = "LoggedIn";

    private static final String FIELD_SEPARATOR = "\t";

    private static final String LINE_SEPARATOR = "\n";

    private static volatile Object mailSession;

    private static volatile boolean missingGroupLogged;

    private AccountNotifications() {
    }

    public static void captureMailSession(Object session) {
        mailSession = session;
        refreshAccounts(null);
    }

    public static boolean shouldPost(Notification notification) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || !EMAIL_CHANNEL_ID.equals(notification.getChannelId())) {
            return true;
        }
        final String userId = notification.getGroup();
        if (userId == null) {
            if (!missingGroupLogged) {
                missingGroupLogged = true;
                Log.w(TAG, "New mail notification has no account group, posting it unfiltered");
            }
            return true;
        }
        return isEnabled(userId);
    }

    static boolean isEnabled(String userId) {
        return PatchSettings.isEnabled(enabledKey(userId), true);
    }

    static void setEnabled(String userId, boolean enabled) {
        PatchSettings.setEnabled(enabledKey(userId), enabled);
    }

    static String enabledKey(String userId) {
        return ENABLED_KEY_PREFIX + userId;
    }

    static List<SignedInAccount> cachedAccounts() {
        return decode(PatchSettings.getString(ACCOUNTS_KEY, ""));
    }

    static void refreshAccounts(Runnable onChanged) {
        final Object session = mailSession;
        if (session == null) {
            return;
        }
        Utils.runOnBackgroundThread(() -> {
            final List<SignedInAccount> accounts = readSignedInAccounts(session);
            if (accounts == null) {
                return;
            }
            final String encoded = encode(accounts);
            if (encoded.equals(PatchSettings.getString(ACCOUNTS_KEY, ""))) {
                return;
            }
            PatchSettings.setString(ACCOUNTS_KEY, encoded);
            if (onChanged != null) {
                Utils.runOnMainThread(onChanged);
            }
        });
    }

    static String encode(List<SignedInAccount> accounts) {
        final StringBuilder encoded = new StringBuilder();
        for (SignedInAccount account : accounts) {
            if (encoded.length() > 0) {
                encoded.append(LINE_SEPARATOR);
            }
            encoded.append(account.userId()).append(FIELD_SEPARATOR).append(account.email());
        }
        return encoded.toString();
    }

    static List<SignedInAccount> decode(String encoded) {
        if (encoded == null || encoded.isEmpty()) {
            return Collections.emptyList();
        }
        final List<SignedInAccount> accounts = new ArrayList<>();
        for (String line : encoded.split(LINE_SEPARATOR)) {
            final String[] fields = line.split(FIELD_SEPARATOR, 2);
            if (fields.length == 2 && !fields[0].isEmpty()) {
                accounts.add(new SignedInAccount(fields[0], fields[1]));
            }
        }
        return accounts;
    }

    private static List<SignedInAccount> readSignedInAccounts(Object session) {
        try {
            final Object accounts = UniffiCalls.okValueOrNull(
                    UniffiCalls.invokeSuspending(UniffiCalls.methodNamed(session.getClass(), GET_ACCOUNTS), session));
            if (!(accounts instanceof List)) {
                Log.w(TAG, "getAccounts returned no account list");
                return null;
            }
            final List<SignedInAccount> signedIn = new ArrayList<>();
            for (Object account : (List<?>) accounts) {
                if (LOGGED_IN.equals(UniffiCalls.simpleNameOf(UniffiCalls.callNoArg(account, "state")))) {
                    final Object details = UniffiCalls.callNoArg(account, "details");
                    signedIn.add(new SignedInAccount((String) UniffiCalls.callNoArg(account, "userId"),
                            (String) UniffiCalls.callNoArg(details, "getEmail")));
                }
            }
            return signedIn;
        } catch (Exception ex) {
            Log.e(TAG, "Failed to read the signed-in accounts", ex);
            return null;
        }
    }

}
