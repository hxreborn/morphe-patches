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
package app.hxreborn.extension.deepseek.autocontinue;

import java.util.LinkedHashMap;
import java.util.Map;

import android.os.SystemClock;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = AutoContinueTest.AppliedAutoContinue.class)
public final class AutoContinueTest {

    private static final String SESSION = "session";

    private static final String PAUSE_TEXT = "The reply reached its length limit";

    private static int lastMessageId;

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
        Assert.assertTrue(PatchSettings.autoContinue());
        AutoContinue.streamStarted(SESSION);
    }

    @Test
    public void otherSessionThanTheLastStreamIsNotContinued() {
        AutoContinue.streamStarted("other");
        Assert.assertFalse(AutoContinue.claimContinue(SESSION, nextMessage(), AutoContinue.INCOMPLETE_STATUS,
                PAUSE_TEXT));
    }

    @Test
    public void noStreamStartedMeansNoContinue() {
        AutoContinue.streamStarted(null);
        Assert.assertFalse(AutoContinue.claimContinue(SESSION, nextMessage(), AutoContinue.INCOMPLETE_STATUS,
                PAUSE_TEXT));
    }

    @Test
    public void continueAfterAPlainSendStartsAStream() {
        AutoContinue.streamStarted("fresh");

        Assert.assertTrue(AutoContinue.claimContinue("fresh", nextMessage(), AutoContinue.INCOMPLETE_STATUS,
                PAUSE_TEXT));
    }

    @Test
    public void refuseAReplyTheUserStoppedWithServerTextPresent() {
        AutoContinue.userStopped(SESSION);

        Assert.assertFalse(AutoContinue.claimContinue(SESSION, nextMessage(), AutoContinue.INCOMPLETE_STATUS,
                PAUSE_TEXT));
    }

    @Test
    public void continueAgainWhenANewStreamStartsAfterStop() {
        AutoContinue.userStopped(SESSION);
        AutoContinue.streamStarted(SESSION);

        Assert.assertTrue(AutoContinue.claimContinue(SESSION, nextMessage(), AutoContinue.INCOMPLETE_STATUS,
                PAUSE_TEXT));
    }

    @Test
    public void stoppingAnotherSessionKeepsThisOneContinuing() {
        AutoContinue.userStopped("other");

        Assert.assertTrue(AutoContinue.claimContinue(SESSION, nextMessage(), AutoContinue.INCOMPLETE_STATUS,
                PAUSE_TEXT));
    }

    @Test
    public void stopWithoutASessionChangesNothing() {
        AutoContinue.userStopped(null);

        Assert.assertTrue(AutoContinue.claimContinue(SESSION, nextMessage(), AutoContinue.INCOMPLETE_STATUS,
                PAUSE_TEXT));
    }

    @Test
    public void pausedChatDoesNotContinueAfterAnotherChatStreams() {
        AutoContinue.streamStarted("chatB");
        Assert.assertFalse(AutoContinue.claimContinue("chatB", nextMessage(), "FINISHED", null));

        Assert.assertFalse(AutoContinue.claimContinue(SESSION, nextMessage(), AutoContinue.INCOMPLETE_STATUS,
                PAUSE_TEXT));
    }

    @After
    public void resetPreferences() {
        PatchSettings.resetToDefaults();
    }

    @Test
    public void continueAPausedReplyThatCarriesTheServerText() {
        Assert.assertTrue(AutoContinue.claimContinue(SESSION, nextMessage(), AutoContinue.INCOMPLETE_STATUS,
                PAUSE_TEXT));
    }

    @Test
    public void skipAReplyWhenTheSwitchIsOff() {
        PatchSettings.setEnabled(PatchSettings.AUTO_CONTINUE, false);

        Assert.assertFalse(AutoContinue.claimContinue(SESSION, nextMessage(), AutoContinue.INCOMPLETE_STATUS,
                PAUSE_TEXT));
    }

    @Test
    public void followTheSwitchWithoutRestarting() {
        int message = nextMessage();
        PatchSettings.setEnabled(PatchSettings.AUTO_CONTINUE, false);
        Assert.assertFalse(AutoContinue.claimContinue(SESSION, message, AutoContinue.INCOMPLETE_STATUS, PAUSE_TEXT));

        PatchSettings.setEnabled(PatchSettings.AUTO_CONTINUE, true);

        Assert.assertTrue(AutoContinue.claimContinue(SESSION, message, AutoContinue.INCOMPLETE_STATUS, PAUSE_TEXT));
    }

    @Test
    public void skipAReplyWithoutASessionId() {
        Assert.assertFalse(AutoContinue.claimContinue(null, nextMessage(), AutoContinue.INCOMPLETE_STATUS,
                PAUSE_TEXT));
        Assert.assertFalse(AutoContinue.claimContinue("", nextMessage(), AutoContinue.INCOMPLETE_STATUS,
                PAUSE_TEXT));
    }

    @Test
    public void skipAFinishedReply() {
        Assert.assertFalse(AutoContinue.claimContinue(SESSION, nextMessage(), "FINISHED", PAUSE_TEXT));
    }

    @Test
    public void skipAReplyWithoutAStatus() {
        Assert.assertFalse(AutoContinue.claimContinue(SESSION, nextMessage(), null, PAUSE_TEXT));
    }

    @Test
    public void skipAReplyTheUserStopped() {
        Assert.assertFalse(AutoContinue.claimContinue(SESSION, nextMessage(), AutoContinue.INCOMPLETE_STATUS, null));
        Assert.assertFalse(AutoContinue.claimContinue(SESSION, nextMessage(), AutoContinue.INCOMPLETE_STATUS, ""));
        Assert.assertFalse(AutoContinue.claimContinue(SESSION, nextMessage(), AutoContinue.INCOMPLETE_STATUS,
                "  \n"));
    }

    @Test
    public void stopAtTheCapForOneReply() {
        int message = nextMessage();
        for (int attempt = 0; attempt < AutoContinue.MAX_CONTINUES_PER_REPLY; attempt++) {
            SystemClock.setCurrentTimeMillis(SystemClock.uptimeMillis() + AutoContinue.MIN_GAP_MS);
            Assert.assertTrue(AutoContinue.claimContinue(SESSION, message, AutoContinue.INCOMPLETE_STATUS,
                    PAUSE_TEXT));
        }
        SystemClock.setCurrentTimeMillis(SystemClock.uptimeMillis() + AutoContinue.MIN_GAP_MS);

        Assert.assertFalse(AutoContinue.claimContinue(SESSION, message, AutoContinue.INCOMPLETE_STATUS,
                PAUSE_TEXT));
    }

    @Test
    public void refuseASecondContinueInsideTheGap() {
        int message = nextMessage();
        Assert.assertTrue(AutoContinue.claimContinue(SESSION, message, AutoContinue.INCOMPLETE_STATUS, PAUSE_TEXT));

        Assert.assertFalse(AutoContinue.claimContinue(SESSION, message, AutoContinue.INCOMPLETE_STATUS, PAUSE_TEXT));
    }

    @Test
    public void startOverAfterTheReplyFinishes() {
        int message = nextMessage();
        for (int attempt = 0; attempt < AutoContinue.MAX_CONTINUES_PER_REPLY; attempt++) {
            SystemClock.setCurrentTimeMillis(SystemClock.uptimeMillis() + AutoContinue.MIN_GAP_MS);
            AutoContinue.claimContinue(SESSION, message, AutoContinue.INCOMPLETE_STATUS, PAUSE_TEXT);
        }
        AutoContinue.claimContinue(SESSION, message, "FINISHED", null);

        Assert.assertTrue(AutoContinue.claimContinue(SESSION, message, AutoContinue.INCOMPLETE_STATUS, PAUSE_TEXT));
    }

    @Test
    public void pickTheHighestPositiveMessageKey() {
        Map<Integer, String> messages = new LinkedHashMap<>();
        messages.put(Integer.MIN_VALUE, "root");
        messages.put(4, "user");
        messages.put(9, "assistant");
        messages.put(6, "user");

        Assert.assertEquals(Integer.valueOf(9), AutoContinue.latestMessageKey(messages));
    }

    @Test
    public void ignoreNegativeAndNonIntegerMessageKeys() {
        Map<Object, String> messages = new LinkedHashMap<>();
        messages.put(Integer.MIN_VALUE, "root");
        messages.put(-3, "draft");
        messages.put("7", "text");

        Assert.assertNull(AutoContinue.latestMessageKey(messages));
    }

    @Test
    public void findNoMessageInAnEmptyMap() {
        Assert.assertNull(AutoContinue.latestMessageKey(new LinkedHashMap<Integer, String>()));
    }

    private int nextMessage() {
        lastMessageId++;
        return lastMessageId;
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedAutoContinue {

        @Implementation
        protected static boolean autoContinue() {
            return true;
        }

    }

}
