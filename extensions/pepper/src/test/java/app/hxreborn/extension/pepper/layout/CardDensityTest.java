/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.pepper.layout;

import android.content.Context;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.pepper.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public final class CardDensityTest {

    private static final int STOCK_LAYOUT_ID = 0x7f0d0123;

    private final Context context = RuntimeEnvironment.getApplication();

    @After
    public void resetSettings() {
        PatchSettings.resetToDefaults(this.context);
    }

    @Test
    public void unsetDensityReadsAsCompact() {
        Assert.assertEquals(CardDensity.COMPACT, CardDensity.read(this.context));
    }

    @Test
    public void savedDensityIsReadBack() {
        Assert.assertTrue(CardDensity.DENSE.save(this.context));

        Assert.assertEquals(CardDensity.DENSE, CardDensity.read(this.context));
    }

    @Test
    public void unknownStoredValueFallsBackToCompact() {
        PatchSettings.preferences(this.context).edit().putString(PatchSettings.DEAL_CARD_DENSITY, "huge").commit();

        Assert.assertEquals(CardDensity.COMPACT, CardDensity.read(this.context));
    }

    @Test
    public void defaultDensityKeepsTheStockResource() {
        Assert.assertEquals(STOCK_LAYOUT_ID, CompactDealCards.resource(CardDensity.DEFAULT, STOCK_LAYOUT_ID));
    }

}
