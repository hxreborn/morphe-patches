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

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

final class TableRows implements Iterable<TableRow> {

    private final List<String> columns;

    private final Map<String, Integer> positions = new HashMap<>();

    private final List<TableRow> rows = new ArrayList<>();

    TableRows(List<String> columns) {
        this.columns = Collections.unmodifiableList(new ArrayList<>(columns));
        for (int index = 0; index < columns.size(); index++) {
            this.positions.put(columns.get(index), index);
        }
    }

    void add(Object... row) {
        if (row.length != this.columns.size()) {
            throw new IllegalArgumentException("Row has " + row.length + " values, expected " + this.columns.size());
        }
        this.rows.add(new TableRow(this.positions, row));
    }

    void removeAll(String column, Collection<Long> values) {
        Iterator<TableRow> remaining = this.rows.iterator();
        while (remaining.hasNext()) {
            if (values.contains(remaining.next().number(column))) {
                remaining.remove();
            }
        }
    }

    List<String> columns() {
        return this.columns;
    }

    int size() {
        return this.rows.size();
    }

    @Override
    public Iterator<TableRow> iterator() {
        return this.rows.iterator();
    }

}
