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
package app.hxreborn.extension.viber.navigation;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;

import app.hxreborn.extension.shared.dimensions.Dimensions;
import app.hxreborn.extension.shared.glass.FloatingNavigationView;
import app.hxreborn.extension.shared.glass.GlassSetting;
import app.hxreborn.extension.shared.glass.LabelsSetting;
import app.hxreborn.extension.viber.PatchSettings;

@SuppressWarnings("unused")
public final class FloatingNavigationBar {

    private static final int OPAQUE_ALPHA = 255;

    private static final int BOTTOM_GAP_DP = 8;

    private static final Set<View> ATTACHED = Collections.newSetFromMap(new WeakHashMap<>());

    private static volatile Boolean enabledAtLaunch;

    private FloatingNavigationBar() {
    }

    private static int glassHomeLayoutId() {
        return 0;
    }

    static int glassItemLayoutId() {
        return 0;
    }

    private static int fabContainerId() {
        return 0;
    }

    private static int aiChatTabId() {
        return 0;
    }

    private static int gptChatTabId() {
        return 0;
    }

    public static boolean isEnabled() {
        Boolean enabled = enabledAtLaunch;
        if (enabled == null) {
            enabled = PatchSettings.floatingNavigationBar();
            enabledAtLaunch = enabled;
        }
        return enabled;
    }

    public static int homeLayout(int stockLayout) {
        return isEnabled() ? glassHomeLayoutId() : stockLayout;
    }

    public static int itemLayout(int stockLayout) {
        return isEnabled() ? glassItemLayoutId() : stockLayout;
    }

    public static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE);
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

    public static boolean measuresFreely(View bar) {
        return bar.getParent() instanceof FloatingNavigationView && isEnabled();
    }

    public static void setActive(View item, boolean active) {
        if (!isEnabled()) {
            return;
        }
        item.setSelected(active);
        if (active && item.getParent() instanceof View bar) {
            NavigationBarPreview.capture(bar);
        }
    }

    public static void attach(View bar) {
        if (!isEnabled() || !(bar.getParent() instanceof View glass) || !(glass.getParent() instanceof ViewGroup root)
                || !ATTACHED.add(bar)) {
            return;
        }
        enforceNavigationBarContrast(bar.getContext());
        final int gap = Dimensions.dp(bar.getContext(), BOTTOM_GAP_DP);
        root.setOnApplyWindowInsetsListener((view, insets) -> placeAboveSystemBars(view, glass, insets, gap));
        root.requestApplyInsets();
        root.getViewTreeObserver().addOnGlobalLayoutListener(new BottomSpace(glass, root, fabContainerId()));
        bar.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            markActionTabs(view);
            NavigationBarPreview.capture(view);
        });
    }

    private static void markActionTabs(View bar) {
        if (!(bar instanceof ViewGroup tabs)) {
            return;
        }
        for (int index = 0; index < tabs.getChildCount(); index++) {
            View tab = tabs.getChildAt(index);
            if (tab.getId() == aiChatTabId() || tab.getId() == gptChatTabId()) {
                FloatingNavigationView.markAction(tab, true);
            }
        }
    }

    @SuppressWarnings("deprecation")
    private static WindowInsets placeAboveSystemBars(View root, View glass, WindowInsets insets, int gap) {
        root.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), 0);
        if (glass.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins) {
            final int bottom = insets.getSystemWindowInsetBottom() + gap;
            if (margins.bottomMargin != bottom) {
                margins.bottomMargin = bottom;
                glass.setLayoutParams(margins);
            }
        }
        return insets.consumeSystemWindowInsets();
    }

    private static void enforceNavigationBarContrast(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return;
        }
        Context current = context;
        while (current instanceof ContextWrapper wrapper) {
            if (current instanceof Activity activity) {
                activity.getWindow().setNavigationBarContrastEnforced(true);
                return;
            }
            current = wrapper.getBaseContext();
        }
    }

}
