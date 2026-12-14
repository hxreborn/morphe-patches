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

import android.app.Application;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import app.hxreborn.extension.shared.dimensions.Dimensions;
import app.hxreborn.extension.shared.glass.ActionButtonGlass;
import app.hxreborn.extension.shared.glass.FloatingNavigationView;
import app.hxreborn.extension.shared.nightmode.NightMode;

final class ComposeButtonGlass implements ViewTreeObserver.OnPreDrawListener {

    static final int GAP_DP = 8;

    private static final long TRANSPARENT = 0L;

    private static final int BUTTON_SIZE_DP = 48;

    private static final int BUTTON_END_INSET_DP = 12;

    private static final int BUTTON_BOTTOM_INSET_DP = 8;

    private static final int SURFACE_END_INSET_DP = 2;

    private static final int GLYPH_SIZE_DP = 28;

    private static final long SEARCH_INTERVAL_MS = 100L;

    private static final int LIST_SEARCH = 0;

    private static final int FLOATING_SEARCH = 1;

    private static final float RAISED_Z = 1f;

    private static final float LOWERED_Z = 0f;

    private static Object glassState;

    private static Object insetsState;

    private static volatile boolean hostVisible = true;

    private final FloatingNavigationView bar;

    private final View menu;

    private final ActionButtonGlass glass;

    private final int buttonSize;

    private final int surfaceInset;

    private final int glyphSize;

    private final float density;

    private final int endInset;

    private final int bottomInset;

    private final int gap;

    private final int[] position = new int[2];

    private int slotLeft;

    private int slotTop;

    private int parentX;

    private int parentY;

    private View host;

    private View placeholder;

    private View list;

    private View floating;

    private Drawable glyph;

    private int glyphId;

    private int floatingGlyphId;

    private int lastAccent;

    private final long[] nextSearch = new long[2];

    private boolean active;

    private boolean footer;

    private ComposeButtonGlass(FloatingNavigationView bar, View menu, ActionButtonGlass glass) {
        this.bar = bar;
        this.menu = menu;
        this.glass = glass;
        Context context = bar.getContext();
        this.density = context.getResources().getDisplayMetrics().density;
        this.surfaceInset = Dimensions.dp(context, SURFACE_END_INSET_DP);
        this.glyphSize = Dimensions.dp(context, GLYPH_SIZE_DP);
        this.buttonSize = Dimensions.dp(context, BUTTON_SIZE_DP);
        this.endInset = Dimensions.dp(context, BUTTON_END_INSET_DP);
        this.bottomInset = Dimensions.dp(context, BUTTON_BOTTOM_INSET_DP);
        this.gap = Dimensions.dp(context, GAP_DP);
    }

    static ActionButtonGlass attach(FloatingNavigationView bar, View menu, Drawable tint) {
        Context context = bar.getContext();
        View source = bar.getRootView().findViewById(FloatingNavigationBar.blurSourceId());
        ActionButtonGlass glass = new ActionButtonGlass(context, source, tint,
                FloatingNavigationBar.blurStrengthDp(context), FloatingNavigationBar.tintAlpha(context));
        glass.setVisibility(View.GONE);
        glass.setClickable(false);
        glass.setFocusable(false);
        if (glassState == null) {
            glassState = FloatingNavigationBar.newSnapshotState(Boolean.FALSE);
            insetsState = FloatingNavigationBar.newSnapshotState(FooterInsets.NONE);
            ((Application) context.getApplicationContext())
                .registerActivityLifecycleCallbacks(new GlassFillVisibilityListener());
        }
        bar.getViewTreeObserver().addOnPreDrawListener(new ComposeButtonGlass(bar, menu, glass));
        return glass;
    }

    static long surfaceColor(long color) {
        return isGlassShown() ? TRANSPARENT : color;
    }

    static Object surfaceBorder(Object border) {
        return isGlassShown() ? null : border;
    }

    static float surfaceElevation(float elevation) {
        return isGlassShown() ? LOWERED_Z : elevation;
    }

    private static boolean isGlassShown() {
        Object state = glassState;
        return state != null && Boolean.TRUE.equals(FloatingNavigationBar.readSnapshotState(state));
    }

    static float footerEnd(int targetGlyphId, float stock) {
        FooterInsets insets = insets();
        return insets.owns(targetGlyphId) ? insets.endDp() : stock;
    }

    static float footerBottom(int targetGlyphId, float stock) {
        FooterInsets insets = insets();
        return insets.owns(targetGlyphId) ? insets.bottomDp() : stock;
    }

