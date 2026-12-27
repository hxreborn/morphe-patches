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

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

final class LibraryBackup {

    private final Map<LibraryTable, TableRows> tables;

    private final Map<String, Map<String, Object>> preferences;

    LibraryBackup(Map<LibraryTable, TableRows> tables, Map<String, Map<String, Object>> preferences) {
        this.tables = new EnumMap<>(tables);
        this.preferences = new LinkedHashMap<>(preferences);
    }

    Map<LibraryTable, TableRows> tables() {
        return this.tables;
    }

    TableRows rows(LibraryTable table) {
        return this.tables.get(table);
    }

    Map<String, Map<String, Object>> preferences() {
        return this.preferences;
    }

}
