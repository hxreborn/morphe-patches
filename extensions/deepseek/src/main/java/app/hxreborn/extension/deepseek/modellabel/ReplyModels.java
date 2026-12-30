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
package app.hxreborn.extension.deepseek.modellabel;

import android.content.Context;
import android.content.SharedPreferences;

import app.hxreborn.extension.deepseek.PatchSettings;

final class ReplyModels {

    static final String PREFERENCES_NAME = "hx_deepseek_reply_models";

    private ReplyModels() {
    }

    static void save(String chatId, Integer replyId, String modelType) {
        SharedPreferences models = models();
        if (models == null || chatId == null || replyId == null || modelType == null) {
            return;
        }
        models.edit().putString(key(chatId, replyId), modelType).apply();
    }

    static String modelType(String chatId, int replyId) {
        SharedPreferences models = models();
        return (models != null) ? models.getString(key(chatId, replyId), null) : null;
    }

    private static String key(String chatId, int replyId) {
        return chatId + "/" + replyId;
    }

    private static SharedPreferences models() {
        Context context = PatchSettings.applicationContext();
        return (context != null) ? context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE) : null;
    }

}
