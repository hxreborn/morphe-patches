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

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class ShippingTotal {

    private static final Pattern AMOUNT = Pattern.compile("\\d(?:[\\d.,\\u00a0\\u202f ]*\\d)?");

    private static final String TOTAL_SEPARATOR = " = ";

    private ShippingTotal() {
    }

    public static String withTotal(String shippingDisplay, Double price, Double shipping, Boolean freeShipping,
            String priceDisplay) {
        if (shippingDisplay == null || price == null || shipping == null || Boolean.TRUE.equals(freeShipping)
                || price <= 0 || shipping <= 0) {
            return shippingDisplay;
        }
        String template = (priceDisplay != null) ? priceDisplay : shippingDisplay;
        double templateValue = (priceDisplay != null) ? price : shipping;
        Matcher templateAmount = AMOUNT.matcher(template);
        Matcher shippingAmount = AMOUNT.matcher(shippingDisplay);
        if (!templateAmount.find() || !shippingAmount.find()) {
            return shippingDisplay;
        }
        AmountFormat templateFormat = AmountFormat.of(templateAmount.group());
        AmountFormat shippingFormat = AmountFormat.of(shippingAmount.group());
        if (templateFormat == null || shippingFormat == null || !templateFormat.reads(templateValue)
                || !shippingFormat.reads(shipping)) {
            return shippingDisplay;
        }
        String total = templateFormat.format(BigDecimal.valueOf(price).add(BigDecimal.valueOf(shipping)),
                shippingFormat);
        if (total == null) {
            return shippingDisplay;
        }
        return shippingDisplay + TOTAL_SEPARATOR + template.substring(0, templateAmount.start()) + total
                + template.substring(templateAmount.end());
    }

}
