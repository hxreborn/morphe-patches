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

    private final float density;

    private final float cornerRadiusDp;

    private final boolean backdrop;

    private final boolean shadow;

    private final boolean highlights;

    private final float alpha;

    private int tint;

    private SurfaceDraw(float cornerRadiusDp, boolean backdrop, boolean shadow, boolean highlights, float alpha,
            int tint) {
        this.density = Utils.getContext().getResources().getDisplayMetrics().density;
        this.appearance = new GlassAppearance(this.density);
        this.cornerRadiusDp = cornerRadiusDp;
        this.backdrop = backdrop;
        this.shadow = shadow;
        this.highlights = highlights;
        this.alpha = alpha;
        this.tint = tint;
    }

    public static SurfaceDraw bar(float cornerRadiusDp, boolean highlights) {
        return new SurfaceDraw(cornerRadiusDp, true, false, highlights, 1f, 0);
    }

    public static SurfaceDraw floating() {
        return new SurfaceDraw(Float.NaN, true, true, true, 1f, 0);
    }

    public static SurfaceDraw plain() {
        return new SurfaceDraw(Float.NaN, false, false, true, 1f, 0);
    }

    public SurfaceDraw withAlpha(float alpha) {
        return new SurfaceDraw(this.cornerRadiusDp, this.backdrop, this.shadow, this.highlights, alpha, this.tint);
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
        if (this.shadow) {
            this.appearance.drawShadow(canvas, width, height, radius, PatchesTheme.isDark(this.tint), this.alpha);
        }
        boolean blurred = false;
        if (this.backdrop && GlassBackdrop.isRunning()) {
            blurred = GlassBackdrop.renderer()
                .drawBackdrop(scope, canvas, width, height, this.appearance.outline(width, height, radius), this.alpha);
        }
        this.appearance.drawGlass(canvas, width, height, radius, this.tint, this.highlights, blurred || !this.backdrop,
                this.alpha);
    }

}
