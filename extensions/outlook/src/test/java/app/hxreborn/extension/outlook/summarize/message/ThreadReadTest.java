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
package app.hxreborn.extension.outlook.summarize.message;

import java.util.Arrays;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public final class ThreadReadTest {

    private static final long FIRST_SENT = 1_000_000L;

    private static final long SECOND_SENT = 2_000_000L;

    private static final long THIRD_SENT = 3_000_000L;

    @Test
    public void messagesComeBackOldestFirst() {
        // given
        ThreadRead thread = ThreadRead.from("thread-1",
                Arrays.asList(MessageFixtures.threadMessage("Cid", "Third.", "id-3", THIRD_SENT),
                        MessageFixtures.threadMessage("Ana", "First.", "id-1", FIRST_SENT),
                        MessageFixtures.threadMessage("Ben", "Second.", "id-2", SECOND_SENT)));

        // then
        assertEquals(MessageStatus.READABLE, thread.status());
        assertEquals("thread-1", thread.threadId());
        assertEquals(3, thread.emails().size());
        assertEquals("First.", thread.emails().get(0).body());
        assertEquals("Second.", thread.emails().get(1).body());
        assertEquals("Third.", thread.emails().get(2).body());
        assertEquals(SECOND_SENT, thread.emails().get(1).sentAt());
    }

    @Test
    public void protectedMessagesAreLeftOut() {
        // given
        ThreadRead thread = ThreadRead.from("thread-1",
                Arrays.asList(MessageFixtures.threadMessage("Ana", "First.", "id-1", FIRST_SENT),
                        MessageFixtures.protectedThreadMessage("id-2", SECOND_SENT)));

        // then
        assertEquals(1, thread.emails().size());
        assertEquals("First.", thread.emails().get(0).body());
    }

    @Test
    public void threadOfProtectedMessagesIsProtected() {
        // given
        ThreadRead thread = ThreadRead.from(null,
                Arrays.asList(MessageFixtures.threadMessage("Ana", " ", "id-1", FIRST_SENT),
                        MessageFixtures.protectedThreadMessage("id-2", SECOND_SENT)));

        // then
        assertEquals(MessageStatus.PROTECTED, thread.status());
        assertEquals("", thread.threadId());
        assertEquals(0, thread.emails().size());
    }

}
