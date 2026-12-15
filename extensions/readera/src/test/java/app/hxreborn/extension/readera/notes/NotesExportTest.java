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

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class NotesExportTest {

    private static final String BOOK_TITLE = "Book title";

    private static final String SECTION = "Collection";

    @Test
    public void emptyExportHasNoNotes() {
        NotesExport export = new NotesExport();

        Assert.assertTrue(export.isEmpty());
        Assert.assertEquals("", export.text());
    }

    @Test
    public void notesFollowTheirSectionWithBookTitles() {
        NotesExport export = new NotesExport();
        export.addSection(SECTION);
        export.addNote("Quote", "Note", BOOK_TITLE);
        export.addNote("Review", null, BOOK_TITLE);

        Assert.assertFalse(export.isEmpty());
        Assert.assertEquals(SECTION + "\n\nQuote\n\nNote\n" + BOOK_TITLE + "\n\nReview\n" + BOOK_TITLE, export.text());
    }

    @Test
    public void sectionWithoutNotesIsLeftOut() {
        NotesExport export = new NotesExport();
        export.addSection("Empty");
        export.addSection(SECTION);
        export.addNote("Quote", null, BOOK_TITLE);

        Assert.assertEquals(SECTION + "\n\nQuote\n" + BOOK_TITLE, export.text());
    }

    @Test
    public void blankNoteIsSkipped() {
        NotesExport export = new NotesExport();
        export.addSection(SECTION);
        export.addNote(null, null, BOOK_TITLE);

        Assert.assertTrue(export.isEmpty());
        Assert.assertEquals("", export.text());
    }

    @Test
    public void noteWithoutBookTitleHasNoTitleLine() {
        NotesExport export = new NotesExport();
        export.addNote("Quote", null, null);

        Assert.assertEquals("Quote", export.text());
    }

    @Test
    public void exportFitsInTextUpToTheLimit() {
        NotesExport atLimit = new NotesExport();
        atLimit.addNote(repeat(NotesExport.MAX_TEXT_LENGTH), null, null);
        NotesExport overLimit = new NotesExport();
        overLimit.addNote(repeat(NotesExport.MAX_TEXT_LENGTH + 1), null, null);

        Assert.assertTrue(atLimit.fitsInText());
        Assert.assertFalse(overLimit.fitsInText());
    }

    private static String repeat(int length) {
        StringBuilder text = new StringBuilder(length);
        for (int index = 0; index < length; index++) {
            text.append('a');
        }
        return text.toString();
    }

}
