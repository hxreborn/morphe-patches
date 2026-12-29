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
package app.hxreborn.extension.outlook.notifications;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import android.text.TextUtils;

import app.hxreborn.extension.outlook.settings.PatchSettings;

@SuppressWarnings("unused")
public final class SwipedNotifications {

    static final int MAX_REMEMBERED = 200;

    private static final String SEPARATOR = "\n";

    private SwipedNotifications() {
    }

    public static void remember(Object accountId, Object messageId) {
        if (!PatchSettings.keepNotificationsDismissed()) {
            return;
        }
        String id = id(accountId, messageId);
        List<String> ids = new ArrayList<>(rememberedIds());
        ids.remove(id);
        ids.add(id);
        int oldestKept = Math.max(0, ids.size() - MAX_REMEMBERED);
        PatchSettings.saveSwipedNotifications(TextUtils.join(SEPARATOR, ids.subList(oldestKept, ids.size())));
    }

    public static boolean isSwiped(Object accountId, Object messageId) {
        return PatchSettings.keepNotificationsDismissed() && rememberedIds().contains(id(accountId, messageId));
    }

    static List<String> rememberedIds() {
        return Arrays.asList(TextUtils.split(PatchSettings.swipedNotifications(), SEPARATOR));
    }

    private static String id(Object accountId, Object messageId) {
        return accountId + ":" + messageId;
    }

}
