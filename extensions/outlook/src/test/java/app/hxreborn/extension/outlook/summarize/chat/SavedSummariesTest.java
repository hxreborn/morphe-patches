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
package app.hxreborn.extension.outlook.summarize.chat;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.outlook.summarize.message.MessageFixtures;
import app.hxreborn.extension.outlook.summarize.message.ThreadRead;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class SavedSummariesTest {

    private static final String SENDER = "Ana <ana@example.com>";

    private static final String SUBJECT = "Contract";

    private static final String BODY = "Please send the signed contract by Friday.";

    private static final String SUMMARY = "Ana asks for the contract.";

    private final SavedSummaries store = ChatFixtures.savedSummaries();

    @After
    public void clearStore() {
        this.store.clear();
    }

    @Test
    public void savedTurnsComeBackInOrder() {
        // given
        List<SavedTurn> turns = Arrays.asList(new SavedTurn(null, SUMMARY), new SavedTurn("Who?", "Ana."));

        // when
        this.store.save("message:a", turns);
        List<SavedTurn> found = this.store.find("message:a");

        // then
        assertEquals(2, found.size());
        assertNull(found.get(0).question());
        assertEquals(SUMMARY, found.get(0).answer());
        assertEquals("Who?", found.get(1).question());
        assertEquals("Ana.", found.get(1).answer());
    }

    @Test
    public void storeKeepsOnlyTheNewestMessages() {
        // when
        for (int index = 0; index <= SavedSummaries.MAX_ENTRIES; index++) {
            this.store.save("message:" + index, Collections.singletonList(new SavedTurn(null, SUMMARY)));
        }

        // then
        assertEquals(SavedSummaries.MAX_ENTRIES, this.store.size());
        assertTrue(this.store.find("message:0").isEmpty());
        assertEquals(1, this.store.find("message:" + SavedSummaries.MAX_ENTRIES).size());
    }

    @Test
    public void savingAgainReplacesTheEntry() {
        // given
        this.store.save("message:a", Collections.singletonList(new SavedTurn(null, SUMMARY)));

        // when
        this.store.save("message:a", Collections.singletonList(new SavedTurn(null, "Second take.")));

        // then
        assertEquals(1, this.store.size());
        assertEquals("Second take.", this.store.find("message:a").get(0).answer());
    }

    @Test
    public void keyUsesTheMessageIdWhenThereIsOne() {
        // when
        String first = SavedSummaries.keyFor(MessageFixtures.email(SENDER, SUBJECT, BODY, "id-1"));
        String edited = SavedSummaries.keyFor(MessageFixtures.email(SENDER, SUBJECT, BODY + " Thanks.", "id-1"));

        // then
        assertEquals(first, edited);
        assertTrue(first.startsWith("message:"));
    }

    @Test
    public void keyFallsBackToTheMessageText() {
        // when
        String first = SavedSummaries.keyFor(MessageFixtures.email(SENDER, SUBJECT, BODY, false));
        String same = SavedSummaries.keyFor(MessageFixtures.email(SENDER, SUBJECT, BODY, false));
        String other = SavedSummaries.keyFor(MessageFixtures.email(SENDER, SUBJECT, "Other text.", false));

        // then
        assertEquals(first, same);
        assertNotEquals(first, other);
        assertTrue(first.startsWith("text:"));
    }

    @Test
    public void threadKeyChangesWhenAReplyArrives() {
        // given
        ThreadRead thread = ThreadRead.from("thread-1",
                Arrays.asList(MessageFixtures.threadMessage(SENDER, BODY, "id-1", 1L),
                        MessageFixtures.threadMessage(SENDER, "Sent.", "id-2", 2L)));
        ThreadRead same = ThreadRead.from("thread-1",
                Arrays.asList(MessageFixtures.threadMessage(SENDER, BODY, "id-1", 1L),
                        MessageFixtures.threadMessage(SENDER, "Sent.", "id-2", 2L)));
        ThreadRead replied = ThreadRead.from("thread-1",
                Arrays.asList(MessageFixtures.threadMessage(SENDER, BODY, "id-1", 1L),
                        MessageFixtures.threadMessage(SENDER, "Sent.", "id-2", 2L),
                        MessageFixtures.threadMessage(SENDER, "Thanks.", "id-3", 3L)));

        // when
        String key = SavedSummaries.keyFor(thread);

        // then
        assertTrue(key.startsWith("thread:"));
        assertEquals(key, SavedSummaries.keyFor(same));
        assertNotEquals(key, SavedSummaries.keyFor(replied));
    }

    @Test
    public void malformedStoreReadsAsEmpty() {
        // given
        ChatFixtures.savedSummariesPreferences().edit().putString("entries", "{not json").commit();

        // then
        assertTrue(this.store.find("message:a").isEmpty());
        assertEquals(0, this.store.size());
    }

}
