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
package app.hxreborn.extension.deepseek.quota;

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
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = MessageLimitsTest.AppliedLiftLimits.class)
public final class MessageLimitsTest {

    private static final Integer QUOTA = 5;

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
        MessageLimits.editQuota(QUOTA);
        MessageLimits.regenerateQuota(QUOTA);
        ShadowToast.reset();
    }

    @After
    public void resetPreferences() {
        PatchSettings.resetToDefaults();
    }

    @Test
    public void hideTheQuotasFromTheAppWhenTheSwitchIsOn() {
        Assert.assertEquals(Integer.valueOf(Integer.MAX_VALUE), MessageLimits.editQuota(QUOTA));
        Assert.assertEquals(Integer.valueOf(Integer.MAX_VALUE), MessageLimits.regenerateQuota(null));
    }

    @Test
    public void keepStockLimitsWhenTheSwitchIsOff() {
        PatchSettings.setEnabled(PatchSettings.LIFT_EDIT_AND_REGENERATE_LIMITS, false);

        Assert.assertEquals(QUOTA, MessageLimits.editQuota(QUOTA));
        Assert.assertNull(MessageLimits.regenerateQuota(null));
        Assert.assertFalse(MessageLimits.sendEditAsNewMessage(6));
        Assert.assertFalse(MessageLimits.resendQuestion(6, false));
    }

    @Test
    public void leaveTheVersionsWithinTheQuotaToTheApp() {
        Assert.assertFalse(MessageLimits.sendEditAsNewMessage(5));
        Assert.assertFalse(MessageLimits.resendQuestion(5, false));
        ShadowLooper.idleMainLooper();
        Assert.assertNull(ShadowToast.getLatestToast());
    }

    @Test
    public void sendAnEditPastTheQuotaAsNewMessage() {
        Assert.assertTrue(MessageLimits.sendEditAsNewMessage(6));
    }

    @Test
    public void followAQuotaTheServerChanged() {
        MessageLimits.editQuota(9);

        Assert.assertFalse(MessageLimits.sendEditAsNewMessage(9));
        Assert.assertTrue(MessageLimits.sendEditAsNewMessage(10));
    }

    @Test
    public void saySoWhenTheQuestionIsSentAgain() {
        Assert.assertTrue(MessageLimits.resendQuestion(6, false));

        ShadowLooper.idleMainLooper();
        Assert.assertEquals("Regeneration limit reached. Sending your question again as a new version",
                ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void saySoWhenTheChosenOptionIsLeftOut() {
        Assert.assertTrue(MessageLimits.resendQuestion(6, true));

        ShadowLooper.idleMainLooper();
        Assert.assertEquals("Regeneration limit reached. Sending your question again as a new version, "
                + "without the option you chose", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void saySoOnlyOnceForEachNotice() {
        MessageLimits.resendQuestion(6, false);
        MessageLimits.resendQuestion(6, true);
        ShadowLooper.idleMainLooper();
        ShadowToast.reset();

        Assert.assertTrue(MessageLimits.resendQuestion(6, false));
        Assert.assertTrue(MessageLimits.resendQuestion(6, true));

        ShadowLooper.idleMainLooper();
        Assert.assertNull(ShadowToast.getLatestToast());
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedLiftLimits {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.LIFT_EDIT_AND_REGENERATE_LIMITS.equals(key)) ? key : null;
        }

    }

}
