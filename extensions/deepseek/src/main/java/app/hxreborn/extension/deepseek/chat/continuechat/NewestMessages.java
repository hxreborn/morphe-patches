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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.hxreborn.extension.deepseek.chat.TokenEstimate;
import app.hxreborn.extension.deepseek.chat.exportmarkdown.ChatMarkdown;
import app.hxreborn.extension.deepseek.chat.exportmarkdown.ExportedMessage;

final class NewestMessages {

    private static final int MESSAGE_TITLE_UNITS = 500;

    final List<ExportedMessage> messages;

    final int total;

    final boolean shortened;

    private NewestMessages(List<ExportedMessage> messages, int total, boolean shortened) {
        this.messages = messages;
        this.total = total;
        this.shortened = shortened;
    }

    boolean complete() {
        return !this.shortened && this.messages.size() == this.total;
    }

    static NewestMessages fitting(List<ExportedMessage> messages, int maxTokens) {
        List<ExportedMessage> written = new ArrayList<>();
        for (ExportedMessage message : messages) {
            if (!ChatMarkdown.body(message).isEmpty()) {
                written.add(message);
            }
        }
        long unitsLeft = (long) maxTokens * TokenEstimate.UNITS_PER_TOKEN;
        int first = written.size();
        while (first > 0) {
            long units = units(written.get(first - 1));
            if (units > unitsLeft) {
                break;
            }
            unitsLeft -= units;
            first--;
        }
        if (first == written.size() && first > 0) {
            ExportedMessage newest = written.get(first - 1);
            return new NewestMessages(Collections.singletonList(shortened(newest, unitsLeft)), written.size(), true);
        }
        return new NewestMessages(written.subList(first, written.size()), written.size(), false);
    }

    private static long units(ExportedMessage message) {
        return MESSAGE_TITLE_UNITS + TokenEstimate.units(message.text);
    }

    private static ExportedMessage shortened(ExportedMessage message, long maxUnits) {
        String text = message.text;
        long unitsLeft = maxUnits - MESSAGE_TITLE_UNITS;
        int start = text.length();
        while (start > 0 && TokenEstimate.units(text.charAt(start - 1)) <= unitsLeft) {
            start--;
            unitsLeft -= TokenEstimate.units(text.charAt(start));
        }
        if (start < text.length() && Character.isLowSurrogate(text.charAt(start))) {
            start++;
        }
        return new ExportedMessage(message.fromUser, message.state, text.substring(start));
    }

}
