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
package app.hxreborn.extension.deepseek.statistics;

import android.content.SharedPreferences;
import android.util.Log;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.deepseek.PatchSettings;

final class AccountNames {

    static final String USER_INFO_KEY = "key_user_info";

    private static final String ID_FIELD = "id";

    private static final String EMAIL_FIELD = "email";

    private static final String MOBILE_FIELD = "mobile_number";

    private static final int MOBILE_LENGTH = 11;

    private static final int MOBILE_MASK_START = 3;

    private static final int MOBILE_MASK_END = 7;

    private static final String MOBILE_MASK = "****";

    private static final AccountNames NONE = new AccountNames("", "");

    private final String signedInId;

    private final String label;

    private AccountNames(String signedInId, String label) {
        this.signedInId = signedInId;
        this.label = label;
    }

    static AccountNames none() {
        return NONE;
    }

    static AccountNames read() {
        try {
            SharedPreferences store = store();
            return (store != null) ? parse(store.getString(USER_INFO_KEY, null)) : NONE;
        } catch (IllegalStateException ex) {
            Log.w(PatchSettings.LOG_TAG, "Default MMKV store is not ready, accounts are numbered", ex);
            return NONE;
        }
    }

    static AccountNames parse(String json) {
        if (json == null) {
            return NONE;
        }
        try {
            JSONObject user = new JSONObject(json);
            String id = user.optString(ID_FIELD, "");
            String label = label(user.optString(EMAIL_FIELD, ""), user.optString(MOBILE_FIELD, ""));
            return (id.isEmpty() || label.isEmpty()) ? NONE : new AccountNames(id, label);
        } catch (JSONException ex) {
            Log.w(PatchSettings.LOG_TAG, "Signed-in account info could not be read", ex);
            return NONE;
        }
    }

    String labelFor(String accountId) {
        return (!this.signedInId.isEmpty() && this.signedInId.equals(accountId)) ? this.label : null;
    }

    private static String label(String email, String mobile) {
        if (!email.isEmpty()) {
            return email;
        }
        if (mobile.length() == MOBILE_LENGTH) {
            return mobile.substring(0, MOBILE_MASK_START) + MOBILE_MASK + mobile.substring(MOBILE_MASK_END);
        }
        return "";
    }

    private static SharedPreferences store() {
        return null;
    }

}
