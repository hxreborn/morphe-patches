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
package app.hxreborn.extension.aliexpress.coins;

import java.util.Map;

import org.junit.Assert;
import org.junit.Test;

public class DailyCoinsTest {

    private static final long SIGN_TIME_MILLIS = 1796254767930L;

    @Test
    public void checkInParametersMatchTheCoinsPage() {
        Map<String, String> parameters = DailyCoins.checkInParameters(SIGN_TIME_MILLIS);

        Assert.assertEquals("productSignInCoinChannel", parameters.get("playCode"));
        Assert.assertEquals("1796254767930", parameters.get("signTimeMills"));
        Assert.assertEquals("2E2280406IM61M8MG1F2FB", parameters.get("asac"));
        Assert.assertEquals(3, parameters.size());
    }

}
