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
package app.hxreborn.extension.kick.quality;

import java.util.Collections;

import android.app.Application;

import app.hxreborn.extension.kick.PatchSettings;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = VideoSizeShadow.class)
public class VideoQualityTest {

    private static final Integer PICKED_SIZE = 480;

    private static final Integer AUTOMATIC_SIZE = 720;

    private final Application application = RuntimeEnvironment.getApplication();

    @Before
    public void switchOff() {
        PatchSettings.setEnabled(this.application, PatchSettings.REMEMBER_VIDEO_QUALITY, false);
    }

    @After
    public void clearSettings() {
        PatchSettings.preferences(this.application).edit().clear().commit();
        ReflectionHelpers.setStaticField(VideoQuality.class, "chosenQuality", null);
    }

    @Test
    public void switchedOffKeepsTheQualityPickedInThisPlayer() {
        VideoQuality.saveSize(this.application, PICKED_SIZE);

        assertSame(PICKED_SIZE, restoredSize(PICKED_SIZE));
    }

    @Test
    public void switchedOffLeavesAutomaticToTheHost() {
        VideoQuality.saveSize(this.application, null);
        VideoQuality.saveSize(this.application, AUTOMATIC_SIZE);

        assertNull(restoredSize(AUTOMATIC_SIZE));
    }

    @Test
    public void switchedOffIgnoresTheStoredChoice() {
        PatchSettings.preferences(this.application).edit().putInt(PatchSettings.VIDEO_QUALITY, PICKED_SIZE).commit();

        assertNull(restoredSize(null));
    }

    @Test
    public void switchingOnRestoresTheStoredChoice() {
        PatchSettings.preferences(this.application).edit().putInt(PatchSettings.VIDEO_QUALITY, PICKED_SIZE).commit();

        PatchSettings.setEnabled(this.application, PatchSettings.REMEMBER_VIDEO_QUALITY, true);

        assertSame(PICKED_SIZE, restoredSize(AUTOMATIC_SIZE));
    }

    private Object restoredSize(Object currentSize) {
        return VideoQuality.restoreSize(this.application, Collections.singletonList(PICKED_SIZE), currentSize);
    }

}
