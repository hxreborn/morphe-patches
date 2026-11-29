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
package app.hxreborn.extension.proton.glass;

enum SurfaceStyle {

    BLURRED_BAR, GLASS_BAR, FLOATING, FROSTED_FLOATING, PLAIN, FROSTED_PLAIN, TAB, SELECTED_TAB;

    boolean hasBackdrop() {
        switch (this) {
            case BLURRED_BAR:
            case GLASS_BAR:
            case FLOATING:
            case FROSTED_FLOATING:
                return true;
            default:
                return false;
        }
    }

    boolean hasShadow() {
        return this == FLOATING || this == FROSTED_FLOATING;
    }

    boolean hasHighlights() {
        return this != BLURRED_BAR;
    }

    boolean isFrosted() {
        switch (this) {
            case GLASS_BAR:
            case FROSTED_FLOATING:
            case FROSTED_PLAIN:
            case TAB:
                return true;
            default:
                return false;
        }
    }

    boolean hasPageFill() {
        return this == GLASS_BAR || this == FROSTED_FLOATING;
    }

    boolean hasLightTint() {
        return this == FROSTED_FLOATING || this == TAB;
    }

    boolean hasIndicator() {
        return this == BLURRED_BAR || this == GLASS_BAR;
    }

}
