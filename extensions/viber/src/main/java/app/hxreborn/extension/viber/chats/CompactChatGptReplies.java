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
package app.hxreborn.extension.viber.chats;

import android.view.View;

import app.hxreborn.extension.viber.PatchSettings;

@SuppressWarnings("unused")
public final class CompactChatGptReplies {

    private CompactChatGptReplies() {
    }

    public static int[] balloonColors(int[] colors) {
        return PatchSettings.compactChatGptReplies() ? null : colors;
    }

    public static void register(View root) {
        ChatGptReplyViews views = ChatGptReplyViews.find(root);
        if (views != null) {
            root.setTag(bodyId(), views);
        }
    }

    public static void bind(Object root) {
        if (!(root instanceof View) || !PatchSettings.compactChatGptReplies()) {
            return;
        }
        Object views = ((View) root).getTag(bodyId());
        if (views instanceof ChatGptReplyViews) {
            ((ChatGptReplyViews) views).bind();
        }
    }

    static int bodyId() {
        return 0;
    }

    static int quoteId() {
        return 0;
    }

    static int ratingId() {
        return 0;
    }

    static int nameId() {
        return 0;
    }

    static int timestampId() {
        return 0;
    }

}
