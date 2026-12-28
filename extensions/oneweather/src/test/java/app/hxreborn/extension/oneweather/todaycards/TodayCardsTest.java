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
package app.hxreborn.extension.oneweather.todaycards;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import android.content.Context;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import app.hxreborn.extension.oneweather.PatchSettings;

@RunWith(RobolectricTestRunner.class)
public class TodayCardsTest {

    private final Context context = RuntimeEnvironment.getApplication();

    @After
    public void clearState() {
        PatchSettings.resetToDefaults(this.context);
        TodayCards.removeHidden(Collections.emptyMap());
    }

    @Test
    public void keepsEveryCardOfPatchesThatWereLeftOut() {
        PatchSettings.setHiddenTodayCards(this.context, Collections.singleton("RADAR"));
        Map<String, Object> cards = cards("SHORTS", "RADAR", "TABOOLA_FEED", "WILDFIRE_NEAR_YOU");

        Map<String, Object> visible = TodayCards.removeHidden(cards);

        Assert.assertEquals(new ArrayList<>(cards.keySet()), new ArrayList<>(visible.keySet()));
    }

    @Test
    public void offersOnlyTheTitledCardsInHostOrder() {
        TodayCards.removeHidden(cards("RADAR", "ALERT_TICKER", "SHORTS", "AIR_QUALITY", "BANNER_ATF"));

        List<TodayCard> offered = TodayCards.offered();

        Assert.assertEquals(Arrays.asList(TodayCard.RADAR, TodayCard.AIR_QUALITY), offered);
    }

    @Test
    public void offersEveryTitledCardBeforeTheHostBuiltItsList() {
        Assert.assertEquals(Arrays.asList(TodayCard.values()), TodayCards.offered());
    }

    @Test
    public void neverOffersACardThatHasItsOwnSwitch() {
        for (SwitchedCards switched : SwitchedCards.values()) {
            for (String key : switched.cardKeys) {
                Assert.assertNull(key, TodayCard.forKey(key));
            }
        }
    }

    @Test
    public void neverOffersOfficialWeatherAlerts() {
        Assert.assertNull(TodayCard.forKey("ALERT_TICKER"));
        Assert.assertNull(TodayCard.forKey("LIGHTNING_ALERTS"));
    }

    @Test
    public void capitalizesWordsLikeTheHost() {
        Assert.assertEquals("Hourly Forecast", TodayCard.capitalizeWords("HOURLY FORECAST"));
        Assert.assertEquals("Sun & Moon", TodayCard.capitalizeWords("Sun & moon"));
    }

    private static Map<String, Object> cards(String... keys) {
        Map<String, Object> cards = new LinkedHashMap<>();
        for (String key : keys) {
            cards.put(key, key);
        }
        return cards;
    }

}
