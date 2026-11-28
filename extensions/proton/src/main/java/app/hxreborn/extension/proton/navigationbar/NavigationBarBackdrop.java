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
package app.hxreborn.extension.proton.navigationbar;

import android.app.Activity;
import android.os.Build;
import android.util.Log;
import androidx.annotation.ChecksSdkIntAtLeast;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.proton.glass.GlassBackdrop;
import app.hxreborn.extension.proton.glass.SurfaceDraw;

@SuppressWarnings("unused")
public final class NavigationBarBackdrop {

    public static final String BLUR_STRENGTH_KEY = "floating_navigation_bar_blur_strength";

    public static final int DEFAULT_BLUR_STRENGTH_DP = 7;

    public static final int MAX_BLUR_STRENGTH_DP = 25;

    public static final int MIN_GLASS_BLUR_STRENGTH_DP = 1;

    public static final String GLASS_KEY = "floating_navigation_bar_glass";

    private static final String LEGACY_BLUR_KEY = "floating_navigation_bar_blur";

    private static final String LOG_TAG = "hxProton";

    private static final float CORNER_RADIUS_DP = 28f;

    private static SurfaceDraw bar;

    private NavigationBarBackdrop() {
    }

    @ChecksSdkIntAtLeast(api = Build.VERSION_CODES.S)
    public static boolean isSupported() {
        return GlassBackdrop.isSupported();
    }

    public static void watch(Activity activity) {
        if (!isSupported() || !FloatingNavigationBar.isEnabled()) {
            return;
        }
        final int strength = blurStrengthDp();
        if (strength > 0) {
            bar = SurfaceDraw.bar(CORNER_RADIUS_DP, PatchSettings.isEnabled(GLASS_KEY, false));
            GlassBackdrop.startFrosted(activity, strength);
        }
    }

    public static int blurStrengthDp() {
        final int fallback = PatchSettings.isEnabled(LEGACY_BLUR_KEY, false) ? DEFAULT_BLUR_STRENGTH_DP : 0;
        int strength;
        try {
            strength = Integer.parseInt(PatchSettings.getString(BLUR_STRENGTH_KEY, String.valueOf(fallback)));
        } catch (NumberFormatException ex) {
            Log.w(LOG_TAG, "Navigation blur strength is invalid, using default");
            strength = fallback;
        }
        strength = Math.max(0, Math.min(MAX_BLUR_STRENGTH_DP, strength));
        return (strength == 0 && PatchSettings.isEnabled(GLASS_KEY, false)) ? DEFAULT_BLUR_STRENGTH_DP : strength;
    }

    public static void setBlurStrengthDp(int strength) {
        final int minimum = PatchSettings.isEnabled(GLASS_KEY, false) ? MIN_GLASS_BLUR_STRENGTH_DP : 0;
        PatchSettings.setString(BLUR_STRENGTH_KEY,
                String.valueOf(Math.max(minimum, Math.min(MAX_BLUR_STRENGTH_DP, strength))));
    }

    static boolean drawsIndicator() {
        return bar != null && GlassBackdrop.isSupported();
    }

    public static Object bar(Object original) {
        return (bar != null && GlassBackdrop.isRunning()) ? GlassBackdrop.draw(original, bar) : original;
    }

    static long background(long color) {
        if (bar == null || !GlassBackdrop.isRunning()) {
            return color;
        }
        bar.setTint((int) (color >>> Integer.SIZE));
        return 0L;
    }

}
