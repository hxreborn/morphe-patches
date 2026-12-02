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
package app.hxreborn.extension.protonpass.navigationbar;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import android.animation.ValueAnimator;
import android.content.res.Resources;
import android.view.animation.PathInterpolator;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.shared.proxy.ProxyHandler;

@SuppressWarnings({ "unused", "KotlinInternalInJava" })
public final class NavigationBarAutoHide {

    public static final String KEY = "auto_hide_navigation_bar";

    private static final long SHOW_DURATION_MS = 225;

    private static final long HIDE_DURATION_MS = 175;

    private static final float BOTTOM_NAVIGATION_HEIGHT_DP = 56f;

    private static float hiddenDpValue;

    private static float barHeightDp;

    private static ValueAnimator settle;

    private static float settleTarget;

    private static Boolean enabled;

    private static Object scrollConnection;

    private static boolean awaitingScrolledList;

    private static WeakReference<Object> scrolledList = new WeakReference<>(null);

    private NavigationBarAutoHide() {

    }

    public static boolean isPatched() {
        return false;
    }

    public static boolean isEnabled() {
        if (enabled == null) {
            enabled = isPatched() && PatchSettings.isEnabled(KEY, true);
        }
        return enabled;
    }

    public static void setEnabled(boolean enabled) {
        PatchSettings.setEnabled(KEY, enabled);
        NavigationBarAutoHide.enabled = null;
        moveTo(0f);
    }

    public static synchronized Object scrollConnection(Class<?> connectionType) {
        if (scrollConnection == null) {
            scrollConnection = Proxy.newProxyInstance(NavigationBarAutoHide.class.getClassLoader(),
                    new Class<?>[] { connectionType }, new ScrollHandler());
        }
        return scrollConnection;
    }

    public static float contentBottomPadding(float paddingDp) {
        final boolean barReturned = paddingDp > 0f && barHeightDp <= 0f;
        barHeightDp = paddingDp;
        if (!isEnabled()) {
            return paddingDp;
        }
        if (barReturned) {
            moveTo(0f);
        }
        return paddingDp - Math.min(floatValue(HiddenOffset.hiddenDp), paddingDp);
    }

    public static Object contentModifier(Object padded, Object sizeAnimated) {
        return (isEnabled() && floatValue(HiddenOffset.hiddenDp) > 0f) ? padded : sizeAnimated;
    }

    public static float barOffsetDp() {
        return (isEnabled()) ? floatValue(HiddenOffset.hiddenDp) : 0f;
    }

    public static float hiddenFraction() {
        return (isEnabled() && barHeightDp > 0f) ? Math.min(hiddenDpValue / barHeightDp, 1f) : 0f;
    }

    public static float snackbarOffsetDp() {
        return (barHeightDp > 0f) ? Math.min(barOffsetDp(), BOTTOM_NAVIGATION_HEIGHT_DP) : 0f;
    }

    public static void onListMeasured(Object list) {
        if (awaitingScrolledList && isScrollInProgress(list)) {
            awaitingScrolledList = false;
            scrolledList = new WeakReference<>(list);
        }
        if (hiddenDpValue > 0f && scrolledList.get() == list && !canScrollBackward(list)) {
            animateTo(0f);
        }
    }

    static void onScroll(long consumedOffset, long availableOffset) {
        if (!isEnabled() || barHeightDp <= 0f) {
            return;
        }
        if (offsetY(availableOffset) > 0f) {
            animateTo(0f);
            return;
        }
        final float consumedY = offsetY(consumedOffset);
        if (consumedY != 0f) {
            awaitingScrolledList = true;
        }
        final float density = Resources.getSystem().getDisplayMetrics().density;
        moveTo(hiddenDpValue - consumedY / density);
    }

    static float offsetY(long packedOffset) {
        return Float.intBitsToFloat((int) (packedOffset & 0xFFFFFFFFL));
    }

    static void onScrollEnd() {
        if (!isEnabled() || barHeightDp <= 0f || (settle != null && settle.isRunning())) {
            return;
        }
        if (hiddenDpValue > 0f && hiddenDpValue < barHeightDp) {
            animateTo((hiddenDpValue * 2 >= barHeightDp) ? barHeightDp : 0f);
        }
    }

    static Class<?> velocityType() {
        return null;
    }

    static Object newFloatState() {
        return null;
    }

    static float floatValue(Object state) {
        return 0f;
    }

    static void setFloatValue(Object state, float value) {
    }

    static boolean isScrollInProgress(Object list) {
        return false;
    }

    static boolean canScrollBackward(Object list) {
        return true;
    }

    private static void moveTo(float hidden) {
        if (settle != null) {
            settle.cancel();
        }
        setHiddenDp(Math.max(0f, Math.min(hidden, barHeightDp)));
    }

    private static void setHiddenDp(float hidden) {
        hiddenDpValue = hidden;
        setFloatValue(HiddenOffset.hiddenDp, hidden);
    }

    private static void animateTo(float target) {
        final float from = hiddenDpValue;
        final boolean settling = settle != null && settle.isRunning();
        if ((settling) ? settleTarget == target : from == target) {
            return;
        }
        if (settling) {
            settle.cancel();
        }
        final boolean showing = target < from;
        settleTarget = target;
        settle = ValueAnimator.ofFloat(from, target);
        settle.setDuration((showing) ? SHOW_DURATION_MS : HIDE_DURATION_MS);
        settle.setInterpolator(
                (showing) ? new PathInterpolator(0f, 0f, 0.2f, 1f) : new PathInterpolator(0.4f, 0f, 1f, 1f));
        settle.addUpdateListener((animator) -> setHiddenDp((float) animator.getAnimatedValue()));
        settle.start();
    }

    private static final class HiddenOffset {

        private static final Object hiddenDp = newFloatState();

    }

    private static final class ScrollHandler extends ProxyHandler {

        private static final long NO_SCROLL = 0L;

        private static final int POST_SCROLL_PARAMETERS = 3;

        private static final int POST_FLING_PARAMETERS = 3;

        private Object noVelocity;

        @Override
        protected Object handle(Method method, Object[] args) {
            final Class<?>[] parameters = method.getParameterTypes();
            boolean scroll = false;
            for (Class<?> parameter : parameters) {
                scroll |= parameter == int.class;
            }
            if (scroll && parameters.length == POST_SCROLL_PARAMETERS) {
                final long consumed = (long) ((parameters[0] == long.class) ? args[0] : args[1]);
                final long available = (long) ((parameters[0] == long.class) ? args[1] : args[2]);
                onScroll(consumed, available);
                return NO_SCROLL;
            }
            if (scroll) {
                return NO_SCROLL;
            }
            if (parameters.length == POST_FLING_PARAMETERS) {
                onScrollEnd();
            }
            return noVelocity();
        }

        @SuppressWarnings("JavaReflectionMemberAccess")
        private Object noVelocity() {
            if (this.noVelocity == null) {
                try {
                    final Constructor<?> constructor = velocityType().getDeclaredConstructor(long.class);
                    constructor.setAccessible(true);
                    this.noVelocity = constructor.newInstance(NO_SCROLL);
                } catch (ReflectiveOperationException ex) {
                    throw new IllegalStateException(ex);
                }
            }
            return this.noVelocity;
        }

    }

}
