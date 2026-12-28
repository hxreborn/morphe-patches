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
package app.hxreborn.extension.viber.header;

import android.content.Context;
import android.graphics.Bitmap;
import android.text.Spanned;
import android.text.style.ImageSpan;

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
@Config(manifest = Config.NONE, sdk = 28, shadows = HeaderTitleTest.HostImages.class)
public class HeaderTitleTest {

    private static final String APP_NAME = "Viber";

    private final Context context = RuntimeEnvironment.getApplication();

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(this.context);
        PatchSettings.resetToDefaults();
    }

    @After
    public void resetPreferences() {
        PatchSettings.resetToDefaults();
    }

    @Test
    public void showWordWithoutChoice() {
        Assert.assertEquals(HeaderLogo.VIBER, PatchSettings.headerLogo());

        Spanned title = (Spanned) HeaderTitle.replace(this.context, APP_NAME);

        Assert.assertEquals(APP_NAME, title.toString());
        Assert.assertEquals(1, title.getSpans(0, title.length(), ImageSpan.class).length);
    }

    @Test
    public void keepViberTitleForOriginal() {
        PatchSettings.setHeaderLogo(HeaderLogo.ORIGINAL);

        Assert.assertSame(APP_NAME, HeaderTitle.replace(this.context, APP_NAME));
    }

    @Test
    public void keepMissingTitle() {
        Assert.assertNull(HeaderTitle.replace(this.context, null));
    }

    @Test
    public void readEverySavedChoice() {
        for (HeaderLogo logo : HeaderLogo.values()) {
            PatchSettings.setHeaderLogo(logo);
            PatchSettings.initialize(this.context);

            Assert.assertEquals(logo, PatchSettings.headerLogo());
        }
    }

    @Test
    public void showWordForUnknownChoice() {
        Assert.assertEquals(HeaderLogo.VIBER, HeaderLogo.of("removed_logo"));
    }

    @Implements(value = HeaderImage.class, isInAndroidSdk = false)
    @SuppressWarnings("unused")
    public static final class HostImages {

        @Implementation
        protected Bitmap create(HeaderLogo logo) {
            return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        }

    }

}
