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
package app.hxreborn.extension.deepseek.chat.continuechat;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.chat.exportmarkdown.ChatSnapshot;
import app.hxreborn.extension.deepseek.chat.menu.MenuRow;
import app.hxreborn.extension.deepseek.chat.menu.MessageMenu;

public final class ContinueChatRow implements MenuRow {

    private static final String LABEL_RESOURCE = "hx_deepseek_continue_chat";

    @Override
    public boolean enabled() {
        return PatchSettings.continueInNewChat();
    }

    @Override
    public Object item(Object message, Object session) {
        int label = MessageMenu.labelResource(LABEL_RESOURCE);
        if (label == 0) {
            return null;
        }
        return MessageMenu.item(iconId(), label, message, session, ContinueChatRow::continueChat);
    }

    private static void continueChat(Object message, Object session) {
        ContinueChat.start(ChatSnapshot.of(session));
    }

    private static int iconId() {
        return 0;
    }

}
