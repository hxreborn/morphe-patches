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
package app.hxreborn.extension.showly.backup;

import java.util.Map;

final class TableRow {

    private final Map<String, Integer> positions;

    private final Object[] values;

    TableRow(Map<String, Integer> positions, Object[] values) {
        this.positions = positions;
        this.values = values;
    }

    boolean has(String column) {
        return this.positions.containsKey(column);
    }

    Object value(String column) {
        Integer position = this.positions.get(column);
        return (position != null) ? this.values[position] : null;
    }

    Long number(String column) {
        return (Long) value(column);
    }

    String text(String column) {
        return (String) value(column);
    }

    boolean isSet(String column) {
        return Long.valueOf(1).equals(value(column));
    }

    void set(String column, Object value) {
        this.values[this.positions.get(column)] = value;
    }

    Object[] values() {
        return this.values;
    }

}
