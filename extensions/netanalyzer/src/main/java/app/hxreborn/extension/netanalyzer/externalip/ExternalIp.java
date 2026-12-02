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
package app.hxreborn.extension.netanalyzer.externalip;

import java.lang.reflect.Field;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

import app.hxreborn.extension.netanalyzer.reflect.FieldLayout;

public final class ExternalIp {

    private static final String[] LOCATION_TEXT_FIELDS = { "country_code", "country_name", "region", "city",
            "region_name", "time_zone", "as_num", "as_name" };

    private static final String[] LOCATION_COORDINATE_FIELDS = { "latitude", "longitude" };

    public final InetAddress address;

    public final String hostname;

    public final String countryCode;

    public final String countryName;

    public final String region;

    public final String city;

    public final String timeZone;

    public final String asNumber;

    public final String asName;

    public final Double latitude;

    public final Double longitude;

    private ExternalIp(InetAddress address, String hostname, List<Object> texts, List<Object> coordinates) {
        this.address = address;
        this.hostname = hostname;
        this.countryCode = text(texts, "country_code");
        this.countryName = text(texts, "country_name");
        this.region = text(texts, "region");
        this.city = text(texts, "city");
        this.timeZone = text(texts, "time_zone");
        this.asNumber = text(texts, "as_num");
        this.asName = text(texts, "as_name");
        this.latitude = coordinate(coordinates, "latitude");
        this.longitude = coordinate(coordinates, "longitude");
    }

    @SuppressWarnings("unused")
    static Object stateValue(Object stateHolder) {
        return null;
    }

    @SuppressWarnings("unused")
    public static Object flowValue(Object flowHolder) {
        return null;
    }

    public static ExternalIp read(Object stateHolder) throws ReflectiveOperationException {
        return fromState(stateValue(stateHolder));
    }

    public static ExternalIp readFlow(Object flowHolder) throws ReflectiveOperationException {
        return fromState(flowValue(flowHolder));
    }

    private static ExternalIp fromState(Object state) throws ReflectiveOperationException {
        if (state == null) {
            return null;
        }
        InetAddress address = null;
        String hostname = null;
        Object location = null;
        for (Field field : FieldLayout.instanceFieldsByName(state)) {
            final Object value = field.get(state);
            if (field.getType() == InetAddress.class) {
                address = (InetAddress) value;
            } else if (field.getType() == String.class) {
                hostname = (String) value;
            } else if (!field.getType().isPrimitive()) {
                location = value;
            }
        }
        return of(address, hostname, location);
    }

    public static ExternalIp of(InetAddress address, String hostname, Object location) throws IllegalAccessException {
        final List<Object> texts = new ArrayList<>();
        final List<Object> coordinates = new ArrayList<>();
        if (location != null) {
            for (Field field : FieldLayout.instanceFieldsByName(location)) {
                if (field.getType() == String.class) {
                    texts.add(field.get(location));
                } else if (field.getType() == double.class) {
                    coordinates.add(field.get(location));
                }
            }
        }
        return new ExternalIp(address, hostname, texts, coordinates);
    }

    private static String text(List<Object> values, String name) {
        final int index = indexOf(LOCATION_TEXT_FIELDS, name);
        return (index < values.size()) ? (String) values.get(index) : null;
    }

    private static Double coordinate(List<Object> values, String name) {
        final int index = indexOf(LOCATION_COORDINATE_FIELDS, name);
        return (index < values.size()) ? (Double) values.get(index) : null;
    }

    private static int indexOf(String[] names, String name) {
        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(name)) {
                return i;
            }
        }
        throw new IllegalArgumentException(name);
    }

}
