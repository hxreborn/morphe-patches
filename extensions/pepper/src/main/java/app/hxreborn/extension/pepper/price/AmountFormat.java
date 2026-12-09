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
import java.math.RoundingMode;

final class AmountFormat {

    private static final char NONE = 0;

    private static final int GROUP_SIZE = 3;

    private static final int CENT_DIGITS = 2;

    private static final BigDecimal HALF_CENT = new BigDecimal("0.005");

    private final char decimalSeparator;

    private final char groupingSeparator;

    private final BigDecimal value;

    private final boolean hasCents;

    private AmountFormat(char decimalSeparator, char groupingSeparator, BigDecimal value, boolean hasCents) {
        this.decimalSeparator = decimalSeparator;
        this.groupingSeparator = groupingSeparator;
        this.value = value;
        this.hasCents = hasCents;
    }

    static AmountFormat of(String amount) {
        int last = Math.max(amount.lastIndexOf(','), amount.lastIndexOf('.'));
        int fractionDigits = (last < 0) ? 0 : amount.length() - last - 1;
        boolean hasCents = fractionDigits > 0 && fractionDigits <= CENT_DIGITS;
        char decimalSeparator = hasCents ? amount.charAt(last) : NONE;
        String integerPart = hasCents ? amount.substring(0, last) : amount;
        String fraction = hasCents ? amount.substring(last + 1) : "";
        char groupingSeparator = NONE;
        StringBuilder digits = new StringBuilder();
        int groupLength = 0;
        for (int i = 0; i < integerPart.length(); i++) {
            char c = integerPart.charAt(i);
            if (Character.isDigit(c)) {
                digits.append(c);
                groupLength++;
                continue;
            }
            if ((groupingSeparator != NONE && c != groupingSeparator) || c == decimalSeparator
                    || (groupingSeparator != NONE && groupLength != GROUP_SIZE)) {
                return null;
            }
            groupingSeparator = c;
            groupLength = 0;
        }
        if (groupingSeparator != NONE && groupLength != GROUP_SIZE) {
            return null;
        }
        BigDecimal value = new BigDecimal(fraction.isEmpty() ? digits.toString() : digits + "." + fraction);
        return new AmountFormat(decimalSeparator, groupingSeparator, value, hasCents);
    }

    boolean reads(double amount) {
        return this.value.subtract(BigDecimal.valueOf(amount)).abs().compareTo(HALF_CENT) < 0;
    }

    String format(BigDecimal amount, AmountFormat fallback) {
        boolean withCents = this.hasCents || amount.stripTrailingZeros().scale() > 0;
        char decimal = (this.decimalSeparator != NONE) ? this.decimalSeparator : fallback.decimalSeparator;
        char grouping = (this.groupingSeparator != NONE) ? this.groupingSeparator : fallback.groupingSeparator;
        if ((withCents && decimal == NONE) || (grouping != NONE && grouping == decimal)) {
            return null;
        }
        BigDecimal rounded = amount.setScale(withCents ? CENT_DIGITS : 0, RoundingMode.HALF_UP);
        String plain = rounded.toPlainString();
        int point = plain.indexOf('.');
        String integerDigits = (point < 0) ? plain : plain.substring(0, point);
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < integerDigits.length(); i++) {
            int remaining = integerDigits.length() - i;
            if (i > 0 && grouping != NONE && remaining % GROUP_SIZE == 0) {
                text.append(grouping);
            }
            text.append(integerDigits.charAt(i));
        }
        if (point >= 0) {
            text.append(decimal).append(plain, point + 1, plain.length());
        }
        return text.toString();
    }

}
