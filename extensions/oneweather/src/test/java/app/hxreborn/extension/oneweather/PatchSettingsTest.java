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
package app.hxreborn.extension.oneweather;

import java.util.Collections;

import android.content.Context;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public class PatchSettingsTest {

    private static final String[] ON_BY_DEFAULT = { PatchSettings.HIDE_SHORTS, PatchSettings.HIDE_SPONSORED_STORIES,
            PatchSettings.HIDE_SKYLA, PatchSettings.HIDE_NEWS_TAB, PatchSettings.HIDE_RATING_AND_WIDGET_PROMPTS };

    private final Context context = RuntimeEnvironment.getApplication();

    @After
    public void clearSettings() {
        PatchSettings.resetToDefaults(this.context);
    }

    @Test
    public void hidesEverythingButWildfireAndWeatherCardsAtFirst() {
        for (String key : ON_BY_DEFAULT) {
            Assert.assertTrue(key, PatchSettings.isEnabled(key));
        }
        Assert.assertFalse(PatchSettings.isEnabled(PatchSettings.HIDE_WILDFIRE_CARDS));
        Assert.assertTrue(PatchSettings.hiddenTodayCards().isEmpty());
    }

    @Test
    public void readsTheSavedSwitchInHostHooks() {
        PatchSettings.setEnabled(this.context, PatchSettings.HIDE_NEWS_TAB, false);

        Assert.assertFalse(PatchSettings.isEnabled(PatchSettings.HIDE_NEWS_TAB));
        Assert.assertTrue(PatchSettings.isEnabled(PatchSettings.HIDE_SKYLA));
    }

    @Test
    public void readsTheSavedCardsInHostHooks() {
        PatchSettings.setHiddenTodayCards(this.context, Collections.singleton("RADAR"));

        Assert.assertEquals(Collections.singleton("RADAR"), PatchSettings.hiddenTodayCards());
    }

    @Test
    public void clearsEveryStoredSettingOnReset() {
        for (String key : ON_BY_DEFAULT) {
            PatchSettings.setEnabled(this.context, key, false);
        }
        PatchSettings.setEnabled(this.context, PatchSettings.HIDE_WILDFIRE_CARDS, true);
        PatchSettings.setHiddenTodayCards(this.context, Collections.singleton("RADAR"));

        PatchSettings.resetToDefaults(this.context);

        Assert.assertTrue(PatchSettings.preferences(this.context).getAll().isEmpty());
    }

}
