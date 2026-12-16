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
package app.hxreborn.extension.deepseek.chat.menu;

import app.hxreborn.extension.deepseek.PatchSettings;

final class ReasoningCopyRow implements MenuRow {

    private static final String CLIP_LABEL = "Reasoning";

    private static final String LABEL_RESOURCE = "hx_deepseek_copy_reasoning";

    private static final String COPIED_MESSAGE = "hx_deepseek_copied_reasoning";

    private static final String COPIED_TEXT = "Copied reasoning";

    @Override
    public boolean enabled() {
        return PatchSettings.copyReplyReasoning();
    }

    @Override
    public Object item(Object message, Object session) {
        if (ReasoningText.of(message).isEmpty()) {
            return null;
        }
        int label = MessageMenu.labelResource(LABEL_RESOURCE);
        if (label == 0) {
            return null;
        }
        return MessageMenu.item(MessageMenu.copyIcon(), label, message, session, ReasoningCopyRow::copy);
    }

    private static void copy(Object message, Object session) {
        ClipboardCopy.copy(CLIP_LABEL, ReasoningText.of(message), COPIED_MESSAGE, COPIED_TEXT);
    }

}
