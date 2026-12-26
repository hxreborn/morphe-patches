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
package app.hxreborn.extension.bereal.promos;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import app.hxreborn.extension.bereal.PatchSettings;
import app.morphe.extension.shared.Utils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public final class PromotionsTest {

    @Before
    public void attachContext() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    @After
    public void restoreDefaults() {
        PatchSettings.REMOVE_PROMOTIONS.save(false);
    }

    @Test
    public void keepsPromotionsByDefault() {
        assertFalse(Promotions.removed());
    }

    @Test
    public void hidesAShownPromotionWhenRemoved() {
        PatchSettings.REMOVE_PROMOTIONS.save(true);

        assertFalse(Promotions.shown(true));
    }

    @Test
    public void keepsAnAbsentPromotionAbsentWhenShown() {
        assertFalse(Promotions.shown(false));
    }

    @Test
    public void keepsAShownPromotionWhenNotRemoved() {
        assertTrue(Promotions.shown(true));
    }

    @Test
    public void dismissesAPromotionWhenRemoved() {
        PatchSettings.REMOVE_PROMOTIONS.save(true);

        assertTrue(Promotions.dismissed(false));
    }

    @Test
    public void keepsADismissedPromotionDismissedWhenNotRemoved() {
        assertTrue(Promotions.dismissed(true));
        assertFalse(Promotions.dismissed(false));
    }

}
