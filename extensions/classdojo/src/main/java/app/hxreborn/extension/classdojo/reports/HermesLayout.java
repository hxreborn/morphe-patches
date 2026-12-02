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
package app.hxreborn.extension.classdojo.reports;

enum HermesLayout {

    VERSION_98(98, 30782, 30783), VERSION_99(99, 29823, 29824);

    final int version;

    final int nonPlusContentId;

    final int plusContentId;

    HermesLayout(int version, int nonPlusContentId, int plusContentId) {
        this.version = version;
        this.nonPlusContentId = nonPlusContentId;
        this.plusContentId = plusContentId;
    }

    static HermesLayout forVersion(int version) {
        for (HermesLayout layout : values()) {
            if (layout.version == version) {
                return layout;
            }
        }
        return null;
    }

}
