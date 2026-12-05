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
package app.hxreborn.extension.viber.chats;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

final class MessageBeforeEdit {

    final long messageToken;

    private final String body;

    private final String description;

    private final long editToken;

    private final long date;

    MessageBeforeEdit(long messageToken, String body, String description, long sentDate, long editToken) {
        this.messageToken = messageToken;
        this.body = body;
        this.description = description;
        this.editToken = editToken;
        this.date = (editToken == EditVersion.ORIGINAL_TOKEN) ? sentDate : EditVersion.UNKNOWN_DATE;
    }

    List<EditVersion> versionsAfter(String body, String description, long editToken, long editDate,
            EditVersion latestStored) {
        boolean captionEdit = Objects.equals(this.body, body);
        EditVersion previous = new EditVersion(this.editToken, captionEdit ? this.description : this.body, this.date);
        EditVersion edited = new EditVersion(editToken, captionEdit ? description : body, editDate);
        if (previous.text.equals(edited.text)) {
            return Collections.emptyList();
        }
        if (latestStored != null && latestStored.text.equals(previous.text)) {
            return Collections.singletonList(edited);
        }
        return Arrays.asList(previous, edited);
    }

    long tokenAfter(EditVersion latestStored) {
        long latestToken = (latestStored != null) ? Math.max(latestStored.editToken, this.editToken) : this.editToken;
        return latestToken + 1;
    }

}
