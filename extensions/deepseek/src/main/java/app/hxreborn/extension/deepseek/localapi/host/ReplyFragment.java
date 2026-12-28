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

final class ReplyFragment {

    private static final String ANSWER = "RESPONSE";

    private static final String REASONING = "THINK";

    private static final String TEMPLATE = "TEMPLATE_RESPONSE";

    private final int id;

    private final String type;

    private final StringBuilder sent = new StringBuilder();

    private boolean silenced;

    ReplyFragment(int id, String type) {
        this.id = id;
        this.type = type;
    }

    boolean isSameAs(int otherId, String otherType) {
        return this.id == otherId && this.type.equals(otherType);
    }

    boolean isAnswer() {
        return ANSWER.equals(this.type);
    }

    boolean isReasoning() {
        return REASONING.equals(this.type);
    }

    boolean isTemplate() {
        return TEMPLATE.equals(this.type);
    }

    boolean hasSentText() {
        return this.sent.length() > 0;
    }

    void silence() {
        this.silenced = true;
    }

    String append(String text) {
        if (this.silenced || !(isAnswer() || isReasoning())) {
            return "";
        }
        this.sent.append(text);
        return text;
    }

    boolean canBecome(String text) {
        return text.startsWith(this.sent.toString());
    }

    String extendTo(String text) {
        return append(text.substring(this.sent.length()));
    }

}
