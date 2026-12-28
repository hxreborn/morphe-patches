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
package app.hxreborn.extension.deepseek.localapi.host;

import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

public final class AnswerEnvelopeTest {

    @Test
    public void bothCodesZeroIsSuccess() throws ChatFailure {
        AnswerEnvelope envelope = AnswerEnvelope
            .parse("{\"code\":0,\"msg\":\"\",\"data\":{\"biz_code\":0,\"biz_msg\":\"\",\"biz_data\":{\"a\":1}}}");

        Assert.assertTrue(envelope.isSuccess());
    }

    @Test
    public void missingBizCodeIsSuccess() throws ChatFailure {
        Assert.assertTrue(AnswerEnvelope.parse("{\"code\":0,\"data\":{}}").isSuccess());
        Assert.assertTrue(AnswerEnvelope.parse("{\"code\":0,\"data\":null}").isSuccess());
    }

    @Test
    public void bizCodeMakesItFailure() throws ChatFailure {
        Assert.assertFalse(biz(26, "Bad id").isSuccess());
    }

    @Test
    public void signInCodesAreSignedOut() throws ChatFailure {
        for (int code : new int[] { 40002, 40003 }) {
            assertKind(FailureKind.SIGNED_OUT, code(code, "x"));
        }
    }

    @Test
    public void checkCodesNeedVerification() throws ChatFailure {
        for (int code : new int[] { 40303, 40304, 40305, 40306 }) {
            assertKind(FailureKind.VERIFICATION_NEEDED, code(code, "x"));
        }
    }

    @Test
    public void restrictedAccountIsUnavailable() throws ChatFailure {
        assertKind(FailureKind.UNAVAILABLE, code(40005, "Account restricted"));
    }

    @Test
    public void tooManyRequestsCodeIsRateLimited() throws ChatFailure {
        assertKind(FailureKind.RATE_LIMITED, code(40029, ""));
    }

    @Test
    public void proofOfWorkCodesAreMarked() throws ChatFailure {
        for (int code : new int[] { 40006, 40007, 40300, 40301 }) {
            Assert.assertTrue(code(code, "x").isProofOfWorkRefused());
            assertKind(FailureKind.UPSTREAM_ERROR, code(code, "x"));
        }
        Assert.assertFalse(code(40303, "x").isProofOfWorkRefused());
    }

    @Test
    public void runningReplyIsBusy() throws ChatFailure {
        for (int code : new int[] { 11, 24, 25 }) {
            assertKind(FailureKind.UPSTREAM_BUSY, biz(code, "x"));
        }
    }

    @Test
    public void chatStatusCodesAreRateLimited() throws ChatFailure {
        for (int code : new int[] { 5, 29 }) {
            assertKind(FailureKind.RATE_LIMITED, biz(code, "x"));
        }
    }

    @Test
    public void invalidParametersAndEmptyPromptAreInvalidRequest() throws ChatFailure {
        for (int code : new int[] { 2, 6 }) {
            assertKind(FailureKind.INVALID_REQUEST, biz(code, "x"));
        }
    }

    @Test
    public void deletedSessionIsMarked() throws ChatFailure {
        Assert.assertTrue(biz(1, "x").isSessionGone());
        assertKind(FailureKind.UPSTREAM_ERROR, biz(1, "x"));
    }

    @Test
    public void knownCodeWinsOverText() throws ChatFailure {
        AnswerEnvelope envelope = biz(3, "rate_limit, session not found");

        assertKind(FailureKind.UPSTREAM_ERROR, envelope);
        Assert.assertFalse(envelope.isSessionGone());
    }

    @Test
    public void textDecidesForUnknownCode() throws ChatFailure {
        assertKind(FailureKind.RATE_LIMITED, biz(99, "请求过于频繁"));
        assertKind(FailureKind.UPSTREAM_BUSY, biz(99, "Parallel chat limit"));
        Assert.assertTrue(biz(99, "Session not found").isSessionGone());
    }

    @Test
    public void unknownCodeIsUpstreamError() throws ChatFailure {
        assertKind(FailureKind.UPSTREAM_ERROR,
                AnswerEnvelope.parse("{\"code\":50000,\"msg\":\"Oops\",\"data\":{\"biz_msg\":null}}"));
    }

    @Test
    public void unreadableAnswersFailWithoutRepeatingBody() {
        for (String body : new String[] { "", "<html>private</html>", "[]", "{\"code\":0", "{\"private\":1}",
                "{\"code\":0} private" }) {
            ChatFailure failure = Assert.assertThrows(body, ChatFailure.class, () -> AnswerEnvelope.parse(body));

            Assert.assertEquals(FailureKind.UPSTREAM_ERROR, failure.kind);
            Assert.assertFalse(failure.getMessage().contains("private"));
        }
    }

    @Test
    public void createAnswerGivesSessionId() throws ChatFailure {
        Assert.assertEquals("0a1b", created("{\"id\":\"0a1b\"}").createdSessionId());
    }

    @Test
    public void unusableSessionIdIsNull() throws ChatFailure {
        for (String session : new String[] { "null", "{}", "{\"id\":null}", "{\"id\":\"\"}", "{\"id\":\"null\"}" }) {
            Assert.assertNull(session, created(session).createdSessionId());
        }
        Assert.assertNull(code(0, "").createdSessionId());
    }

    @Test
    public void httpStatusesHaveTheirKinds() {
        Assert.assertEquals(FailureKind.SIGNED_OUT, UpstreamFailure.ofHttpStatus(401).kind);
        Assert.assertEquals(FailureKind.VERIFICATION_NEEDED, UpstreamFailure.ofHttpStatus(403).kind);
        Assert.assertEquals(FailureKind.RATE_LIMITED, UpstreamFailure.ofHttpStatus(429).kind);
        Assert.assertEquals(FailureKind.UPSTREAM_ERROR, UpstreamFailure.ofHttpStatus(503).kind);
    }

    private static void assertKind(FailureKind kind, AnswerEnvelope envelope) {
        Assert.assertEquals(kind, envelope.failureKind());
    }

    private static AnswerEnvelope code(int code, String message) throws ChatFailure {
        return AnswerEnvelope.parse("{\"code\":" + code + ",\"msg\":\"" + message + "\",\"data\":null}");
    }

    private static AnswerEnvelope biz(int code, String message) throws ChatFailure {
        return AnswerEnvelope.parse("{\"code\":0,\"msg\":\"\",\"data\":{\"biz_code\":" + code + ",\"biz_msg\":\""
                + message + "\",\"biz_data\":null}}");
    }

    private static AnswerEnvelope created(String session) throws ChatFailure {
        return AnswerEnvelope
            .parse("{\"code\":0,\"data\":{\"biz_code\":0,\"biz_data\":{\"chat_session\":" + session + "}}}");
    }

}
