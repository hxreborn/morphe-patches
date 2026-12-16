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
package app.hxreborn.extension.deepseek.chat.exportmarkdown;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.Test;

public final class ChatSnapshotTest {

    private static final class FakeSource implements MessageSource {

        private final Map<Object, String> roles = new HashMap<>();

        private final Map<Object, String> statuses = new HashMap<>();

        private final Map<Object, String> texts = new HashMap<>();

        private int textReads;

        void add(Object message, String role, String status, String text) {
            this.roles.put(message, role);
            this.statuses.put(message, status);
            this.texts.put(message, text);
        }

        @Override
        public boolean fromUser(Object message) {
            return "USER".equals(this.roles.get(message));
        }

        @Override
        public String status(Object message) {
            return this.statuses.get(message);
        }

        @Override
        public String text(Object message) {
            this.textReads++;
            return this.texts.get(message);
        }

    }

    @Test
    public void readEveryMessageInDisplayOrder() {
        FakeSource source = new FakeSource();
        Object first = new Object();
        Object second = new Object();
        source.add(first, "USER", "FINISHED", "Hello");
        source.add(second, "ASSISTANT", "FINISHED", "Hi");

        List<ExportedMessage> snapshot = ChatSnapshot.read(Arrays.asList(first, second), source);

        Assert.assertEquals(2, snapshot.size());
        Assert.assertTrue(snapshot.get(0).fromUser);
        Assert.assertEquals("Hello", snapshot.get(0).text);
        Assert.assertFalse(snapshot.get(1).fromUser);
        Assert.assertEquals("Hi", snapshot.get(1).text);
    }

    @Test
    public void neverReadTheTextOfAFilteredMessage() {
        FakeSource source = new FakeSource();
        Object filtered = new Object();
        source.add(filtered, "ASSISTANT", "CONTENT_FILTER", "retracted");

        List<ExportedMessage> snapshot = ChatSnapshot.read(Arrays.asList(filtered), source);

        Assert.assertEquals(MessageState.FILTERED, snapshot.get(0).state);
        Assert.assertEquals("", snapshot.get(0).text);
        Assert.assertEquals(0, source.textReads);
    }

    @Test
    public void treatAMissingTextAsEmpty() {
        FakeSource source = new FakeSource();
        Object message = new Object();
        source.add(message, "ASSISTANT", "FINISHED", null);

        Assert.assertEquals("", ChatSnapshot.read(Arrays.asList(message), source).get(0).text);
    }

    @Test
    public void skipANullMessage() {
        FakeSource source = new FakeSource();
        Object message = new Object();
        source.add(message, "USER", "FINISHED", "Hello");

        Assert.assertEquals(1, ChatSnapshot.read(Arrays.asList(null, message), source).size());
    }

    @Test
    public void readNothingWithoutAMessageList() {
        Assert.assertTrue(ChatSnapshot.read(null, new FakeSource()).isEmpty());
    }

}
