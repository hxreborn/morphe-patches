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
package app.hxreborn.extension.aliexpress.spin;

import java.util.Map;

import org.junit.Assert;
import org.junit.Test;

public class DailySpinTest {

    private static final String ASAC = "2E248307SAK521T42BMOEB";

    @Test
    public void parametersMatchThePlayAndEarnPage() {
        Map<String, String> parameters = DailySpin.parameters("en_ES", "EUR", ASAC);

        Assert.assertEquals("GAME_CENTER_NEW_1.0", parameters.get("playCode"));
        Assert.assertEquals("en", parameters.get("lang"));
        Assert.assertEquals("ES", parameters.get("country"));
        Assert.assertEquals("EUR", parameters.get("currency"));
        Assert.assertEquals(ASAC, parameters.get("asac"));
        Assert.assertEquals(5, parameters.size());
    }

    @Test
    public void unknownLanguageOrCurrencyBuildsNoRequest() {
        Assert.assertNull(DailySpin.parameters(null, "EUR", ASAC));
        Assert.assertNull(DailySpin.parameters("en_ES", null, ASAC));
        Assert.assertNull(DailySpin.parameters("en", "EUR", ASAC));
    }

}
