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
package app.hxreborn.extension.viber.settings;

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

import app.hxreborn.extension.viber.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = { HidePolishMessageTest.Applied.class })
@SuppressWarnings("deprecation")
public final class HidePolishMessageTest {

    @Before
    public void prepare() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
    }

    @After
    public void reset() {
        PatchSettings.resetToDefaults();
    }

    @Test
    public void hidePolishMessageByDefault() {
        Assert.assertEquals(Boolean.FALSE, PatchSettings.polishMessageEnabled(true));
    }

    @Test
    public void keepViberFlagWhenSwitchedOff() {
        PatchSettings.setEnabled(PatchSetting.HIDE_POLISH_MESSAGE.id, false);
        Assert.assertEquals(Boolean.TRUE, PatchSettings.polishMessageEnabled(true));
        Assert.assertEquals(Boolean.FALSE, PatchSettings.polishMessageEnabled(false));
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings("unused")
    public static final class Applied {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "hidePolishMessage".equals(key) ? "hidePolishMessage" : null;
        }

    }

}
