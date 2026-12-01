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

import java.util.UUID;

import android.os.Parcel;
import android.os.Parcelable;

final class AlertPayloads {

    static final int KIND_PLAIN = 1;

    static final int KIND_CARD = 2;

    private AlertPayloads() {
    }

    static LocalAlert decode(Parcelable payload, int kind) {
        if (payload == null || (kind != KIND_PLAIN && kind != KIND_CARD)) {
            return null;
        }
        Parcel parcel = Parcel.obtain();
        try {
            payload.writeToParcel(parcel, 0);
            parcel.setDataPosition(0);
            if (kind == KIND_CARD) {
                return decodeCard(parcel);
            }
            return create(parcel.readString(), null, null, 0);
        } finally {
            parcel.recycle();
        }
    }

    private static LocalAlert decodeCard(Parcel parcel) {
        parcel.readString();
        String keyword = parcel.readString();
        int minTemperature = parcel.readInt();
        Integer minPrice = readOptionalInt(parcel);
        Integer maxPrice = readOptionalInt(parcel);
        return create(keyword, minPrice, maxPrice, minTemperature);
    }

    private static Integer readOptionalInt(Parcel parcel) {
        return (parcel.readInt() != 0) ? Integer.valueOf(parcel.readInt()) : null;
    }

    private static LocalAlert create(String keyword, Integer minPrice, Integer maxPrice, int minTemperature) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return null;
        }
        return new LocalAlert(UUID.randomUUID().toString(), keyword.trim(), minPrice, maxPrice,
                Math.max(minTemperature, 0));
    }

}