    static boolean hidesFooterIcon(int imageGlyphId) {
        return isGlassShown() && insets().owns(imageGlyphId);
    }

    private static FooterInsets insets() {
        Object state = insetsState;
        if (state == null) {
            return FooterInsets.NONE;
        }
        return (FloatingNavigationBar.readSnapshotState(state) instanceof FooterInsets insets) ? insets
                : FooterInsets.NONE;
    }

    private static void showInsets(FooterInsets insets) {
        if (insetsState != null && !insets.equals(insets())) {
            FloatingNavigationBar.writeSnapshotState(insetsState, insets);
        }
    }

    static void setHostVisible(boolean visible) {
        hostVisible = visible;
        showGlassFill(false);
    }

    private static void showGlassFill(boolean shown) {
        if (glassState != null && shown != isGlassShown()) {
            FloatingNavigationBar.writeSnapshotState(glassState, shown);
        }
    }

    @Override
    public boolean onPreDraw() {
        View host = host();
        if (host == null || !isCapsuleShown() || !(host.getParent() instanceof ViewGroup parent)) {
            release();
            return true;
        }
        if (host.getVisibility() == View.VISIBLE && host.getWidth() > 0) {
            if (this.footer) {
                release();
            }
            placeBesideHost(host, parent);
            return true;
        }
        View list = isPlaceholderShown() ? usableList() : null;
        View area = (list != null) ? list : usableFloatingArea();
        if (area == null) {
            release();
            return true;
        }
        if (this.active && !this.footer) {
            release();
        }
        int footerGlyphId = (list != null) ? FloatingNavigationBar.composeGlyphId() : this.floatingGlyphId;
        placeBesideFooter(host, parent, area, footerGlyphId);
        return true;
    }

    private void placeBesideHost(View host, ViewGroup parent) {
        int size = this.menu.getHeight();
        boolean rtl = host.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        setSideMargin(this.bar, size + this.gap, rtl);
        locateSlot(parent, rtl, size);
        int left = this.slotLeft;
        int top = this.slotTop;
        int slotCenter = left + size / 2;
        int hostEdge = this.buttonSize / 2 + this.endInset;
        setSideMargin(host, rtl ? slotCenter - hostEdge : parent.getWidth() - slotCenter - hostEdge, rtl);
        float buttonCenterY = host.getTop() + host.getHeight() - this.bottomInset - this.buttonSize / 2f;
        host.setTranslationY(top + size / 2f - buttonCenterY);
        host.setTranslationZ(FloatingNavigationBar.isActionViewExpanded(this.menu) ? LOWERED_Z : RAISED_Z);
        showGlass(parent, host, left, top, size);
        showGlassFill(hostVisible);
        this.active = true;
    }

    private void placeBesideFooter(View host, ViewGroup parent, View area, int footerGlyphId) {
        int size = this.menu.getHeight();
        boolean rtl = area.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        setSideMargin(this.bar, size + this.gap, rtl);
        locateSlot(parent, rtl, size);
        area.getLocationOnScreen(this.position);
        int areaLeft = this.position[0];
        int areaBottom = this.position[1] + area.getHeight();
        showInsets(FooterButtonLayout.insets(areaLeft, areaLeft + area.getWidth(), areaBottom,
                this.parentX + this.slotLeft + size / 2, this.parentY + this.slotTop + size / 2, rtl, this.buttonSize,
                this.surfaceInset, this.density, footerGlyphId));
        showGlass(parent, host, this.slotLeft, this.slotTop, size);
        this.glass.setGlyph(glyphDrawable(footerGlyphId), this.glyphSize, glyphColor());
        showGlassFill(hostVisible);
        this.active = true;
        this.footer = true;
    }

    private void locateSlot(ViewGroup parent, boolean rtl, int size) {
        parent.getLocationOnScreen(this.position);
        this.parentX = this.position[0];
        this.parentY = this.position[1];
        this.menu.getLocationOnScreen(this.position);
        this.slotLeft = (rtl ? this.position[0] - this.gap - size : this.position[0] + this.menu.getWidth() + this.gap)
                - this.parentX;
        this.slotTop = this.position[1] - this.parentY;
    }

    private Drawable glyphDrawable(int id) {
        if (this.glyphId != id) {
            Drawable drawable = this.bar.getContext().getDrawable(id);
            this.glyph = (drawable != null) ? drawable.mutate() : null;
            this.glyphId = id;
        }
        return this.glyph;
    }

