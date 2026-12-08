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
package app.hxreborn.extension.pepper.switches;

final class ComposeSwitchColors {

    static final long TRANSPARENT = 0L;

    private static final long COLOR_SPACE_MASK = 0x3FL;

    private static final float UNCHECKED_TRACK_ALPHA = 0.12f;

    private static final float OPAQUE = 1f;

    private ComposeSwitchColors() {
    }

    static long track(boolean checked, boolean switchEnabled, long stockTrack, long checkedThumb) {
        if (!switchEnabled) {
            return stockTrack;
        }
        return checked ? withAlpha(checkedThumb, OPAQUE) : withAlpha(stockTrack, UNCHECKED_TRACK_ALPHA);
    }

    static long thumb(boolean checked, boolean switchEnabled, long stockThumb, long uncheckedThumb,
            long uncheckedTrack) {
        if (!switchEnabled) {
            return stockThumb;
        }
        return checked ? uncheckedThumb : withAlpha(uncheckedTrack, OPAQUE);
    }

    static long outline(boolean checked, boolean switchEnabled, long uncheckedTrack, long disabledUncheckedThumb) {
        if (checked) {
            return TRANSPARENT;
        }
        return switchEnabled ? withAlpha(uncheckedTrack, OPAQUE) : disabledUncheckedThumb;
    }

    static long withAlpha(long color, float alpha) {
        if ((color & COLOR_SPACE_MASK) != 0) {
            return color;
        }
        long alphaByte = Math.round(alpha * 255f);
        return (color & 0x00FFFFFFFFFFFFFFL) | (alphaByte << 56);
    }

}
