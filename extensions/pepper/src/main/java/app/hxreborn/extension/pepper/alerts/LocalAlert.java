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
package app.hxreborn.extension.pepper.alerts;

import java.util.Locale;
import java.util.Objects;

import org.json.JSONException;
import org.json.JSONObject;

final class LocalAlert {

    private static final String ID_KEY = "id";

    private static final String KEYWORD_KEY = "keyword";

    private static final String MIN_PRICE_KEY = "minPrice";

    private static final String MAX_PRICE_KEY = "maxPrice";

    private static final String MIN_TEMPERATURE_KEY = "minTemperature";

    private final String id;

    private final String keyword;

    private final Integer minPrice;

    private final Integer maxPrice;

    private final int minTemperature;

    LocalAlert(String id, String keyword, Integer minPrice, Integer maxPrice, int minTemperature) {
        this.id = id;
        this.keyword = keyword;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.minTemperature = minTemperature;
    }

    String getId() {
        return this.id;
    }

    String getKeyword() {
        return this.keyword;
    }

    Integer getMinPrice() {
        return this.minPrice;
    }

    Integer getMaxPrice() {
        return this.maxPrice;
    }

    int getMinTemperature() {
        return this.minTemperature;
    }

    String normalizedKeyword() {
        return this.keyword.trim().toLowerCase(Locale.ROOT);
    }

    boolean hasSameCriteria(LocalAlert other) {
        return normalizedKeyword().equals(other.normalizedKeyword()) && Objects.equals(this.minPrice, other.minPrice)
                && Objects.equals(this.maxPrice, other.maxPrice) && this.minTemperature == other.minTemperature;
    }

    JSONObject toJson() throws JSONException {
        JSONObject json = new JSONObject();
        json.put(ID_KEY, this.id);
        json.put(KEYWORD_KEY, this.keyword);
        if (this.minPrice != null) {
            json.put(MIN_PRICE_KEY, this.minPrice.intValue());
        }
        if (this.maxPrice != null) {
            json.put(MAX_PRICE_KEY, this.maxPrice.intValue());
        }
        json.put(MIN_TEMPERATURE_KEY, this.minTemperature);
        return json;
    }

    static LocalAlert fromJson(JSONObject json) throws JSONException {
        Integer minPrice = json.has(MIN_PRICE_KEY) ? Integer.valueOf(json.getInt(MIN_PRICE_KEY)) : null;
        Integer maxPrice = json.has(MAX_PRICE_KEY) ? Integer.valueOf(json.getInt(MAX_PRICE_KEY)) : null;
        return new LocalAlert(json.getString(ID_KEY), json.getString(KEYWORD_KEY), minPrice, maxPrice,
                json.optInt(MIN_TEMPERATURE_KEY, 0));
    }

}
