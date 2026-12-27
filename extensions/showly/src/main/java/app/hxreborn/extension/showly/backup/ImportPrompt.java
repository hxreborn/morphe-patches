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
package app.hxreborn.extension.showly.backup;

import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;

final class ImportPrompt {

    final String message;

    final String addSummary;

    final String replaceSummary;

    final String note;

    private ImportPrompt(String message, String addSummary, String replaceSummary, String note) {
        this.message = message;
        this.addSummary = addSummary;
        this.replaceSummary = replaceSummary;
        this.note = note;
    }

    static ImportPrompt of(BackupFile file, boolean offline, BackupSummary library, boolean signedIn) {
        Long createdAt = file.official.createdAt();
        String date = (createdAt != null)
                ? " from " + DateFormat.getDateInstance(DateFormat.LONG, Locale.ENGLISH).format(new Date(createdAt))
                : "";
        BackupSummary content = file.official.summary();
        String message = "The backup" + date + " has " + (content.isEmpty() ? "only app settings" : content.describe())
                + ".";
        String current = library.describe();
        String add = "Keeps your " + current + ". Adds what's missing."
                + (offline ? " Your app settings don't change." : "");
        String replace = "Deletes your " + current + " first."
                + (offline ? " Your app settings are replaced too." : "");
        return new ImportPrompt(message, library.isEmpty() ? null : add, library.isEmpty() ? null : replace,
                note(file, offline, library, signedIn));
    }

    private static String note(BackupFile file, boolean offline, BackupSummary library, boolean signedIn) {
        StringBuilder note = new StringBuilder();
        if (offline && library.isEmpty()) {
            note.append("Your app settings are restored too.");
        }
        if (!offline) {
            note.append(file.fromThisApp
                    ? "This file comes from another version of this app, so its app settings can't be used. "
                            + "Yours don't change."
                    : "This file has no app settings, so yours don't change.");
            note.append("\n\nTitles are loaded from Trakt. This needs a connection and can take a few minutes, "
                    + "but no Trakt account.");
        }
        if (signedIn) {
            note.append((note.length() > 0) ? "\n\n" : "")
                .append("You're signed in to Trakt. The next sync adds this library to your account "
                        + "and brings back titles that are still there.");
        }
        return note.toString();
    }

    boolean offersChoice() {
        return this.addSummary != null;
    }

}
