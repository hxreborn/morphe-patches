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

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

final class MessageFacts {

    private static final long MILLIS_PER_SECOND = 1000L;

    private final int id;

    private final Integer parent;

    private final String role;

    private final String status;

    private final double insertedAt;

    private final int tokens;

    private final boolean thinking;

    MessageFacts(int id, Integer parent, String role, String status, double insertedAt, int tokens,
            boolean thinking) {
        this.id = id;
        this.parent = parent;
        this.role = role;
        this.status = status;
        this.insertedAt = insertedAt;
        this.tokens = tokens;
        this.thinking = thinking;
    }

    static MessageFacts read(Object message) {
        return new MessageFacts(HostMessage.id(message), HostMessage.parent(message), HostMessage.role(message),
                HostMessage.status(message), HostMessage.insertedAt(message), HostMessage.tokens(message),
                HostMessage.thinking(message));
    }

    List<DetailLine> lines(DetailLabels labels, Locale locale, TimeZone zone) {
        String unknown = labels.text("hx_deepseek_details_unknown", "Unknown");
        List<DetailLine> lines = new ArrayList<>();
        lines.add(new DetailLine(labels.text("hx_deepseek_details_sent", "Sent"), sent(locale, zone, unknown)));
        lines.add(new DetailLine(labels.text("hx_deepseek_details_id", "Message ID"),
                (this.id < 0) ? labels.text("hx_deepseek_details_pending", "Pending") : Integer.toString(this.id)));
        lines.add(new DetailLine(labels.text("hx_deepseek_details_parent", "Parent ID"),
                (this.parent == null) ? labels.text("hx_deepseek_details_none", "None")
                        : Integer.toString(this.parent)));
        lines.add(new DetailLine(labels.text("hx_deepseek_details_role", "Role"), orElse(this.role, unknown)));
        lines.add(new DetailLine(labels.text("hx_deepseek_details_status", "Status"), orElse(this.status, unknown)));
        lines.add(new DetailLine(labels.text("hx_deepseek_details_thinking", "Thinking"),
                this.thinking ? labels.text("hx_deepseek_details_yes", "Yes")
                        : labels.text("hx_deepseek_details_no", "No")));
        lines.add(new DetailLine(labels.text("hx_deepseek_details_tokens", "Tokens"), Integer.toString(this.tokens)));
        return lines;
    }

    private String sent(Locale locale, TimeZone zone, String unknown) {
        if (this.insertedAt <= 0) {
            return unknown;
        }
        DateFormat format = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.MEDIUM, locale);
        format.setTimeZone(zone);
        long seconds = (long) this.insertedAt;
        return format.format(new Date(seconds * MILLIS_PER_SECOND)) + " (" + seconds + " s)";
    }

    private static String orElse(String value, String fallback) {
        return (value == null || value.isEmpty()) ? fallback : value;
    }

}
