/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.outlook.summarize.provider;

import app.hxreborn.extension.outlook.summarize.message.PlainText;

public final class QuickPrompt {

    public static final int MAX_LABEL_CHARS = 30;

    public static final int MAX_TEXT_CHARS = 500;

    private final String label;

    private final String text;

    private QuickPrompt(String label, String text) {
        this.label = label;
        this.text = text;
    }

    public static QuickPrompt of(String label, String text) {
        String cleanLabel = clean(label, MAX_LABEL_CHARS);
        String cleanText = clean(text, MAX_TEXT_CHARS);
        if (cleanLabel.isEmpty() || cleanText.isEmpty()) {
            return null;
        }
        return new QuickPrompt(cleanLabel, cleanText);
    }

    private static String clean(String value, int maxChars) {
        String trimmed = (value != null) ? value.trim() : "";
        if (trimmed.length() > maxChars) {
            trimmed = PlainText.prefix(trimmed, maxChars).trim();
        }
        return trimmed;
    }

    public String label() {
        return this.label;
    }

    public String text() {
        return this.text;
    }

}