    private int glyphColor() {
        int accent = this.bar.accentTabColor();
        if (accent != 0) {
            this.lastAccent = accent;
        }
        if (this.lastAccent != 0) {
            return this.lastAccent;
        }
        return NightMode.isActive(this.bar.getContext()) ? Color.WHITE : Color.BLACK;
    }

    private boolean isPlaceholderShown() {
        if (this.placeholder == null || !this.placeholder.isAttachedToWindow()) {
            this.placeholder = this.bar.getRootView().findViewById(FloatingNavigationBar.dabPlaceholderId());
        }
        return this.placeholder != null && this.placeholder.isShown();
    }

    private View usableList() {
        if (this.list == null || !isUsable(this.list)) {
            this.list = search(LIST_SEARCH, FloatingNavigationBar.conversationListId());
        }
        return (this.list != null && isUsable(this.list)) ? this.list : null;
    }

    private View usableFloatingArea() {
        if (this.floating == null || !isUsable(this.floating)) {
            this.floating = search(FLOATING_SEARCH, FloatingNavigationBar.floatingBarContentId());
        }
        if (this.floating == null || !isUsable(this.floating)) {
            return null;
        }
        this.floatingGlyphId = floatingGlyph(this.floating);
        return (this.floating.getParent() instanceof View area) ? area : null;
    }

    private View search(int kind, int id) {
        long now = SystemClock.uptimeMillis();
        if (now < this.nextSearch[kind]) {
            return null;
        }
        this.nextSearch[kind] = now + SEARCH_INTERVAL_MS;
        return findShown(this.bar.getRootView(), id, kind == FLOATING_SEARCH);
    }

    private static int floatingGlyph(View content) {
        if (!(content.getParent() instanceof View parent)) {
            return 0;
        }
        return FooterButtonLayout.floatingGlyph(parent.getId(), FloatingNavigationBar.calendarContentId(),
                FloatingNavigationBar.calendarGlyphId(), FloatingNavigationBar.contactsContentId(),
                FloatingNavigationBar.contactsGlyphId());
    }

    private static boolean isUsable(View view) {
        return view.isAttachedToWindow() && view.isShown() && view.getWidth() > 0 && view.getHeight() > 0;
    }

    private static View findShown(View view, int id, boolean floating) {
        if (view.getVisibility() != View.VISIBLE) {
            return null;
        }
        if (view.getId() == id && (!floating || floatingGlyph(view) != 0)) {
            return view;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findShown(group.getChildAt(i), id, floating);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private View host() {
        if (this.host == null || !this.host.isAttachedToWindow()) {
            this.host = this.bar.getRootView().findViewById(FloatingNavigationBar.dynamicBarId());
        }
        return this.host;
    }

    private boolean isCapsuleShown() {
        return this.bar.getVisibility() == View.VISIBLE && this.menu.getVisibility() == View.VISIBLE
                && this.menu.getHeight() > 0;
    }

    private void showGlass(ViewGroup parent, View host, int left, int top, int size) {
        if (this.glass.getParent() != parent) {
            if (this.glass.getParent() instanceof ViewGroup previous) {
                previous.removeView(this.glass);
            }
            parent.addView(this.glass, parent.indexOfChild(host), new ViewGroup.LayoutParams(size, size));
        }
        ViewGroup.LayoutParams params = this.glass.getLayoutParams();
        if (params.width != size || params.height != size) {
            params.width = size;
            params.height = size;
            this.glass.setLayoutParams(params);
        }
        this.glass.setX(left);
        this.glass.setY(top);
        this.glass.setVisibility(View.VISIBLE);
    }

    private static void setSideMargin(View view, int margin, boolean rtl) {
        if (!(view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins)) {
            return;
        }
        int start = rtl ? margin : 0;
        int end = rtl ? 0 : margin;
        if (margins.leftMargin != start || margins.rightMargin != end) {
            margins.leftMargin = start;
            margins.rightMargin = end;
            view.setLayoutParams(margins);
        }
    }

    private void release() {
        if (!this.active) {
            return;
        }
        this.active = false;
        showGlassFill(false);
        showInsets(FooterInsets.NONE);
        setSideMargin(this.bar, 0, false);
        this.glass.setVisibility(View.GONE);
        this.glass.setGlyph(null, 0, 0);
        boolean wasFooter = this.footer;
        this.footer = false;
        if (this.host != null && !wasFooter) {
            setSideMargin(this.host, 0, false);
            this.host.setTranslationY(0f);
            this.host.setTranslationZ(0f);
        }
    }

}
