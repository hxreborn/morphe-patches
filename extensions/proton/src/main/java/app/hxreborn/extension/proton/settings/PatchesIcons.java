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
package app.hxreborn.extension.proton.settings;

public final class PatchesIcons {

    public static final String PREFIX = "hx_proton_ic_";

    public static final String ACCOUNT_CIRCLE = PREFIX + "account_circle";

    public static final String FACE = PREFIX + "face";

    public static final String PERSON = PREFIX + "person";

    public static final String BADGE = PREFIX + "badge";

    public static final String SUPERVISOR_ACCOUNT = PREFIX + "supervisor_account";

    public static final String SWIPE = PREFIX + "swipe";

    public static final String VIBRATE = PREFIX + "mobile_vibrate";

    public static final String AUTO_DELETE = PREFIX + "auto_delete";

    public static final String CREDIT_CARD_OFF = PREFIX + "credit_card_off";

    public static final String BUG_REPORT = PREFIX + "bug_report";

    public static final String HELP = PREFIX + "help";

    public static final String SHARE = PREFIX + "share";

    public static final String POLICY = PREFIX + "policy";

    public static final String SWIPE_VERTICAL = PREFIX + "swipe_vertical";

    public static final String VERTICAL_ALIGN_TOP = PREFIX + "vertical_align_top";

    public static final String UNFOLD_MORE = PREFIX + "unfold_more";

    public static final String FORMAT_SIZE = PREFIX + "format_size";

    public static final String ALT_ROUTE = PREFIX + "alt_route";

    public static final String APPS = PREFIX + "apps";

    public static final String CAMPAIGN = PREFIX + "campaign";

    public static final String BOTTOM_NAVIGATION = PREFIX + "bottom_navigation";

    public static final String BLUR_ON = PREFIX + "blur_on";

    public static final String PALETTE = PREFIX + "palette";

    public static final String DARK_MODE = PREFIX + "dark_mode";

    public static final String BRIGHTNESS_MEDIUM = PREFIX + "brightness_medium";

    public static final String TOGGLE_ON = PREFIX + "toggle_on";

    public static final String PROGRESS_ACTIVITY = PREFIX + "progress_activity";

    public static final String REMOVE_SHOPPING_CART = PREFIX + "remove_shopping_cart";

    public static final String VISIBILITY_OFF = PREFIX + "visibility_off";

    public static final String GROUP_ADD = PREFIX + "group_add";

    public static final String DRAW = PREFIX + "draw";

    public static final String MORE_TIME = PREFIX + "more_time";

    public static final String NOTIFICATIONS = PREFIX + "notifications";

    public static final String PUBLIC = PREFIX + "public";

    public static final String DNS = PREFIX + "dns";

    public static final String CALL_SPLIT = PREFIX + "call_split";

    public static final String FAST_FORWARD = PREFIX + "fast_forward";

    public static final String KEY_OFF = PREFIX + "key_off";

    public static final String SHIELD = PREFIX + "shield";

    public static final String LAN = PREFIX + "lan";

    public static final String WIFI = PREFIX + "wifi";

    public static final String SETTINGS_ETHERNET = PREFIX + "settings_ethernet";

    public static final String FOLDER_SPECIAL = PREFIX + "folder_special";

    public static final String PRIVACY_TIP = PREFIX + "privacy_tip";

    public static final String LOCATION_OFF = PREFIX + "location_off";

    public static final String SORT = PREFIX + "sort";

    private static final String[] ACCOUNT_ICONS = { ACCOUNT_CIRCLE, FACE, PERSON, BADGE, SUPERVISOR_ACCOUNT };

    private PatchesIcons() {
    }

    public static String account(int index) {
        return ACCOUNT_ICONS[index % ACCOUNT_ICONS.length];
    }

}
