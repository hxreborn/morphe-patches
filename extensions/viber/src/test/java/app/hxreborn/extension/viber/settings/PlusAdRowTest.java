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

import android.view.View;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.viber.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
@SuppressWarnings("deprecation")
public class PlusAdRowTest {

    private static final int ROW_ID = 101;

    private static final int TITLE_ID = 102;

    @Test
    @Config(shadows = { PlusAdRowTest.AppliedHideAds.class, PlusAdRowTest.HostRow.class })
    public void showAdsFreeSwitchFollowingHideAds() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSetting.HIDE_ADS.id, false);
        Assert.assertFalse(boundToggle().isChecked());
        PatchSettings.setEnabled(PatchSetting.HIDE_ADS.id, true);
        Assert.assertTrue(boundToggle().isChecked());
    }

    @Test
    public void preserveNativeSwitchWithoutAppliedPatch() {
        Switch toggle = new Switch(RuntimeEnvironment.getApplication());
        toggle.setChecked(false);
        PlusAdRow.bind(toggle);
        Assert.assertFalse(toggle.isChecked());
        Assert.assertTrue(toggle.isEnabled());
    }

    @Test
    public void preserveNativeClickWithoutAppliedPatch() {
        Switch toggle = new Switch(RuntimeEnvironment.getApplication());
        AtomicBoolean clicked = new AtomicBoolean();
        toggle.setOnClickListener((view) -> clicked.set(true));
        PlusAdRow.bind(toggle);
        toggle.performClick();
        Assert.assertTrue(clicked.get());
    }

    private static Switch boundToggle() {
        LinearLayout row = new LinearLayout(RuntimeEnvironment.getApplication());
        row.setId(ROW_ID);
        row.setVisibility(View.GONE);
        TextView title = new TextView(row.getContext());
        title.setId(TITLE_ID);
        Switch toggle = new Switch(row.getContext());
        row.addView(title);
        row.addView(toggle);
        PlusAdRow.bind(toggle);
        return toggle;
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    public static final class AppliedHideAds {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "hideAds".equals(key) ? "hideAds" : null;
        }

    }

    @Implements(value = PlusAdRow.class, isInAndroidSdk = false)
    public static final class HostRow {

        @Implementation
        protected static int adsFreeRowId() {
            return ROW_ID;
        }

        @Implementation
        protected static int adsFreeTitleViewId() {
            return TITLE_ID;
        }

        @Implementation
        protected static int adsFreeTitleText() {
            return android.R.string.ok;
        }

    }

}
