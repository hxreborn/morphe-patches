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
package app.hxreborn.extension.kick.quality;

import java.util.ArrayList;
import java.util.List;

import android.content.Context;

import app.hxreborn.extension.kick.PatchSettings;

@SuppressWarnings("unused")
public final class VideoQuality {

    private static ChosenQuality chosenQuality;

    private VideoQuality() {
    }

    public static Object restoreSize(Context context, List<?> tracks, Object currentSize) {
        if (!isEnabled(context)) {
            return chosenQuality(context).isAutomatic() ? null : currentSize;
        }
        List<Integer> available = new ArrayList<>();
        for (Object track : tracks) {
            available.add(quality(trackSize(track)));
        }
        int restored = chosenQuality(context).restore(available);
        return (restored == ChosenQuality.AUTOMATIC) ? null : trackSize(tracks.get(available.indexOf(restored)));
    }

    public static void saveSize(Context context, Object size) {
        chosenQuality(context).save((size != null) ? quality(size) : ChosenQuality.AUTOMATIC, isEnabled(context));
    }

    private static boolean isEnabled(Context context) {
        return PatchSettings.isEnabled(context, PatchSettings.REMEMBER_VIDEO_QUALITY);
    }

    private static int quality(Object size) {
        return Math.min(width(size), height(size));
    }

    private static ChosenQuality chosenQuality(Context context) {
        if (chosenQuality == null) {
            chosenQuality = new ChosenQuality(PatchSettings.preferences(context));
        }
        return chosenQuality;
    }

    static Object trackSize(Object track) {
        return null;
    }

    static int width(Object size) {
        return 0;
    }

    static int height(Object size) {
        return 0;
    }

}
