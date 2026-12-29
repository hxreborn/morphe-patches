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
package app.hxreborn.extension.protonvpn.country.map;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.view.View;

import app.hxreborn.extension.protonvpn.country.map.globe.VisibleArea;
import app.hxreborn.extension.protonvpn.country.map.world.MapColors;

final class MapPreview extends View {

    private static final VisibleArea WHOLE_VIEW = new VisibleArea(0.5f, 0f, 0f);

    private final MapAnimation animation;

    private final float cornerRadius;

    private final Path clip = new Path();

    private MapStyle style;

    MapPreview(Context context, MapColors colors, MapStyle style, float cornerRadius) {
        super(context);
        this.style = style;
        this.cornerRadius = cornerRadius;
        this.animation = new MapAnimation(this, colors, WHOLE_VIEW);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void show(MapStyle selected) {
        this.style = selected;
        invalidate();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        this.clip.reset();
        this.clip.addRoundRect(0f, 0f, width, height, this.cornerRadius, this.cornerRadius, Path.Direction.CW);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.clipPath(this.clip);
        this.animation.draw(canvas, this.style, null, null);
    }

}
