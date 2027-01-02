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
package app.hxreborn.extension.aliexpress.product;

import java.math.BigDecimal;
import java.util.Map;

import app.hxreborn.extension.aliexpress.PatchSettings;

@SuppressWarnings("unused")
public final class PriceRanges {

    private static final BigDecimal NOTABLE_RATIO = BigDecimal.valueOf(2);

    private PriceRanges() {
    }

    public static void showIfEnabled(Map<String, Object> page) {
        if (PatchSettings.showPriceRanges()) {
            show(page);
        }
    }

    static void show(Map<String, Object> page) {
        Map<String, Object> details = child(page, "global", "bizContext");
        Map<String, Object> highestPrice = child(details, "priceInfo", "saleMaxPrice");
        Map<String, Object> components = child(page, "data");
        if (highestPrice == null || components == null || child(details, "localSyncInfo", "skuPriceMap") == null) {
            return;
        }
        for (Object component : components.values()) {
            Map<String, Object> price = child(component, "fields", "price");
            if (price != null && price.get("sellPriceLocal") instanceof String shown
                    && isNotablyHigher(highestPrice.get("value"), shown)) {
                String formatted = shown.substring(0, shown.indexOf('|'));
                price.put("rangePrice", formatted + " - " + highestPrice.get("amountCent"));
            }
        }
    }

    private static boolean isNotablyHigher(Object highestAmount, String shownPrice) {
        if (!(highestAmount instanceof String highest)) {
            return false;
        }
        String[] parts = shownPrice.split("\\|", -1);
        if (parts.length != 3) {
            return false;
        }
        try {
            BigDecimal shownAmount = new BigDecimal(parts[1] + "." + parts[2]);
            return new BigDecimal(highest).compareTo(shownAmount.multiply(NOTABLE_RATIO)) >= 0;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> child(Object parent, String... keys) {
        Object current = parent;
        for (String key : keys) {
            current = (current instanceof Map<?, ?> fields) ? fields.get(key) : null;
        }
        return (current instanceof Map<?, ?>) ? (Map<String, Object>) current : null;
    }

}
