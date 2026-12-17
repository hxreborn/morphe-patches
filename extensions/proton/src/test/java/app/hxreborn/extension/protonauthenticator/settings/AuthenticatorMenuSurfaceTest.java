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
package app.hxreborn.extension.protonauthenticator.settings;

import android.content.Context;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.proton.PatchedBuild;
import app.hxreborn.extension.proton.settings.MenuViews;
import app.hxreborn.extension.proton.theme.PatchesTheme;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public final class AuthenticatorMenuSurfaceTest {

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    @Config(shadows = { PatchedBuild.AuthenticatorBinding.class, LightColors.class })
    public void translucentLightSecondaryGivesLightCards() {
        assertFalse(MenuViews.activity().isDarkTheme());
    }

    @Test
    @Config(shadows = { PatchedBuild.AuthenticatorBinding.class, NightColors.class })
    public void translucentNightSecondaryKeepsDarkCards() {
        assertTrue(MenuViews.activity().isDarkTheme());
    }

    @Implements(value = PatchesTheme.class, isInAndroidSdk = false)
    @SuppressWarnings("unused")
    public static final class LightColors {

        @Implementation
        public static int backgroundNorm(Context context) {
            return 0xFFFFFFFF;
        }

        @Implementation
        public static int backgroundSecondary(Context context) {
            return 0x06000000;
        }

    }

    @Implements(value = PatchesTheme.class, isInAndroidSdk = false)
    @SuppressWarnings("unused")
    public static final class NightColors {

        @Implementation
        public static int backgroundNorm(Context context) {
            return 0x00000000;
        }

        @Implementation
        public static int backgroundSecondary(Context context) {
            return 0x7F000000;
        }

    }

}
