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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.content.Context;
import android.content.SharedPreferences;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public class ChosenQualityTest {

    private static final int AUTOMATIC_LIMIT = 720;

    private static final List<Integer> FULL_HD_STREAM = Arrays.asList(1080, 720, 480, 360, 160);

    private static final List<Integer> SD_STREAM = Arrays.asList(480, 360, 160);

    private SharedPreferences preferences;

    private ChosenQuality chosenQuality;

    @Before
    public void createChosenQuality() {
        this.preferences = RuntimeEnvironment.getApplication()
            .getSharedPreferences("chosen_quality_test", Context.MODE_PRIVATE);
        this.chosenQuality = new ChosenQuality(this.preferences);
    }

    @Test
    public void staysAutomaticUntilAQualityIsChosen() {
        Assert.assertEquals(ChosenQuality.AUTOMATIC, this.chosenQuality.restore(FULL_HD_STREAM));
    }

    @Test
    public void restoresTheChosenQualityAfterARestart() {
        this.chosenQuality.save(1080, true);

        Assert.assertEquals(1080, new ChosenQuality(this.preferences).restore(FULL_HD_STREAM));
    }

    @Test
    public void ignoresTheLimitThatFollowsAutomatic() {
        this.chosenQuality.save(1080, true);

        this.chosenQuality.save(ChosenQuality.AUTOMATIC, true);
        this.chosenQuality.save(AUTOMATIC_LIMIT, true);

        Assert.assertEquals(ChosenQuality.AUTOMATIC, this.chosenQuality.restore(FULL_HD_STREAM));
    }

    @Test
    public void savesAChoiceMadeAfterAutomatic() {
        this.chosenQuality.save(ChosenQuality.AUTOMATIC, true);
        this.chosenQuality.save(AUTOMATIC_LIMIT, true);

        this.chosenQuality.save(360, true);

        Assert.assertEquals(360, this.chosenQuality.restore(FULL_HD_STREAM));
    }

    @Test
    public void keepsTheChoiceWhenAStreamOnlyOffersLess() {
        this.chosenQuality.save(1080, true);

        int restored = this.chosenQuality.restore(SD_STREAM);
        this.chosenQuality.save(restored, true);

        Assert.assertEquals(480, restored);
        Assert.assertEquals(1080, this.chosenQuality.restore(FULL_HD_STREAM));
    }

    @Test
    public void restoresTheLowestQualityWhenAStreamOnlyOffersMore() {
        this.chosenQuality.save(160, true);

        Assert.assertEquals(360, this.chosenQuality.restore(Arrays.asList(720, 360)));
        Assert.assertEquals(360, this.chosenQuality.restore(Arrays.asList(360, 720)));
    }

    @Test
    public void skipsTracksWithoutASize() {
        this.chosenQuality.save(480, true);

        Assert.assertEquals(480, this.chosenQuality.restore(Arrays.asList(-1, 720, 480)));
        Assert.assertEquals(ChosenQuality.AUTOMATIC, this.chosenQuality.restore(Collections.singletonList(-1)));
    }

    @Test
    public void choiceMadeWhileSwitchedOffLeavesTheStoredOne() {
        this.chosenQuality.save(1080, true);

        this.chosenQuality.save(360, false);

        Assert.assertFalse(this.chosenQuality.isAutomatic());
        Assert.assertEquals(1080, this.chosenQuality.restore(FULL_HD_STREAM));
    }

    @Test
    public void automaticWhileSwitchedOffLeavesTheStoredChoice() {
        this.chosenQuality.save(1080, true);

        this.chosenQuality.save(ChosenQuality.AUTOMATIC, false);
        this.chosenQuality.save(AUTOMATIC_LIMIT, false);

        Assert.assertTrue(this.chosenQuality.isAutomatic());
        Assert.assertEquals(1080, this.chosenQuality.restore(FULL_HD_STREAM));
    }

    @Test
    public void staysAutomaticWhileNoTracksAreKnown() {
        this.chosenQuality.save(480, true);

        Assert.assertEquals(ChosenQuality.AUTOMATIC, this.chosenQuality.restore(Collections.emptyList()));
    }

}
