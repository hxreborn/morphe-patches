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
package app.hxreborn.extension.deepseek.training;

import java.time.Duration;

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
import org.robolectric.shadows.ShadowSystemClock;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = TrainingOptOutTest.AppliedKeepChatsOutOfTraining.class)
public final class TrainingOptOutTest {

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
        Assert.assertTrue(PatchSettings.keepChatsOutOfTraining());
    }

    @After
    public void resetPreferences() {
        PatchSettings.resetToDefaults();
    }

    @Test
    public void refuseToTurnTheOptionOnWhileTheSwitchIsOn() {
        Assert.assertFalse(TrainingOptOut.allowToggle(true));
    }

    @Test
    public void letTheOptionBeTurnedOffWhileTheSwitchIsOn() {
        Assert.assertTrue(TrainingOptOut.allowToggle(false));
    }

    @Test
    public void letTheOptionBeTurnedOnWhileTheSwitchIsOff() {
        PatchSettings.setEnabled(PatchSettings.KEEP_CHATS_OUT_OF_TRAINING, false);

        Assert.assertTrue(TrainingOptOut.allowToggle(true));
    }

    @Test
    public void sendFalseWhateverTheStockValueWhileTheSwitchIsOn() {
        Assert.assertFalse(TrainingOptOut.requestValue(true));
        Assert.assertFalse(TrainingOptOut.requestValue(false));
    }

    @Test
    public void leaveARequestThatDoesNotSetTheOptionUnchanged() {
        Assert.assertNull(TrainingOptOut.requestValue(null));
    }

    @Test
    public void sendTheStockValueWhileTheSwitchIsOff() {
        PatchSettings.setEnabled(PatchSettings.KEEP_CHATS_OUT_OF_TRAINING, false);

        Assert.assertTrue(TrainingOptOut.requestValue(true));
        Assert.assertFalse(TrainingOptOut.requestValue(false));
    }

    @Test
    public void followTheSwitchWithoutRestarting() {
        PatchSettings.setEnabled(PatchSettings.KEEP_CHATS_OUT_OF_TRAINING, false);
        Assert.assertTrue(TrainingOptOut.requestValue(true));

        PatchSettings.setEnabled(PatchSettings.KEEP_CHATS_OUT_OF_TRAINING, true);

        Assert.assertFalse(TrainingOptOut.requestValue(true));
        Assert.assertFalse(TrainingOptOut.allowToggle(true));
    }

    @Test
    public void requestNothingWhileTheSwitchIsOff() {
        PatchSettings.setEnabled(PatchSettings.KEEP_CHATS_OUT_OF_TRAINING, false);

        Assert.assertFalse(TrainingOptOut.shouldRequestOptOut(Boolean.TRUE));
    }

    @Test
    public void requestNothingWhileTheOptionIsOffOrStillLoading() {
        Assert.assertFalse(TrainingOptOut.shouldRequestOptOut(Boolean.FALSE));
        Assert.assertFalse(TrainingOptOut.shouldRequestOptOut(null));
    }

    @Test
    public void requestTheOptOutAgainOnlyAfterThirtySeconds() {
        Assert.assertTrue(TrainingOptOut.shouldRequestOptOut(Boolean.TRUE));
        Assert.assertFalse(TrainingOptOut.shouldRequestOptOut(Boolean.TRUE));

        ShadowSystemClock.advanceBy(Duration.ofMillis(29_999L));
        Assert.assertFalse(TrainingOptOut.shouldRequestOptOut(Boolean.TRUE));

        ShadowSystemClock.advanceBy(Duration.ofMillis(1L));
        Assert.assertTrue(TrainingOptOut.shouldRequestOptOut(Boolean.TRUE));
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedKeepChatsOutOfTraining {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.KEEP_CHATS_OUT_OF_TRAINING.equals(key)) ? key : null;
        }

    }

}
