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
package app.hxreborn.extension.aliexpress.navigation;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;

import app.hxreborn.extension.aliexpress.PatchSettings;
import app.hxreborn.extension.shared.dimensions.Dimensions;
import app.hxreborn.extension.shared.glass.FloatingNavigationView;
import app.hxreborn.extension.shared.glass.GlassSetting;
import app.hxreborn.extension.shared.glass.LabelsSetting;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

@SuppressWarnings("unused")
public final class FloatingNavigationBar {

    private static final String CHOICE_LABEL_KEY = "hx_aliexpress_tab_choice";

    private static final String CHOICE_LABEL = "Choice";

    private static final int OPAQUE_ALPHA = 255;

    private static final int SIDE_MARGIN_DP = 24;

    private static final int BOTTOM_GAP_DP = 8;

    private static final int LABEL_VISIBILITY_LABELED = 1;

    private static final Set<View> SPACED_CONTENT = Collections.newSetFromMap(new WeakHashMap<>());

    private static volatile Boolean enabledAtLaunch;

    private FloatingNavigationBar() {
    }

    static boolean isHostList(View view) {
        return false;
    }

    private static int contentId() {
        return 0;
    }

    private static int navigationId() {
        return 0;
    }

    private static int choiceTabId() {
        return 0;
    }

    private static int tabOverlayId() {
        return 0;
    }

    private static int iconContainerId() {
        return 0;
    }

    private static int labelsGroupId() {
        return 0;
    }

    private static int badgeId() {
        return 0;
    }

    private static int choiceIconId() {
        return 0;
    }

    private static Menu menu(View bar) {
        return null;
    }

    public static boolean isEnabled() {
        Boolean enabled = enabledAtLaunch;
        if (enabled == null) {
            enabled = PatchSettings.floatingNavigationBar();
            enabledAtLaunch = enabled;
        }
        return enabled;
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

    public static void addNavigation(ViewGroup container, View bar) {
        if (!isEnabled()) {
            container.addView(bar);
            return;
        }
        final View systemButtonsBackground = addSystemButtonsBackground(container, bar.getBackground());
        final FloatingNavigationView glass = FloatingNavigationView.wrap(bar);
        glass.setTag(systemButtonsBackground);
        final Context context = container.getContext();
        final int side = Dimensions.dp(context, SIDE_MARGIN_DP);
        final FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        params.setMargins(side, 0, side, Dimensions.dp(context, BOTTOM_GAP_DP));
        container.addView(glass, params);
        bar.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            showChoiceTab(view, container);
            alignTabs(view);
            NavigationBarPreview.capture(view);
        });
    }

    public static int labelVisibilityMode(View bar, int mode) {
        return (isEnabled() && bar.getParent() instanceof FloatingNavigationView) ? LABEL_VISIBILITY_LABELED : mode;
    }

    public static int navigationInset(Activity activity, int inset) {
        if (!isEnabled()) {
            return inset;
        }
        enforceNavigationBarContrast(activity);
        final View bar = activity.findViewById(navigationId());
        if (bar != null && bar.getParent() instanceof FloatingNavigationView glass
                && glass.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins) {
            final int bottom = inset + Dimensions.dp(activity, BOTTOM_GAP_DP);
            if (margins.bottomMargin != bottom) {
                margins.bottomMargin = bottom;
                glass.setLayoutParams(margins);
            }
            reserveSpace(glass, activity.findViewById(contentId()));
            if (glass.getTag() instanceof View systemButtonsBackground) {
                resizeSystemButtonsBackground(systemButtonsBackground, systemButtonsHeight(glass, inset));
            }
        }
        return 0;
    }

    public static int contentBottomMargin(int margin) {
        return isEnabled() ? 0 : margin;
    }

    private static View addSystemButtonsBackground(ViewGroup container, Drawable barBackground) {
        final Drawable.ConstantState state = (barBackground != null) ? barBackground.getConstantState() : null;
        if (state == null) {
            return null;
        }
        final View background = new View(container.getContext());
        background.setBackground(state.newDrawable(container.getResources()));
        container.addView(background,
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, Gravity.BOTTOM));
        return background;
    }

    private static void resizeSystemButtonsBackground(View background, int height) {
        final ViewGroup.LayoutParams params = background.getLayoutParams();
        if (params.height != height) {
            params.height = height;
            background.setLayoutParams(params);
        }
    }

    private static int systemButtonsHeight(View view, int inset) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return inset;
        }
        final WindowInsets insets = view.getRootWindowInsets();
        return (insets != null && insets.getTappableElementInsets().bottom > 0) ? inset : 0;
    }

    private static void reserveSpace(View glass, View content) {
        if (content instanceof ViewGroup group && SPACED_CONTENT.add(group)) {
            group.getViewTreeObserver().addOnGlobalLayoutListener(new BottomSpace(glass, group));
        }
    }

    private static void showChoiceTab(View bar, View container) {
        final Menu menu = menu(bar);
        final MenuItem choice = (menu != null) ? menu.findItem(choiceTabId()) : null;
        if (choice != null) {
            if (TextUtils.isEmpty(choice.getTitle())) {
                choice.setTitle(MenuStrings.text(bar.getContext(), CHOICE_LABEL_KEY, CHOICE_LABEL));
            }
            if (choice.getIcon() == null) {
                choice.setIcon(choiceIconId());
            }
        }
        final View overlay = container.findViewById(tabOverlayId());
        if (overlay != null && overlay.getVisibility() != View.GONE) {
            overlay.setVisibility(View.GONE);
        }
    }

    private static void alignTabs(View bar) {
        if (!(bar instanceof ViewGroup root)) {
            return;
        }
        for (int index = 0; index < root.getChildCount(); index++) {
            if (root.getChildAt(index) instanceof ViewGroup row) {
                for (int tab = 0; tab < row.getChildCount(); tab++) {
                    if (row.getChildAt(tab) instanceof ViewGroup item && item.findViewById(iconContainerId()) != null) {
                        centerTab(item);
                        markTabBadges(item);
                    }
                }
            }
        }
    }

    private static void centerTab(ViewGroup item) {
        clearSideMargins(item.findViewById(iconContainerId()));
        clearSideMargins(item.findViewById(labelsGroupId()));
    }

    private static void clearSideMargins(View part) {
        if (part != null && part.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins
                && (margins.leftMargin != 0 || margins.rightMargin != 0)) {
            margins.leftMargin = 0;
            margins.rightMargin = 0;
            part.setLayoutParams(margins);
        }
    }

    private static void markTabBadges(ViewGroup item) {
        for (int index = 0; index < item.getChildCount(); index++) {
            final View part = item.getChildAt(index);
            final int id = part.getId();
            if (id != iconContainerId() && id != labelsGroupId()) {
                part.setId(badgeId());
            }
        }
    }

    private static void enforceNavigationBarContrast(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            activity.getWindow().setNavigationBarContrastEnforced(true);
        }
    }

}
