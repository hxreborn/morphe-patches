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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class MessageReadTest {

    private static final String SENDER = "Ana <ana@example.com>";

    private static final String SUBJECT = "Plan";

    @Test
    public void plainBodyIsReadable() {
        // given
        FakeMessage message = new FakeMessage();
        message.fullBody = "Full body text.";

        // when
        MessageRead read = MessageRead.from(message);

        // then
        assertEquals(MessageStatus.READABLE, read.status);
        assertEquals("Full body text.", read.email.body);
        assertEquals(SENDER, read.email.sender);
        assertEquals(SUBJECT, read.email.subject);
        assertFalse(read.email.truncated);
    }

    @Test
    public void fullBodyWinsOverTrimmedBody() {
        // given
        FakeMessage message = new FakeMessage();
        message.fullBody = "Reply with quoted history.";
        message.trimmedBody = "Reply.";

        // when
        MessageRead read = MessageRead.from(message);

        // then
        assertEquals("Reply with quoted history.", read.email.body);
    }

    @Test
    public void htmlThatConvertsToBlankFallsBackToTrimmedBody() {
        // given
        FakeMessage message = new FakeMessage();
        message.html = true;
        message.fullBody = "<html><head><style>p{}</style></head><body><div hidden>x</div></body></html>";
        message.trimmedBody = "<p>Trimmed text</p>";

        // when
        MessageRead read = MessageRead.from(message);

        // then
        assertEquals(MessageStatus.READABLE, read.status);
        assertEquals("Trimmed text", read.email.body);
    }

    @Test
    public void blankBodiesFallBackToSnippet() {
        // given
        FakeMessage message = new FakeMessage();
        message.html = true;
        message.fullBody = "<p> </p>";
        message.trimmedBody = "  ";
        message.snippet = " Snippet text ";

        // when
        MessageRead read = MessageRead.from(message);

        // then
        assertEquals("Snippet text", read.email.body);
    }

    @Test
    public void noTextIsEmpty() {
        // when
        MessageRead read = MessageRead.from(new FakeMessage());

        // then
        assertEquals(MessageStatus.EMPTY, read.status);
        assertNull(read.email);
    }

    @Test
    public void rightsProtectedIsCheckedBeforeAnyBodyGetter() {
        // given
        FakeMessage message = new FakeMessage();
        message.rightsProtected = true;
        message.fullBody = "Secret";

        // when
        MessageRead read = MessageRead.from(message);

        // then
        assertEquals(MessageStatus.PROTECTED, read.status);
        assertEquals(0, message.contentReads);
    }

    @Test
    public void encryptedMailIsProtected() {
        // given
        FakeMessage message = new FakeMessage();
        message.encrypted = true;
        message.signedOrEncrypted = true;
        message.smimeUnpacked = true;
        message.fullBody = "Decrypted secret";

        // when
        MessageRead read = MessageRead.from(message);

        // then
        assertEquals(MessageStatus.PROTECTED, read.status);
        assertEquals(0, message.contentReads);
    }

    @Test
    public void smimeMailNotYetUnpackedIsProtected() {
        // given
        FakeMessage message = new FakeMessage();
        message.signedOrEncrypted = true;
        message.fullBody = "Unknown";

        // when
        MessageRead read = MessageRead.from(message);

        // then
        assertEquals(MessageStatus.PROTECTED, read.status);
        assertEquals(0, message.contentReads);
    }

    @Test
    public void unpackedSignedOnlyMailIsReadable() {
        // given
        FakeMessage message = new FakeMessage();
        message.signedOrEncrypted = true;
        message.smimeUnpacked = true;
        message.fullBody = "Signed text";

        // when
        MessageRead read = MessageRead.from(message);

        // then
        assertEquals(MessageStatus.READABLE, read.status);
        assertEquals("Signed text", read.email.body);
    }

    @Test
    public void protectionCheckThatThrowsFailsClosed() {
        // given
        FakeMessage message = new FakeMessage();
        message.protectionFailure = true;
        message.fullBody = "Text";

        // when
        MessageRead read = MessageRead.from(message);

        // then
        assertEquals(MessageStatus.PROTECTED, read.status);
        assertEquals(0, message.contentReads);
    }

    @Test
    public void bodyGetterThatThrowsIsUnreadable() {
        // given
        FakeMessage message = new FakeMessage();
        message.contentFailure = true;

        // when
        MessageRead read = MessageRead.from(message);

        // then
        assertEquals(MessageStatus.UNREADABLE, read.status);
        assertNull(read.email);
    }

    @Test
    public void htmlCutDuringConversionIsMarkedTruncated() {
        // given
        FakeMessage message = new FakeMessage();
        message.html = true;
        StringBuilder html = new StringBuilder();
        while (html.length() <= HtmlText.MAX_INPUT_CHARS) {
            html.append("<p>text</p>");
        }
        message.fullBody = html.toString();

        // when
        MessageRead read = MessageRead.from(message);

        // then
        assertTrue(read.email.truncated);
    }

    private static final class FakeMessage implements MessageFields {

        private boolean rightsProtected;

        private boolean encrypted;

        private boolean signedOrEncrypted;

        private boolean smimeUnpacked;

        private boolean html;

        private boolean protectionFailure;

        private boolean contentFailure;

        private String fullBody;

        private String trimmedBody;

        private String snippet;

        private int contentReads;

        @Override
        public boolean isRightsProtected() {
            if (this.protectionFailure) {
                throw new IllegalStateException("license unavailable");
            }
            return this.rightsProtected;
        }

        @Override
        public boolean isEncrypted() {
            return this.encrypted;
        }

        @Override
        public boolean isSignedOrEncrypted() {
            return this.signedOrEncrypted;
        }

        @Override
        public boolean isSmimeUnpacked() {
            return this.smimeUnpacked;
        }

        @Override
        public String sender() {
            return content(SENDER);
        }

        @Override
        public String subject() {
            return content(SUBJECT);
        }

        @Override
        public String fullBody() {
            return content(this.fullBody);
        }

        @Override
        public String trimmedBody() {
            return content(this.trimmedBody);
        }

        @Override
        public String snippet() {
            return content(this.snippet);
        }

        @Override
        public boolean isHtml() {
            this.contentReads++;
            return this.html;
        }

        @Override
        public String messageId() {
            return null;
        }

        @Override
        public long sentTimestamp() {
            return 0L;
        }

        private String content(String value) {
            this.contentReads++;
            if (this.contentFailure) {
                throw new IllegalStateException("body unavailable");
            }
            return value;
        }

    }

}
