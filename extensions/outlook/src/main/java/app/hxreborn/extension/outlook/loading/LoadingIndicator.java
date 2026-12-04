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
package app.hxreborn.extension.outlook.loading;

import java.lang.reflect.Proxy;

import app.hxreborn.extension.outlook.settings.PatchSettings;
import app.hxreborn.extension.shared.proxy.ProxyHandler;

@SuppressWarnings("unused")
public final class LoadingIndicator {

    private static final float FULL_TURN_DEGREES = 360f;

    private static final float CONTAINER_SIZE_DP = 48f;

    private static final int COLOR_DEFAULT_BIT = 0x2;

    private static final long COLOR_SPACE_MASK = 0x3FL;

    private static final long SRGB_COLOR_SPACE = 0L;

    private static final int ARGB_SHIFT = 32;

    private static Object factory;

    private static Object themedSpinnerUpdate;

    private LoadingIndicator() {
    }

    public static boolean isEnabled() {
        return PatchSettings.material3LoadingIndicator();
    }

    public static float containerSize(float stockSizeDp) {
        return isEnabled() ? CONTAINER_SIZE_DP : stockSizeDp;
    }

    public static synchronized Object factory(Class<?> functionType) {
        if (factory == null) {
            factory = function(functionType, new IndicatorFactory());
        }
        return factory;
    }

    public static Object update(Class<?> functionType, boolean indeterminate, float rotationDegrees) {
        return function(functionType, IndicatorUpdate.themed(indeterminate, rotationDegrees / FULL_TURN_DEGREES));
    }

    public static Object spinnerUpdate(Class<?> functionType, long composeColor, int defaults) {
        if (!hasExplicitColor(composeColor, defaults)) {
            return themedSpinnerUpdate(functionType);
        }
        return function(functionType, IndicatorUpdate.tinted(argb(composeColor)));
    }

    private static synchronized Object themedSpinnerUpdate(Class<?> functionType) {
        if (themedSpinnerUpdate == null) {
            themedSpinnerUpdate = update(functionType, true, 0f);
        }
        return themedSpinnerUpdate;
    }

    public static void showProgress(Object composer, float progress) {
        show(composer, false, progress * FULL_TURN_DEGREES);
    }

    static void show(Object composer, boolean indeterminate, float rotationDegrees) {
    }

    static void showSpinner(Object modifier, long composeColor, float sizeDp, Object composer, int defaults) {
    }

    static boolean hasExplicitColor(long composeColor, int defaults) {
        return (defaults & COLOR_DEFAULT_BIT) == 0 && (composeColor & COLOR_SPACE_MASK) == SRGB_COLOR_SPACE;
    }

    static int argb(long composeColor) {
        return (int) (composeColor >>> ARGB_SHIFT);
    }

    private static Object function(Class<?> functionType, ProxyHandler handler) {
        return Proxy.newProxyInstance(LoadingIndicator.class.getClassLoader(), new Class<?>[] { functionType },
                handler);
    }

}
