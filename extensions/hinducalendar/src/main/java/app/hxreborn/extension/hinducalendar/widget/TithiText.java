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
package app.hxreborn.extension.hinducalendar.widget;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class TithiText {

    private static final String LOCAL_NAME_START = " (";

    private static final String NEXT_TITHI_MARK = "/";

    private final List<String> names;

    private final List<String> month;

    TithiText(String first, String second, String month) {
        if (second == null) {
            this.names = Collections.singletonList(withoutLocalName(first));
            this.month = Arrays.asList(withoutLocalName(month).split(" "));
        } else {
            this.names = Arrays.asList(withoutLocalName(first) + NEXT_TITHI_MARK, withoutLocalName(second));
            this.month = new ArrayList<>();
        }
    }

    List<String> names() {
        return this.names;
    }

    List<String> month() {
        return this.month;
    }

    private static String withoutLocalName(String name) {
        int localName = name.indexOf(LOCAL_NAME_START);
        return (localName != -1) ? name.substring(0, localName) : name;
    }

}
