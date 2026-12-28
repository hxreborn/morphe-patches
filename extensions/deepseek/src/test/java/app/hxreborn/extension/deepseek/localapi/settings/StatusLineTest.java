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
package app.hxreborn.extension.deepseek.localapi.settings;

import java.util.Locale;

import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.service.LocalApiStatus;
import app.hxreborn.extension.deepseek.localapi.service.ServerState;

public final class StatusLineTest {

    private static final int PORT = 8765;

    private static final String RUNNING = "Running on port 8765";

    private static StatusLine line(ServerState state, FailureKind failure) {
        return StatusLine.of(new LocalApiStatus(state, PORT, failure, false));
    }

    private static StatusLine stoppableLine(FailureKind failure) {
        return StatusLine.of(new LocalApiStatus(ServerState.LISTENING, PORT, failure, true));
    }

    private static String text(StatusLine line) {
        return String.format(Locale.ROOT, line.english, line.arguments);
    }

    @Test
    public void saysOffWhileTheServerIsOff() {
        Assert.assertEquals("Off", text(line(ServerState.OFF, null)));
    }

    @Test
    public void saysOffAfterAFailedRequestOnceTheServerIsOff() {
        Assert.assertEquals("Off", text(line(ServerState.OFF, FailureKind.NO_NETWORK)));
    }

    @Test
    public void saysStartingWhileTheServerStarts() {
        Assert.assertEquals("Starting", text(line(ServerState.STARTING, null)));
    }

    @Test
    public void namesThePortWhileRunning() {
        Assert.assertEquals(RUNNING, text(line(ServerState.LISTENING, null)));
    }

    @Test
    public void warnsAboutTheKeyWhenAnotherAppHasThePort() {
        String expected = "Another app uses port 8765 and may have received your key. "
                + "Choose another port, then replace the key";

        Assert.assertEquals(expected, text(line(ServerState.PORT_TAKEN, null)));
        Assert.assertEquals(expected, text(line(ServerState.PORT_TAKEN, FailureKind.NO_NETWORK)));
    }

    @Test
    public void saysThatAndroidStoppedTheServer() {
        Assert.assertEquals("Android stopped it in the background. Open DeepSeek to start it again",
                text(stoppableLine(null)));
    }

    @Test
    public void reportsAFailureBeforeTheBackgroundStop() {
        Assert.assertEquals("No network", text(stoppableLine(FailureKind.NO_NETWORK)));
    }

    @Test
    public void saysTheServerCouldNotStart() {
        Assert.assertEquals("Couldn't start", text(line(ServerState.FAILED, null)));
    }

    @Test
    public void asksToSignInAfterASignedOutFailure() {
        Assert.assertEquals("Sign in to DeepSeek to answer requests",
                text(line(ServerState.LISTENING, FailureKind.SIGNED_OUT)));
    }

    @Test
    public void asksToPassTheCheckAfterAVerificationFailure() {
        Assert.assertEquals(
                "Paused: DeepSeek asks for a captcha. Send a message in a chat, solve the captcha, "
                        + "then switch Local API off and on",
                text(line(ServerState.LISTENING, FailureKind.VERIFICATION_NEEDED)));
    }

    @Test
    public void reportsAMissingNetwork() {
        Assert.assertEquals("No network", text(line(ServerState.LISTENING, FailureKind.NO_NETWORK)));
    }

    @Test
    public void reportsAnAccountLimit() {
        Assert.assertEquals("DeepSeek is limiting this account. Try again later",
                text(line(ServerState.LISTENING, FailureKind.RATE_LIMITED)));
    }

    @Test
    public void reportsABusyDeepSeekServer() {
        Assert.assertEquals("DeepSeek's server is busy", text(line(ServerState.LISTENING, FailureKind.UPSTREAM_BUSY)));
    }

    @Test
    public void keepsTheRunningTextForFailuresTheUserCannotFix() {
        for (FailureKind failure : new FailureKind[] { FailureKind.INVALID_REQUEST, FailureKind.UNKNOWN_MODEL,
                FailureKind.QUEUE_FULL, FailureKind.TIMEOUT, FailureKind.CANCELLED, FailureKind.UPSTREAM_ERROR,
                FailureKind.UNAVAILABLE }) {
            Assert.assertEquals(failure.name(), RUNNING, text(line(ServerState.LISTENING, failure)));
        }
    }

}
