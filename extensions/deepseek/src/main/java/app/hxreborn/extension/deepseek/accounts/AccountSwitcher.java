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
package app.hxreborn.extension.deepseek.accounts;

import java.util.ArrayList;
import java.util.List;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.MenuRestart;

@SuppressWarnings("unused")
public final class AccountSwitcher {

    static final String SESSION_KEY = "key_user_info";

    static final String PREFERENCES_NAME = "hx_deepseek_accounts";

    static final String NEXT_ACCOUNT = "next_account";

    private static final String SIGNED_OUT = "";

    private static String signedInId = SIGNED_OUT;

    private static boolean restartOnSignIn;

    private final Context context;

    private final SharedPreferences hostStore;

    private final SavedAccounts accounts;

    private final PersonalSettings personalSettings;

    AccountSwitcher(Context context, SharedPreferences hostStore, SessionCipher cipher) {
        this.context = context;
        this.hostStore = hostStore;
        this.accounts = new SavedAccounts(context, cipher);
        this.personalSettings = new PersonalSettings(context, hostStore);
    }

    static AccountSwitcher create(Context context) {
        return new AccountSwitcher(context, store(), new KeystoreSessionCipher());
    }

    public static void onAppStart(Context context) {
        create(context).openNextAccount();
    }

    public static void onSessionSaved(String session) {
        AccountSwitcher switcher = create(PatchSettings.applicationContext());
        if (switcher.followSession(session)) {
            new Handler(Looper.getMainLooper()).post(switcher::restartApp);
        }
    }

    public static boolean canReturnToSavedAccount() {
        AccountSwitcher switcher = create(PatchSettings.applicationContext());
        return switcher.current() == null && !switcher.accounts.isEmpty();
    }

    SavedAccount current() {
        return SavedAccount.parse(hostSession());
    }

    private String hostSession() {
        return this.hostStore.getString(SESSION_KEY, null);
    }

    private static boolean isUnreadable(String session, SavedAccount parsed) {
        return parsed == null && session != null && !session.isEmpty();
    }

    List<SavedAccount> others() {
        SavedAccount current = current();
        List<SavedAccount> others = new ArrayList<>();
        for (SavedAccount account : this.accounts.all()) {
            if (current == null || !current.id.equals(account.id)) {
                others.add(account);
            }
        }
        return others;
    }

    boolean remove(SavedAccount account) {
        return this.personalSettings.delete(account.id) && this.accounts.delete(account.id);
    }

    boolean prepareSwitch(SavedAccount account) {
        return prepareNextAccount(account.id);
    }

    boolean prepareSignIn() {
        return prepareNextAccount(SIGNED_OUT);
    }

    void restart(Activity activity) {
        MenuRestart.restart(activity, null, PatchSettings.LOG_TAG);
    }

    @SuppressLint("ApplySharedPref")
    private boolean prepareNextAccount(String accountId) {
        String session = hostSession();
        SavedAccount current = SavedAccount.parse(session);
        if (isUnreadable(session, current)) {
            return false;
        }
        if (current != null && !(this.accounts.save(current) && this.personalSettings.assignOwner(current.id))) {
            return false;
        }
        return preferences().edit().putString(NEXT_ACCOUNT, accountId).commit();
    }

    @SuppressLint("ApplySharedPref")
    void openNextAccount() {
        String next = preferences().getString(NEXT_ACCOUNT, null);
        if (next != null) {
            if (next.equals(SIGNED_OUT)) {
                this.hostStore.edit().remove(SESSION_KEY).commit();
            } else {
                SavedAccount account = this.accounts.read(next);
                if (account != null) {
                    this.hostStore.edit().putString(SESSION_KEY, account.session).commit();
                }
            }
            preferences().edit().remove(NEXT_ACCOUNT).commit();
        }
        synchronized (AccountSwitcher.class) {
            restartOnSignIn = false;
            String session = hostSession();
            SavedAccount current = SavedAccount.parse(session);
            signedInId = idOf(current);
            if (!isUnreadable(session, current)) {
                this.personalSettings.switchTo(signedInId);
            }
        }
    }

    boolean followSession(String session) {
        SavedAccount account = SavedAccount.parse(session);
        if (isUnreadable(session, account)) {
            return false;
        }
        synchronized (AccountSwitcher.class) {
            String previousId = signedInId;
            signedInId = idOf(account);
            if (!previousId.equals(SIGNED_OUT) && !previousId.equals(signedInId)) {
                this.personalSettings.assignOwner(previousId);
                if (session == null) {
                    this.accounts.delete(previousId);
                }
            }
            restartOnSignIn |= this.personalSettings.switchTo(signedInId);
            return restartOnSignIn && !signedInId.equals(SIGNED_OUT);
        }
    }

    private void restartApp() {
        Intent launch = this.context.getPackageManager().getLaunchIntentForPackage(this.context.getPackageName());
        if (launch == null) {
            Log.w(PatchSettings.LOG_TAG, "The app could not be restarted after signing in");
            return;
        }
        this.context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        Runtime.getRuntime().exit(0);
    }

    private SharedPreferences preferences() {
        return this.context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    private static String idOf(SavedAccount account) {
        return (account != null) ? account.id : SIGNED_OUT;
    }

    private static SharedPreferences store() {
        return null;
    }

}
