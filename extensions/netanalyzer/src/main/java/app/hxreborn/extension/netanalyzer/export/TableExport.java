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
package app.hxreborn.extension.netanalyzer.export;

import android.content.Context;

public abstract class TableExport implements ExportSource {

    protected abstract String[] header();

    protected abstract void writeRows(Context context, ExportTable table);

    @Override
    public String text(Context context) {
        return table(context, false, ExportConfiguration.DEFAULT_SEPARATOR);
    }

    protected String csv(Context context) {
        return table(context, true, ExportConfiguration.separator(context));
    }

    private String table(Context context, boolean csv, String separator) {
        final ExportTable table = new ExportTable(csv, separator, header());
        writeRows(context, table);
        return table.toString();
    }

}
