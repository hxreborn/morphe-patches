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
package app.hxreborn.extension.pepper.price;

import org.junit.Assert;
import org.junit.Test;

public class ShippingTotalTest {

    @Test
    public void euroCommaPriceGetsTotal() {
        Assert.assertEquals("9,99€ = 59,98€", ShippingTotal.withTotal("9,99€", 49.99, 9.99, false, "49,99€"));
    }

    @Test
    public void poundPriceKeepsLeadingSymbol() {
        Assert.assertEquals("£3.95 = £53.94", ShippingTotal.withTotal("£3.95", 49.99, 3.95, null, "£49.99"));
    }

    @Test
    public void wholePriceTakesDecimalSeparatorFromShipping() {
        Assert.assertEquals("3,95€ = 53,95€", ShippingTotal.withTotal("3,95€", 50.0, 3.95, false, "50€"));
    }

    @Test
    public void wholeAmountsStayWhole() {
        Assert.assertEquals("29 kr = 78 kr", ShippingTotal.withTotal("29 kr", 49.0, 29.0, false, "49 kr"));
    }

    @Test
    public void groupedPriceKeepsGrouping() {
        Assert.assertEquals("9,99€ = 1.308,99€", ShippingTotal.withTotal("9,99€", 1299.0, 9.99, false, "1.299€"));
        Assert.assertEquals("$99 = $1,398", ShippingTotal.withTotal("$99", 1299.0, 99.0, false, "$1,299"));
    }

    @Test
    public void ungroupedPriceStaysUngrouped() {
        Assert.assertEquals("9,99 zł = 1009,98 zł",
                ShippingTotal.withTotal("9,99 zł", 999.99, 9.99, false, "999,99 zł"));
    }

    @Test
    public void spaceGroupedPriceKeepsSpace() {
        Assert.assertEquals("9,99 zł = 1\u00a0308,99 zł",
                ShippingTotal.withTotal("9,99 zł", 1299.0, 9.99, false, "1\u00a0299,00 zł"));
    }

    @Test
    public void missingPriceDisplayUsesShippingFormat() {
        Assert.assertEquals("3,90€ = 32,80€", ShippingTotal.withTotal("3,90€", 28.9, 3.9, false, null));
    }

    @Test
    public void freeShippingKeepsText() {
        Assert.assertEquals("9,99€", ShippingTotal.withTotal("9,99€", 49.99, 9.99, true, "49,99€"));
    }

    @Test
    public void missingValuesKeepText() {
        Assert.assertNull(ShippingTotal.withTotal(null, 49.99, 9.99, false, "49,99€"));
        Assert.assertEquals("9,99€", ShippingTotal.withTotal("9,99€", null, 9.99, false, "49,99€"));
        Assert.assertEquals("9,99€", ShippingTotal.withTotal("9,99€", 49.99, null, false, "49,99€"));
        Assert.assertEquals("9,99€", ShippingTotal.withTotal("9,99€", 0.0, 9.99, false, "Gratis"));
    }

    @Test
    public void displayThatDisagreesWithValueKeepsText() {
        Assert.assertEquals("9,99€", ShippingTotal.withTotal("9,99€", 45.0, 9.99, false, "49,99€"));
        Assert.assertEquals("Envío", ShippingTotal.withTotal("Envío", 49.99, 9.99, false, "49,99€"));
    }

}
