/*
 * Copyright © 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from lllucccian/Deekseep:
 * https://github.com/lllucccian/Deekseep/commit/2d63e9a706ecd13d38f7ced14e0a122b8da4f2e0
 * Commit 2d63e9a706ecd13d38f7ced14e0a122b8da4f2e0 (2026-09-21),
 * module/src/com/dsmod/probe/HistoryBridge.java
 * Changed for this project in 2026.
 */
package app.hxreborn.extension.deepseek.localapi.host;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.hxreborn.extension.deepseek.localapi.chat.ChatMessage;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRole;

final class PromptText {

    private static final String BLANK_LINE = "\n\n";

    private PromptText() {
    }

    static String of(List<ChatMessage> messages) {
        List<String> system = new ArrayList<>();
        List<ChatMessage> turns = new ArrayList<>();
        for (ChatMessage message : messages) {
            if (message.role == ChatRole.SYSTEM) {
                system.add(message.text);
            } else {
                turns.add(message);
            }
        }
        boolean endsWithUser = !turns.isEmpty() && turns.get(turns.size() - 1).role == ChatRole.USER;
        List<ChatMessage> earlier = endsWithUser ? turns.subList(0, turns.size() - 1) : turns;
        List<String> parts = new ArrayList<>();
        if (!system.isEmpty()) {
            parts.add(block("system", join(system)));
        }
        if (!earlier.isEmpty()) {
            parts.add(block("conversation", transcript(earlier)));
        }
        if (endsWithUser) {
            parts.add(turns.get(turns.size() - 1).text);
        }
        return join(parts);
    }

    private static String transcript(List<ChatMessage> turns) {
        List<String> blocks = new ArrayList<>();
        for (ChatMessage turn : turns) {
            blocks.add(block(turn.role.name().toLowerCase(Locale.ROOT), turn.text));
        }
        return join(blocks);
    }

    private static String block(String tag, String text) {
        return "<" + tag + ">\n" + text + "\n</" + tag + ">";
    }

    private static String join(List<String> parts) {
        StringBuilder joined = new StringBuilder();
        for (int index = 0; index < parts.size(); index++) {
            if (index > 0) {
                joined.append(BLANK_LINE);
            }
            joined.append(parts.get(index));
        }
        return joined.toString();
    }

}
