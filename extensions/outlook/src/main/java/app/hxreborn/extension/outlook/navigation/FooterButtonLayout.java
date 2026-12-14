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
package app.hxreborn.extension.outlook.navigation;

final class FooterButtonLayout {

    private static final int NO_ID = 0;

    private static final int NO_GLYPH = 0;

    private FooterButtonLayout() {
    }

    static FooterInsets insets(int listLeft, int listRight, int listBottom, int slotCenterX, int slotCenterY,
            boolean rtl, int buttonSize, int surfaceInset, float density, int glyphId) {
        float fromEnd = rtl ? slotCenterX - listLeft : listRight - slotCenterX;
        float end = Math.max(0f, fromEnd - buttonSize / 2f - surfaceInset);
        float bottom = Math.max(0f, listBottom - slotCenterY - buttonSize / 2f);
        return FooterInsets.of(end / density, bottom / density, glyphId);
    }

    static int floatingGlyph(int parentId, int calendarContentId, int calendarGlyphId, int contactsContentId,
            int contactsGlyphId) {
        if (parentId == NO_ID) {
            return NO_GLYPH;
        }
        if (parentId == calendarContentId) {
            return calendarGlyphId;
        }
        return (parentId == contactsContentId) ? contactsGlyphId : NO_GLYPH;
    }

}
