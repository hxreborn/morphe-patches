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
package app.hxreborn.extension.shared.patchesmenu.storage;

public final class SavedDataLabels {

    private static final String EXPORT_ICON = "export";

    private static final String IMPORT_ICON = "import";

    private static final String CLEAR_ICON = "clear";

    final String title;

    final String note;

    private final String iconPrefix;

    public SavedDataLabels(String title, String note, String iconPrefix) {
        this.title = title;
        this.note = note;
        this.iconPrefix = iconPrefix;
    }

    String exportIcon() {
        return this.iconPrefix + EXPORT_ICON;
    }

    String importIcon() {
        return this.iconPrefix + IMPORT_ICON;
    }

    String clearIcon() {
        return this.iconPrefix + CLEAR_ICON;
    }

}
