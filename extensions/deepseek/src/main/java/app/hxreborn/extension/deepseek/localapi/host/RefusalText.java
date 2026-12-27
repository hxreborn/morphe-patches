/*
 * Copyright © 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from lllucccian/Deekseep:
 * https://github.com/lllucccian/Deekseep/commit/f6bf301f90942f982ebcd320fe562eb3fb7e8ff9
 * Commit f6bf301f90942f982ebcd320fe562eb3fb7e8ff9 (2026-08-11),
 * module/src/com/dsmod/probe/Main.java
 * Changed for this project in 2026.
 */
package app.hxreborn.extension.deepseek.localapi.host;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

final class RefusalText {

    private static final List<String> RATE_LIMIT = Collections
        .unmodifiableList(Arrays.asList("rate_limit", "too frequent", "过于频繁"));

    private static final List<String> REPLY_RUNNING = Collections.unmodifiableList(Arrays.asList("parallel_chat_limit",
            "parallel chat limit", "message is being generated", "有消息正在生成", "消息正在生成"));

    private static final List<String> SESSION_GONE = Collections
        .unmodifiableList(Arrays.asList("invalid chat session", "session not found", "session deleted"));

    private RefusalText() {
    }

    static FailureKind kindOf(String text) {
        if (containsAny(text, RATE_LIMIT)) {
            return FailureKind.RATE_LIMITED;
        }
        if (containsAny(text, REPLY_RUNNING)) {
            return FailureKind.UPSTREAM_BUSY;
        }
        return FailureKind.UPSTREAM_ERROR;
    }

    static boolean namesMissingSession(String text) {
        return containsAny(text, SESSION_GONE);
    }

    private static boolean containsAny(String text, List<String> phrases) {
        String lower = text.toLowerCase(Locale.US);
        for (String phrase : phrases) {
            if (lower.contains(phrase)) {
                return true;
            }
        }
        return false;
    }

}
