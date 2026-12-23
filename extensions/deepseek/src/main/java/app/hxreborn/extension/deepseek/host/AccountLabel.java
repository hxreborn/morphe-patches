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
package app.hxreborn.extension.deepseek.host;

import org.json.JSONObject;

public final class AccountLabel {

    private static final String EMAIL_FIELD = "email";

    private static final String MOBILE_FIELD = "mobile_number";

    private static final int MOBILE_LENGTH = 11;

    private static final int MOBILE_MASK_START = 3;

    private static final int MOBILE_MASK_END = 7;

    private static final String MOBILE_MASK = "****";

    private AccountLabel() {
    }

    public static String of(JSONObject user) {
        String email = user.optString(EMAIL_FIELD, "");
        if (!email.isEmpty()) {
            return email;
        }
        String mobile = user.optString(MOBILE_FIELD, "");
        if (mobile.length() == MOBILE_LENGTH) {
            return mobile.substring(0, MOBILE_MASK_START) + MOBILE_MASK + mobile.substring(MOBILE_MASK_END);
        }
        return "";
    }

}
