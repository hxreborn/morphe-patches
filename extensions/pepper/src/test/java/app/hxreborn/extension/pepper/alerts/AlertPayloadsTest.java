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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import android.os.Parcel;
import android.os.Parcelable;

@RunWith(RobolectricTestRunner.class)
public final class AlertPayloadsTest {

    @Test
    public void keywordPayloadBecomesAnAlertWithoutFilters() {
        Parcelable payload = new StringPayload("  ps5 slim ");

        LocalAlert alert = AlertPayloads.decode(payload, AlertPayloads.KIND_PLAIN);

        assertEquals("ps5 slim", alert.getKeyword());
        assertNull(alert.getMinPrice());
        assertEquals(0, alert.getMinTemperature());
    }

    @Test
    public void emptySearchPayloadUsesTheSearchedKeyword() {
        LocalAlert alert = AlertPayloads.decode(new StringPayload("switch 2"), AlertPayloads.KIND_PLAIN);

        assertEquals("switch 2", alert.getKeyword());
    }

    @Test
    public void cardPayloadCarriesTemperatureAndPriceFilters() {
        Parcelable payload = new CardPayload("hash", "iphone", 200, 50, 900);

        LocalAlert alert = AlertPayloads.decode(payload, AlertPayloads.KIND_CARD);

        assertEquals("iphone", alert.getKeyword());
        assertEquals(200, alert.getMinTemperature());
        assertEquals(Integer.valueOf(50), alert.getMinPrice());
        assertEquals(Integer.valueOf(900), alert.getMaxPrice());
    }

    @Test
    public void cardPayloadWithoutPricesLeavesThemUnset() {
        LocalAlert alert = AlertPayloads.decode(new CardPayload("hash", "iphone", 0, null, null),
                AlertPayloads.KIND_CARD);

        assertNull(alert.getMinPrice());
        assertNull(alert.getMaxPrice());
    }

    @Test
    public void blankKeywordIsRejected() {
        assertNull(AlertPayloads.decode(new StringPayload("   "), AlertPayloads.KIND_PLAIN));
    }

    @Test
    public void unknownKindAndMissingPayloadAreRejected() {
        assertNull(AlertPayloads.decode(new StringPayload("ps5"), 0));
        assertNull(AlertPayloads.decode(null, AlertPayloads.KIND_PLAIN));
    }

    private abstract static class FakePayload implements Parcelable {

        @Override
        public int describeContents() {
            return 0;
        }

    }

    private static final class StringPayload extends FakePayload {

        private final String value;

        StringPayload(String value) {
            this.value = value;
        }

        @Override
        public void writeToParcel(Parcel parcel, int flags) {
            parcel.writeString(this.value);
        }

    }

    private static final class CardPayload extends FakePayload {

        private final String hash;

        private final String keyword;

        private final int temperature;

        private final Integer minPrice;

        private final Integer maxPrice;

        CardPayload(String hash, String keyword, int temperature, Integer minPrice, Integer maxPrice) {
            this.hash = hash;
            this.keyword = keyword;
            this.temperature = temperature;
            this.minPrice = minPrice;
            this.maxPrice = maxPrice;
        }

        @Override
        public void writeToParcel(Parcel parcel, int flags) {
            parcel.writeString(this.hash);
            parcel.writeString(this.keyword);
            parcel.writeInt(this.temperature);
            writeOptional(parcel, this.minPrice);
            writeOptional(parcel, this.maxPrice);
        }

        private static void writeOptional(Parcel parcel, Integer value) {
            if (value == null) {
                parcel.writeInt(0);
            } else {
                parcel.writeInt(1);
                parcel.writeInt(value.intValue());
            }
        }

    }

}
