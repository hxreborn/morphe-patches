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
package app.hxreborn.extension.viber.chats;

final class EditVersion {

    static final long ORIGINAL_TOKEN = 0L;

    static final long UNKNOWN_DATE = 0L;

    final long editToken;

    final String text;

    final long date;

    EditVersion(long editToken, String text, long date) {
        this.editToken = editToken;
        this.text = (text != null) ? text : "";
        this.date = date;
    }

    boolean isOriginal() {
        return this.editToken == ORIGINAL_TOKEN;
    }

    boolean hasDate() {
        return this.date != UNKNOWN_DATE;
    }

}
