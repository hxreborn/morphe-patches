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
package app.hxreborn.extension.deepseek.wallpaper;

import android.app.Activity;
import android.graphics.Bitmap;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class ChatWallpaper {

    static final int VISIBILITY_MIN = 10;

    static final int VISIBILITY_MAX = 100;

    static final int VISIBILITY_DEFAULT = 30;

    private static final long CLEAR_ALPHA_MASK = 0x00FFFFFFFFFFFFFFL;

    private static final long COLOR_SPACE_MASK = 0x3FL;

    private static final int ALPHA_SHIFT = 56;

    private static final int ARGB_SHIFT = 32;

    private static final int OPAQUE_ALPHA = 255;

    private static final int OPAQUE_MASK = 0xFF000000;

    private static final int RGB_MASK = 0x00FFFFFF;

    private static volatile boolean active;

    private static volatile int baseColor;

    private ChatWallpaper() {
    }

    public static long pageBackground(long color) {
        if (!active || !isSrgb(color)) {
            return color;
        }
        baseColor = opaqueBase(color);
        return withAlpha(color, alphaForVisibility(visibility()));
    }

    public static long transparentBackground(long color) {
        return (active && isSrgb(color)) ? withAlpha(color, 0) : color;
    }

    public static float drawerDimAlpha(float alpha) {
        return active ? 0f : alpha;
    }

    public static void install(Activity activity) {
        active = false;
        if (!PatchSettings.chatWallpaper() || PatchSettings.text(PatchSettings.CHAT_WALLPAPER_PICTURE).isEmpty()) {
            return;
        }
        if (layer(activity) != null) {
            active = true;
            return;
        }
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null) {
            return;
        }
        DisplayMetrics screen = activity.getResources().getDisplayMetrics();
        Bitmap picture = WallpaperStore.load(activity, Math.max(screen.widthPixels, screen.heightPixels));
        if (picture == null) {
            return;
        }
        WallpaperFit fit = WallpaperFit.fromIndex(PatchSettings.integer(PatchSettings.CHAT_WALLPAPER_FIT, 0));
        content.addView(new WallpaperLayer(activity, picture, fit), 0,
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        active = true;
    }

    static View layer(Activity activity) {
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null) {
            return null;
        }
        for (int index = 0; index < content.getChildCount(); index++) {
            View child = content.getChildAt(index);
            if (child instanceof WallpaperLayer) {
                return child;
            }
        }
        return null;
    }

    static int baseColor() {
        return baseColor;
    }

    static int visibility() {
        int saved = PatchSettings.integer(PatchSettings.CHAT_WALLPAPER_VISIBILITY, VISIBILITY_DEFAULT);
        return Math.max(VISIBILITY_MIN, Math.min(VISIBILITY_MAX, saved));
    }

    static int alphaForVisibility(int visibility) {
        int clamped = Math.max(VISIBILITY_MIN, Math.min(VISIBILITY_MAX, visibility));
        return Math.round(OPAQUE_ALPHA * (VISIBILITY_MAX - clamped) / (float) VISIBILITY_MAX);
    }

    static int pageTint(int baseColor, int visibility) {
        long tinted = withAlpha((long) baseColor << ARGB_SHIFT, alphaForVisibility(visibility));
        return (int) (tinted >>> ARGB_SHIFT);
    }

    static long withAlpha(long color, int alpha) {
        return (color & CLEAR_ALPHA_MASK) | ((long) alpha << ALPHA_SHIFT);
    }

    static boolean isSrgb(long color) {
        return (color & COLOR_SPACE_MASK) == 0L;
    }

    static int opaqueBase(long color) {
        return OPAQUE_MASK | ((int) (color >>> ARGB_SHIFT) & RGB_MASK);
    }

}
