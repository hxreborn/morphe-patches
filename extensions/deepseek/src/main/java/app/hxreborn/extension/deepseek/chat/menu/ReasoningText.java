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
package app.hxreborn.extension.deepseek.chat.menu;

import java.util.ArrayList;
import java.util.List;

final class ReasoningText {

    private static final String SEPARATOR = "\n\n";

    private ReasoningText() {
    }

    static String of(Object message) {
        List<String> parts = new ArrayList<>();
        for (Object fragment : MessageMenu.fragments(message)) {
            parts.add(MessageMenu.reasoningOf(fragment));
        }
        return join(parts);
    }

    static String join(List<String> parts) {
        StringBuilder joined = new StringBuilder();
        for (String part : parts) {
            if (part == null || part.trim().isEmpty()) {
                continue;
            }
            if (joined.length() > 0) {
                joined.append(SEPARATOR);
            }
            joined.append(part.trim());
        }
        return joined.toString();
    }

}
