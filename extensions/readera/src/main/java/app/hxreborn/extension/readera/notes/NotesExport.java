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
package app.hxreborn.extension.readera.notes;

import android.text.TextUtils;

final class NotesExport {

    static final int MAX_TEXT_LENGTH = 0xffff;

    private static final String SEPARATOR = "\n\n";

    private final StringBuilder text = new StringBuilder();

    private String pendingSection;

    private int noteCount;

    void addSection(String title) {
        this.pendingSection = title;
    }

    void addNote(String body, String extra, String bookTitle) {
        String note = NotesActivity.shareText(body, extra);
        if (note.isEmpty()) {
            return;
        }
        if (!TextUtils.isEmpty(this.pendingSection)) {
            separate();
            this.text.append(this.pendingSection);
        }
        this.pendingSection = null;
        separate();
        this.text.append(note);
        if (!TextUtils.isEmpty(bookTitle)) {
            this.text.append('\n').append(bookTitle);
        }
        this.noteCount++;
    }

    boolean isEmpty() {
        return this.noteCount == 0;
    }

    boolean fitsInText() {
        return this.text.length() <= MAX_TEXT_LENGTH;
    }

    String text() {
        return this.text.toString();
    }

    private void separate() {
        if (this.text.length() > 0) {
            this.text.append(SEPARATOR);
        }
    }

}
