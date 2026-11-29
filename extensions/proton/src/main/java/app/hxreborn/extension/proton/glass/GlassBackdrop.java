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

import android.app.Activity;
import android.graphics.Canvas;
import android.os.Build;
import androidx.annotation.ChecksSdkIntAtLeast;
import androidx.annotation.RequiresApi;

@SuppressWarnings("unused")
public final class GlassBackdrop {

    private static final PageDraw PAGE = new PageDraw();

    private static GlassRenderer current;

    private static int pageColor = 0xff000000;

    private GlassBackdrop() {
    }

    @ChecksSdkIntAtLeast(api = Build.VERSION_CODES.S)
    public static boolean isSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }

    @RequiresApi(Build.VERSION_CODES.S)
    public static void start(Activity activity, int blurStrengthDp) {
        start(activity, new GlassRenderer(blurStrengthDp, false));
    }

    @RequiresApi(Build.VERSION_CODES.S)
    public static void startFrosted(Activity activity, int blurStrengthDp) {
        start(activity, new GlassRenderer(blurStrengthDp, true));
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private static void start(Activity activity, GlassRenderer renderer) {
        current = renderer;
        activity.registerActivityLifecycleCallbacks(renderer);
    }

    @ChecksSdkIntAtLeast(api = Build.VERSION_CODES.S)
    public static boolean isRunning() {
        return isSupported() && current != null;
    }

    @RequiresApi(Build.VERSION_CODES.S)
    static GlassRenderer renderer() {
        return current;
    }

    static void invalidate() {
        if (isRunning()) {
            current.invalidate();
        }
    }

    static void setRenderer(GlassRenderer renderer) {
        current = renderer;
    }

    static void releaseRenderer(GlassRenderer renderer) {
        if (current == renderer) {
            current = null;
        }
    }

    public static Object source(Object original) {
        return isRunning() ? appendModifiers(original, PAGE) : original;
    }

    public static Object draw(Object original, GlassDraw draw) {
        return appendModifiers(original, draw);
    }

    public static long pageColor(long color) {
        pageColor = (int) (color >>> Integer.SIZE);
        return color;
    }

    static int pageColor() {
        return pageColor;
    }

    static Canvas canvas(Object scope) {
        return null;
    }

    static Canvas replaceCanvas(Object scope, Canvas replacement) {
        return null;
    }

    static void drawContent(Object scope) {
    }

    static long size(Object scope) {
        return 0L;
    }

    static boolean isAttached(Object coordinates) {
        return false;
    }

    static long relativePosition(Object sourceCoordinates, Object targetCoordinates) {
        return 0L;
    }

    static Object coordinates(Object scope) {
        return null;
    }

    private static Object appendModifiers(Object original, Object drawCallback) {
        return original;
    }

}
