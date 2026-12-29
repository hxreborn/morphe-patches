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

import java.lang.ref.WeakReference;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class NewChatButton {

    private static WeakReference<Object> newChatAction = new WeakReference<>(null);

    private static boolean earlierFilesDeleted;

    private NewChatButton() {
    }

    public static void onNewChatButton(Object action) {
        if (newChatAction.get() != action) {
            newChatAction = new WeakReference<>(action);
        }
        if (!earlierFilesDeleted) {
            earlierFilesDeleted = true;
            ContinuedChatFiles.deleteAll(PatchSettings.applicationContext());
        }
    }

    static boolean click() {
        Object action = newChatAction.get();
        if (action == null) {
            return false;
        }
        startNewChat(action);
        return true;
    }

    private static void startNewChat(Object newChatAction) {
        throw new UnsupportedOperationException();
    }

}
