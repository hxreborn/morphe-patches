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
package app.hxreborn.extension.aliexpress.notifications;

import java.util.Map;

import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.aliexpress.PatchSettings;

@SuppressWarnings("unused")
public final class PromotionalNotifications {

    private static final String ORDER_ID_KEY = "orderId";

    private static final String SOURCE_ID_KEY = "sourceId";

    private static final String PROMOTION_SOURCE_ID = "usertouch_promotion_notification";

    private PromotionalNotifications() {
    }

    public static boolean shouldRemove(PushMessage message) {
        return isPromotional(message) && PatchSettings.removePromotionalNotifications();
    }

    static boolean isPromotional(PushMessage message) {
        if (isAboutOrder(message)) {
            return false;
        }
        return message.patch_isPromotion() || message.patch_isTrendAlert()
                || PROMOTION_SOURCE_ID.equals(sourceId(message.patch_getSeid()));
    }

    private static boolean isAboutOrder(PushMessage message) {
        Map<String, String> arguments = message.patch_getArgs();
        return message.patch_isOrderMsg() || message.patch_isOrderStatusMsg()
                || (arguments != null && arguments.containsKey(ORDER_ID_KEY));
    }

    private static String sourceId(String trackingData) {
        if (trackingData == null) {
            return "";
        }
        try {
            return new JSONObject(trackingData).optString(SOURCE_ID_KEY);
        } catch (JSONException ex) {
            return "";
        }
    }

}
