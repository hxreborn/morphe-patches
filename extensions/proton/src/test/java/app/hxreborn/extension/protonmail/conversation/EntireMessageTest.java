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
package app.hxreborn.extension.protonmail.conversation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.proton.PatchedBuild;

@RunWith(RobolectricTestRunner.class)
public final class EntireMessageTest {

    private static final int APP_LIMIT = 14_000;

    private static final int HEIGHT_ROUNDED_UP_TO_THE_LIMIT = 16_351;

    private static final int LARGEST_HEIGHT_THE_APP_ALLOWS = 262_143;

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    @Config(shadows = { PatchedBuild.Mail.class })
    public void patchedBuildRaisesTheLimitWithoutCuttingTheBody() {
        assertTrue(EntireMessage.limitsHeight(false, false));
        assertFalse(EntireMessage.cutsBody(true));
        assertEquals(EntireMessage.HEIGHT_LIMIT_PX, EntireMessage.heightLimit(APP_LIMIT));
    }

    @Test
    @Config(shadows = { PatchedBuild.Mail.class })
    public void messageOnItsOwnScreenHasNoLimit() {
        assertFalse(EntireMessage.limitsHeight(false, true));
    }

    @Test
    @Config(shadows = { PatchedBuild.Mail.class })
    public void heightsRoundedUpToATextureLimitMoveToThatLimit() {
        assertEquals(16_384, EntireMessage.heightSafeForLayer(16_321));
        assertEquals(16_384, EntireMessage.heightSafeForLayer(HEIGHT_ROUNDED_UP_TO_THE_LIMIT));
        assertEquals(16_384, EntireMessage.heightSafeForLayer(16_383));
        assertEquals(8_192, EntireMessage.heightSafeForLayer(8_191));
    }

    @Test
    @Config(shadows = { PatchedBuild.Mail.class })
    public void otherHeightsStayTheSame() {
        for (int height : new int[] { 0, 63, 1_024, 16_320, 16_384, 16_385, 31_707, LARGEST_HEIGHT_THE_APP_ALLOWS }) {
            assertEquals(height, EntireMessage.heightSafeForLayer(height));
        }
    }

    @Test
    @Config(shadows = { PatchedBuild.Mail.class })
    public void switchedOffKeepsTheAppsHeights() {
        EntireMessage.setShown(false);

        assertAppDecisionsAreKept();
    }

    @Test
    public void unpatchedBuildKeepsTheAppsHeights() {
        assertAppDecisionsAreKept();
    }

    private static void assertAppDecisionsAreKept() {
        assertFalse(EntireMessage.limitsHeight(false, false));
        assertTrue(EntireMessage.limitsHeight(true, false));
        assertTrue(EntireMessage.cutsBody(true));
        assertEquals(APP_LIMIT, EntireMessage.heightLimit(APP_LIMIT));
        assertEquals(HEIGHT_ROUNDED_UP_TO_THE_LIMIT, EntireMessage.heightSafeForLayer(HEIGHT_ROUNDED_UP_TO_THE_LIMIT));
    }

}
