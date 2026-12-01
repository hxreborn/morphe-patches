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
package app.hxreborn.extension.protonvpn.navigationbar;

import java.lang.ref.WeakReference;
import java.util.EnumSet;
import java.util.Set;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.View;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.shared.glass.GlassSetting;
import app.hxreborn.extension.shared.glass.LabelsSetting;

@SuppressWarnings("unused")
public final class FloatingNavigationBar {

    public static final String ENABLED_KEY = "floating_navigation_bar";

    private static final String LEGACY_BLUR_STRENGTH_KEY = "floating_navigation_bar_blur_strength";

    private static final String LOG_TAG = "hxProton";

    private static final int OPAQUE_ALPHA = 255;

    private static final float DEFAULT_PLACEHOLDER_HEIGHT_DP = 72f;

    private static volatile Boolean enabledAtLaunch;

    private static volatile boolean blurStrengthMigrated;

    private static volatile float placeholderHeightDp = DEFAULT_PLACEHOLDER_HEIGHT_DP;

    private static volatile int sourceId = View.NO_ID;

    private static volatile BottomTabs tabs = BottomTabs.DEFAULT;

    private static volatile Object[] targets;

    private static volatile WeakReference<NavigationOverlay> overlay = new WeakReference<>(null);

    private FloatingNavigationBar() {
    }

    static boolean isEnabledInSettings(Context context) {
        return preferences(context).getBoolean(ENABLED_KEY, true);
    }

    static void setEnabledInSettings(Context context, boolean enabled) {
        preferences(context).edit().putBoolean(ENABLED_KEY, enabled).apply();
    }

    public static boolean isEnabled() {
        Boolean enabled = enabledAtLaunch;
        if (enabled == null) {
            enabled = PatchSettings.isEnabled(ENABLED_KEY, true);
            enabledAtLaunch = enabled;
        }
        return enabled;
    }

    public static SharedPreferences preferences(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(PatchSettings.PREFERENCES_NAME,
                Context.MODE_PRIVATE);
        if (!blurStrengthMigrated) {
            migrateBlurStrength(preferences);
            blurStrengthMigrated = true;
        }
        return preferences;
    }

    static void migrateBlurStrength(SharedPreferences preferences) {
        if (preferences.contains(GlassSetting.BLUR_RADIUS.key()) || !preferences.contains(LEGACY_BLUR_STRENGTH_KEY)) {
            return;
        }
        try {
            int strength = Integer.parseInt(preferences.getString(LEGACY_BLUR_STRENGTH_KEY, ""));
            int radius = Math.max(0, Math.min(GlassSetting.BLUR_RADIUS.max(), strength));
            preferences.edit().putInt(GlassSetting.BLUR_RADIUS.key(), radius).apply();
        } catch (NumberFormatException | ClassCastException ex) {
            Log.w(LOG_TAG, "Legacy navigation blur strength is invalid, keeping the default", ex);
        }
    }

    public static int blurStrengthDp(Context context) {
        return GlassSetting.BLUR_RADIUS.read(context);
    }

    public static int tintAlpha(Context context) {
        return Math.round(GlassSetting.OPACITY.read(context) * OPAQUE_ALPHA / (float) GlassSetting.OPACITY.max());
    }

    public static int labelsMode(Context context) {
        return LabelsSetting.mode(context).ordinal();
    }

    public static int sourceId() {
        return sourceId;
    }

    public static int iconId() {
        return NavigationTabRow.ICON_ID;
    }

    public static int labelId() {
        return NavigationTabRow.LABEL_ID;
    }

    static void setSourceId(int id) {
        sourceId = id;
    }

    static BottomTabs tabs() {
        return tabs;
    }

    public static void attach(Activity activity) {
        enabledAtLaunch = isEnabledInSettings(activity);
        if (!enabledAtLaunch) {
            return;
        }
        NavigationOverlay attached = NavigationOverlay.attach(activity, tabs);
        if (attached != null) {
            overlay = new WeakReference<>(attached);
            placeholderHeightDp = attached.footprintDp();
        }
    }

    public static void showTabs(boolean showCountries, boolean showGateways, Object selected, Set<?> dots,
            Object navigate) {
        if (!isEnabled()) {
            return;
        }
        Set<VpnTab> dotTabs = EnumSet.noneOf(VpnTab.class);
        for (Object dot : dots) {
            VpnTab tab = tabOf(dot);
            if (tab != null) {
                dotTabs.add(tab);
            }
        }
        BottomTabs shown = BottomTabs.of(showCountries, showGateways, tabOf(selected), dotTabs);
        tabs = shown;
        NavigationOverlay current = overlay.get();
        if (current != null) {
            current.show(shown, navigate);
        }
    }

    public static Object placeholder(Object modifier, Object composer) {
        return isEnabled() ? placeholderModifier(modifier, composer, placeholderHeightDp) : modifier;
    }

    static void navigate(Object navigate, VpnTab tab) {
        invokeNavigate(navigate, hostTargets()[tab.ordinal()]);
    }

    private static VpnTab tabOf(Object target) {
        Object[] hostTargets = hostTargets();
        for (int index = 0; index < hostTargets.length; index++) {
            if (hostTargets[index] == target) {
                return VpnTab.values()[index];
            }
        }
        return null;
    }

    private static Object[] hostTargets() {
        Object[] cached = targets;
        if (cached == null) {
            cached = targets();
            targets = cached;
        }
        return cached;
    }

    private static Object[] targets() {
        return new Object[0];
    }

    private static void invokeNavigate(Object navigate, Object target) {
    }

    private static Object placeholderModifier(Object original, Object composer, float heightDp) {
        return original;
    }

}
