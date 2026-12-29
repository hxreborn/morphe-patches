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
package app.hxreborn.extension.protonmail.conversation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.protonmail.settings.MailSettings;

@SuppressWarnings("unused")
public final class MessageOrder {

    public static final String KEY = "newest_message_first";

    private MessageOrder() {

    }

    public static boolean isNewestFirst() {
        return MailSettings.newestMessageFirst() && PatchSettings.isEnabled(KEY, false);
    }

    public static void setNewestFirst(boolean newestFirst) {
        PatchSettings.setEnabled(KEY, newestFirst);
    }

    public static Iterable<?> arrange(Iterable<?> oldestFirst) {
        if (!isNewestFirst()) {
            return oldestFirst;
        }
        final List<Object> messages = new ArrayList<>();
        for (Object message : oldestFirst) {
            messages.add(message);
        }
        Collections.reverse(messages);
        return messages;
    }

    public static Object newest(List<?> shownMessages) {
        if (shownMessages.isEmpty()) {
            return null;
        }
        return shownMessages.get(isNewestFirst() ? 0 : shownMessages.size() - 1);
    }

}
