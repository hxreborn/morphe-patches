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

import android.app.Application;

import app.hxreborn.extension.pepper.PatchSettings;

@SuppressWarnings("unused")
public final class MaterialSwitches {

    private static final float TRACK_WIDTH_DP = 52f;

    private static final float TRACK_HEIGHT_DP = 32f;

    private static final float THUMB_TRAVEL_DP = TRACK_WIDTH_DP - TRACK_HEIGHT_DP;

    private static final float CHECKED_THUMB_INSET_DP = 4f;

    private static final float UNCHECKED_THUMB_INSET_DP = 8f;

    private static final float TRACK_OUTLINE_DP = 2f;

    private static boolean enabled;

    private MaterialSwitches() {
    }

    public static void initialize(Application application) {
        enabled = PatchSettings.isEnabled(application, PatchSettings.MATERIAL3_SWITCHES);
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static int widgetLayout(int stockId) {
        return enabled ? materialWidgetLayout(stockId) : stockId;
    }

    public static float trackWidthDp(float stockDp) {
        return enabled ? TRACK_WIDTH_DP : stockDp;
    }

    public static float trackHeightDp(float stockDp) {
        return enabled ? TRACK_HEIGHT_DP : stockDp;
    }

    public static float thumbTravelDp(float stockDp) {
        return enabled ? THUMB_TRAVEL_DP : stockDp;
    }

    public static float thumbElevationDp(float stockDp) {
        return enabled ? 0f : stockDp;
    }

    public static float thumbInsetDp(boolean checked) {
        return checked ? CHECKED_THUMB_INSET_DP : UNCHECKED_THUMB_INSET_DP;
    }

    public static float trackOutlineDp() {
        return TRACK_OUTLINE_DP;
    }

    public static long trackColor(boolean checked, boolean switchEnabled, long stockTrack, long checkedThumb) {
        return enabled ? ComposeSwitchColors.track(checked, switchEnabled, stockTrack, checkedThumb) : stockTrack;
    }

    public static long thumbColor(boolean checked, boolean switchEnabled, long stockThumb, long uncheckedThumb,
            long uncheckedTrack) {
        return enabled ? ComposeSwitchColors.thumb(checked, switchEnabled, stockThumb, uncheckedThumb, uncheckedTrack)
                : stockThumb;
    }

    public static long outlineColor(boolean checked, boolean switchEnabled, long uncheckedTrack,
            long disabledUncheckedThumb) {
        return ComposeSwitchColors.outline(checked, switchEnabled, uncheckedTrack, disabledUncheckedThumb);
    }

    private static int materialWidgetLayout(int stockId) {
        return stockId;
    }

}
