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

import java.io.IOException;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class ImportPromptTest {

    private static final String TITLE = "{\"id\":1,\"tmId\":1,\"t\":\"Dark\",\"a\":\"2025-01-02T03:04:05Z\"}";

    private static final BackupSummary EMPTY = new BackupSummary(0, 0, 0, 0, 0);

    private static ImportPrompt prompt(boolean offline, BackupSummary library, boolean signedIn) throws IOException {
        BackupFile file = SampleLibrary
            .parse("{\"version\":2,\"createdAt\":\"2026-12-27T12:00:00Z\",\"shows\":{\"cH\":[" + TITLE
                    + "]},\"movies\":{\"cW\":[" + TITLE + "," + TITLE + "]},\"lists\":{}}");
        return ImportPrompt.of(file, offline, library, signedIn);
    }

    @Test
    public void emptyLibraryNeedsNoChoice() throws IOException {
        ImportPrompt prompt = prompt(true, EMPTY, false);
        Assert.assertEquals("The backup from December 27, 2026 has 1 show and 2 movies.", prompt.message);
        Assert.assertFalse(prompt.offersChoice());
        Assert.assertEquals("Your app settings are restored too.", prompt.note);
    }

    @Test
    public void backupOfAnEmptyLibraryHasOnlySettings() throws IOException {
        BackupFile file = SampleLibrary.parse("{\"version\":2,\"shows\":{},\"movies\":{},\"lists\":{}}");
        Assert.assertEquals("The backup has only app settings.", ImportPrompt.of(file, true, EMPTY, false).message);
    }

    @Test
    public void replacingSaysWhatIsDeleted() throws IOException {
        ImportPrompt prompt = prompt(true, new BackupSummary(1300, 1, 0, 2, 0), false);
        Assert.assertTrue(prompt.offersChoice());
        Assert.assertEquals(
                "Keeps your 1,300 shows, 1 movie and 2 lists. Adds what's missing. Your app settings don't change.",
                prompt.addSummary);
        Assert.assertEquals("Deletes your 1,300 shows, 1 movie and 2 lists first. Your app settings are replaced too.",
                prompt.replaceSummary);
    }

    @Test
    public void officialBackupMentionsSettingsAndConnection() throws IOException {
        String note = prompt(false, EMPTY, false).note;
        Assert.assertTrue(note, note.startsWith("This file has no app settings, so yours don't change."));
        Assert.assertTrue(note, note.contains("needs a connection"));
        Assert.assertFalse(note, note.contains("signed in"));
    }

    @Test
    public void signedInUserIsToldAboutTheNextSync() throws IOException {
        Assert.assertTrue(prompt(true, EMPTY, true).note.contains("You're signed in to Trakt."));
    }

}
