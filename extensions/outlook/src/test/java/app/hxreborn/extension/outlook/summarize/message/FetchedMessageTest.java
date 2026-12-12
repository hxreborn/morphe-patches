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

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class FetchedMessageTest {

    private static final String SNIPPET = "Preview line";

    private static final String FETCHED_BODY = "Downloaded body text.";

    @Test
    public void fetchedBodyReplacesTheSnippet() {
        // given
        ListedMessage listed = new ListedMessage();

        // when
        MessageRead read = MessageRead.from(new FetchedMessage(listed, FETCHED_BODY));

        // then
        assertEquals(MessageStatus.READABLE, read.status());
        assertEquals(FETCHED_BODY, read.email().body);
        assertEquals("id-1", read.email().messageId);
    }

    @Test
    public void storedFullBodyWinsOverFetchedBody() {
        // given
        ListedMessage listed = new ListedMessage();
        listed.fullBody = "Stored full body.";

        // when
        MessageRead read = MessageRead.from(new FetchedMessage(listed, FETCHED_BODY));

        // then
        assertEquals("Stored full body.", read.email().body);
    }

    @Test
    public void blankFetchedBodyNeverFallsBackToTheSnippet() {
        // when
        MessageRead read = MessageRead.from(new FetchedMessage(new ListedMessage(), " "));

        // then
        assertEquals(MessageStatus.EMPTY, read.status());
    }

    @Test
    public void unreadableFactoryCarriesNoEmail() {
        // when
        MessageRead read = MessageRead.unreadable();

        // then
        assertEquals(MessageStatus.UNREADABLE, read.status());
        assertNull(read.email());
    }

    private static final class ListedMessage implements MessageFields {

        private String fullBody;

        @Override
        public boolean isRightsProtected() {
            return false;
        }

        @Override
        public boolean isEncrypted() {
            return false;
        }

        @Override
        public boolean isSignedOrEncrypted() {
            return false;
        }

        @Override
        public boolean isSmimeUnpacked() {
            return false;
        }

        @Override
        public String sender() {
            return "Ana <ana@example.com>";
        }

        @Override
        public String subject() {
            return "Plan";
        }

        @Override
        public String fullBody() {
            return this.fullBody;
        }

        @Override
        public String trimmedBody() {
            return null;
        }

        @Override
        public String snippet() {
            return SNIPPET;
        }

        @Override
        public boolean isHtml() {
            return false;
        }

        @Override
        public String messageId() {
            return "id-1";
        }

        @Override
        public long sentTimestamp() {
            return 0L;
        }

    }

}
