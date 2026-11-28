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

import android.graphics.Canvas;
import app.morphe.extension.shared.Utils;

import app.hxreborn.extension.proton.PatchesTheme;

public final class SurfaceDraw extends GlassDraw {

    private final GlassAppearance appearance;

    private final GlassIndicator indicator;

    private final float density;

    private final SurfaceStyle style;

    private final float cornerRadiusDp;

    private final float alpha;

    private int tint;

    private SurfaceDraw(SurfaceStyle style, float cornerRadiusDp, float alpha, int tint) {
        this.density = Utils.getContext().getResources().getDisplayMetrics().density;
        this.appearance = !style.isFrosted() ? GlassAppearance.plain(this.density) : (style.hasLightTint()
                ? GlassAppearance.lightFrosted(this.density) : GlassAppearance.frosted(this.density));
        this.indicator = (style.hasIndicator() && GlassBackdrop.isSupported())
                ? GlassIndicator.obtain(this.density, this.appearance) : null;
        this.style = style;
        this.cornerRadiusDp = cornerRadiusDp;
        this.alpha = alpha;
        this.tint = tint;
    }

    public static SurfaceDraw bar(float cornerRadiusDp, boolean highlights) {
        return new SurfaceDraw(highlights ? SurfaceStyle.GLASS_BAR : SurfaceStyle.BLURRED_BAR, cornerRadiusDp, 1f, 0);
    }

    public static SurfaceDraw floating() {
        return new SurfaceDraw(SurfaceStyle.FLOATING, Float.NaN, 1f, 0);
    }

    public static SurfaceDraw frostedFloating() {
        return new SurfaceDraw(SurfaceStyle.FROSTED_FLOATING, Float.NaN, 1f, 0);
    }

    public static SurfaceDraw plain() {
        return new SurfaceDraw(SurfaceStyle.PLAIN, Float.NaN, 1f, 0);
    }

    public static SurfaceDraw frostedPlain() {
        return new SurfaceDraw(SurfaceStyle.FROSTED_PLAIN, Float.NaN, 1f, 0);
    }

    public static SurfaceDraw tab(int tint) {
        return new SurfaceDraw(SurfaceStyle.TAB, Float.NaN, 1f, tint);
    }

    public static SurfaceDraw selectedTab(int tint) {
        return new SurfaceDraw(SurfaceStyle.SELECTED_TAB, Float.NaN, 1f, tint);
    }

    public SurfaceDraw withAlpha(float alpha) {
        return new SurfaceDraw(this.style, this.cornerRadiusDp, alpha, this.tint);
    }

    public void setTint(int tint) {
        this.tint = tint;
    }

    @Override
    @SuppressWarnings("DataFlowIssue")
    public void accept(Object scope) {
        final long packedSize = GlassBackdrop.size(scope);
        final float width = Float.intBitsToFloat((int) (packedSize >>> Integer.SIZE));
        final float height = Float.intBitsToFloat((int) packedSize);
        if (this.alpha > 0f && width > 0f && height > 0f) {
            draw(GlassBackdrop.canvas(scope), scope, width, height);
        }
        GlassBackdrop.drawContent(scope);
    }

    private void draw(Canvas canvas, Object scope, float width, float height) {
        final float radius = Float.isNaN(this.cornerRadiusDp) ? height / 2f
                : Math.min(this.cornerRadiusDp * this.density, height / 2f);
        if (this.style == SurfaceStyle.SELECTED_TAB) {
            this.appearance.drawAccent(canvas, width, height, radius, this.tint, this.alpha);
            return;
        }
        if (this.style.hasShadow()) {
            this.appearance.drawShadow(canvas, width, height, radius, PatchesTheme.isDark(this.tint), this.alpha);
        }
        boolean blurred = false;
        if (this.style.hasBackdrop() && GlassBackdrop.isRunning()) {
            blurred = GlassBackdrop.renderer()
                .drawBackdrop(scope, canvas, width, height, this.appearance.outline(width, height, radius), this.alpha);
        }
        final boolean highlights = this.style.hasHighlights();
        final int fill = (blurred && highlights && this.style.hasPageFill())
                ? GlassAppearance.glassFill(GlassBackdrop.pageColor()) : this.tint;
        this.appearance.drawGlass(canvas, width, height, radius, fill, highlights, blurred || !this.style.hasBackdrop(),
                this.alpha);
        if (blurred && this.indicator != null && GlassBackdrop.isSupported()) {
            this.indicator.draw(canvas, width, height, radius, PatchesTheme.isDark(this.tint));
        }
    }

}
