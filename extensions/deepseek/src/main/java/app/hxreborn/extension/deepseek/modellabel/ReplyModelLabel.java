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

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class ReplyModelLabel {

    private static final int GROUP_KEY = 0x6d6f646c;

    private static final Map<String, Object> MODEL_CONFIGS = new ConcurrentHashMap<>();

    private ReplyModelLabel() {
    }

    public static void onModelConfig(Object config, String modelType) {
        if (modelType != null) {
            MODEL_CONFIGS.put(modelType, config);
        }
    }

    public static void onReplyStarted(Object chat, Integer replyId, String modelType) {
        ReplyModels.save(chatId(chat), replyId, modelType);
    }

    public static void draw(Object chat, Object reply, Object composer) {
        startGroup(composer, GROUP_KEY);
        Object config = modelConfig(chat, reply);
        String name = (config != null) ? displayName(config, composer) : "";
        if (!name.isEmpty()) {
            drawCaption(name, composer);
        }
        endGroup(composer);
    }

    private static Object modelConfig(Object chat, Object reply) {
        if (!PatchSettings.showModelNameOnReplies()) {
            return null;
        }
        String modelType = ReplyModels.modelType(chatId(chat), replyId(reply));
        return (modelType != null) ? MODEL_CONFIGS.get(modelType) : null;
    }

    private static String chatId(Object chat) {
        return null;
    }

    private static int replyId(Object reply) {
        return 0;
    }

    private static String displayName(Object config, Object composer) {
        return "";
    }

    private static void drawCaption(String text, Object composer) {
    }

    private static void startGroup(Object composer, int key) {
    }

    private static void endGroup(Object composer) {
    }

}
