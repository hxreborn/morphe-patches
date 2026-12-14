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
package app.hxreborn.extension.outlook.navigation;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.AbsListView;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import app.hxreborn.extension.outlook.settings.PatchSettings;
import app.hxreborn.extension.shared.glass.FloatingNavigationView;
import app.hxreborn.extension.shared.glass.GlassSetting;
import app.hxreborn.extension.shared.glass.LabelsSetting;

@SuppressWarnings("unused")
public final class FloatingNavigationBar {

    private static final int OPAQUE_ALPHA = 255;

    private static final int LABELS_HIDDEN = 1;

    private static volatile Boolean enabledAtLaunch;

    private FloatingNavigationBar() {
    }

    static int navigationBarId() {
        return 0;
    }

    static int mainViewId() {
        return 0;
    }

    static int appsTabId() {
        return 0;
    }

    static int actionViewId() {
        return 0;
    }

    static int sheetHostId() {
        return 0;
    }

    static int glassBarId() {
        return 0;
    }

    static int dynamicBarId() {
        return 0;
    }

    static int blurSourceId() {
        return 0;
    }

    static int conversationListId() {
        return 0;
    }

    static int floatingBarContentId() {
        return 0;
    }

    static int calendarContentId() {
        return 0;
    }

    static int contactsContentId() {
        return 0;
    }

    static int dabPlaceholderId() {
        return 0;
    }

    static int composeGlyphId() {
        return 0;
    }

    static int calendarGlyphId() {
        return 0;
    }

    static int contactsGlyphId() {
        return 0;
    }

    static int footerGlyphId(Object target) {
        return 0;
    }

    static int drawableImageId(Object image) {
        return 0;
    }

    static Object noImage() {
        return null;
    }

    static boolean isActionViewExpanded(View menu) {
        return false;
    }

    static void attachScrimBehavior(View bar, View menu) {
    }

    public static void menuElevation(View menu, float elevation) {
        SheetPanel.setElevation(menu, elevation);
    }

    public static boolean isInSheet(View menu, int x, int y) {
        return SheetPanel.contains(menu, x, y);
    }

    static Object newSnapshotState(Object value) {
        return null;
    }

    static Object readSnapshotState(Object state) {
        return null;
    }

    static void writeSnapshotState(Object state, Object value) {
    }

    private static int glassLayout(int stockLayout) {
        return stockLayout;
    }

    private static boolean isAndroidxScrollingContainer(View view) {
        return false;
    }

    public static boolean isEnabled() {
        Boolean enabled = enabledAtLaunch;
        if (enabled == null) {
            enabled = PatchSettings.floatingNavigationBar();
            enabledAtLaunch = enabled;
        }
        return enabled;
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

    public static SharedPreferences preferences(Context context) {
        return PatchSettings.preferences(context);
    }

    public static int centralLayout(int stockLayout) {
        return isEnabled() ? glassLayout(stockLayout) : stockLayout;
    }

    public static long dynamicBarColor(long color) {
        return ComposeButtonGlass.surfaceColor(color);
    }

    public static Object dynamicBarBorder(Object border) {
        return ComposeButtonGlass.surfaceBorder(border);
    }

    public static float dynamicBarElevation(float elevation) {
        return ComposeButtonGlass.surfaceElevation(elevation);
    }

    public static float footerPaddingEnd(Object target, float stock) {
        return ComposeButtonGlass.footerEnd(footerGlyphId(target), stock);
    }

    public static float footerPaddingBottom(Object target, float stock) {
        return ComposeButtonGlass.footerBottom(footerGlyphId(target), stock);
    }

    public static Object dabIcon(Object image) {
        return ComposeButtonGlass.hidesFooterIcon(drawableImageId(image)) ? noImage() : image;
    }

    public static void menuAttached(View menu) {
        if (!isBottomBar(menu)) {
            return;
        }
        NavigationPreview.remember(menu);
        if (menu.getParent() instanceof FloatingNavigationView bar) {
            GlassBar.prepare(menu, bar);
        }
    }

    public static int labelVisibility(Object menu, int stockVisibility) {
        if (!isEnabled() || !(menu instanceof View view) || !isBottomBar(view)
                || LabelsSetting.isShown(view.getContext())) {
            return stockVisibility;
        }
        return LABELS_HIDDEN;
    }

    public static View dependency(View dependency) {
        if (dependency instanceof FloatingNavigationView bar && bar.getChildCount() > 0) {
            return bar.getChildAt(0);
        }
        return dependency;
    }

    public static int rowWidth(View row) {
        int width = row.getWidth();
        if (!(row instanceof LinearLayout linear) || linear.getOrientation() != LinearLayout.HORIZONTAL
                || !(row.getParent() instanceof View menu)
                || !(menu.getParent() instanceof FloatingNavigationView bar)) {
            return width;
        }
        return Math.max(width, bar.getWidth());
    }

    public static int dependentOffset(View menu, int stockOffset) {
        if (stockOffset <= 0 || !(menu.getParent() instanceof FloatingNavigationView bar)) {
            return stockOffset;
        }
        return bar.getMeasuredHeight() + GlassBar.bottomMargin(bar);
    }

    public static int contentOffset(View content, int offset) {
        return ContentReserve.behindBar(content, offset);
    }

    static boolean isScrollingContainer(View view) {
        return view instanceof AbsListView || view instanceof ScrollView || isAndroidxScrollingContainer(view);
    }

    private static boolean isBottomBar(View view) {
        return view.getId() == navigationBarId() && view instanceof LinearLayout menu
                && menu.getOrientation() == LinearLayout.VERTICAL;
    }

    static boolean isGlassBarIn(View view) {
        return view.getRootView().findViewById(glassBarId()) != null;
    }

}
