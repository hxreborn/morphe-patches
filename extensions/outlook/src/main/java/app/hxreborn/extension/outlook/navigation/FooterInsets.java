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

final class FooterInsets {

    private static final int NO_GLYPH = 0;

    static final FooterInsets NONE = new FooterInsets(0f, 0f, NO_GLYPH);

    private final float endDp;

    private final float bottomDp;

    private final int glyphId;

    private FooterInsets(float endDp, float bottomDp, int glyphId) {
        this.endDp = endDp;
        this.bottomDp = bottomDp;
        this.glyphId = glyphId;
    }

    static FooterInsets of(float endDp, float bottomDp, int glyphId) {
        return new FooterInsets(endDp, bottomDp, glyphId);
    }

    float endDp() {
        return this.endDp;
    }

    float bottomDp() {
        return this.bottomDp;
    }

    boolean owns(int otherGlyphId) {
        return otherGlyphId != NO_GLYPH && this.glyphId == otherGlyphId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof FooterInsets insets)) {
            return false;
        }
        return this.glyphId == insets.glyphId && Float.compare(this.endDp, insets.endDp) == 0
                && Float.compare(this.bottomDp, insets.bottomDp) == 0;
    }

    @Override
    public int hashCode() {
        return 31 * (31 * Float.floatToIntBits(this.endDp) + Float.floatToIntBits(this.bottomDp)) + this.glyphId;
    }

}
