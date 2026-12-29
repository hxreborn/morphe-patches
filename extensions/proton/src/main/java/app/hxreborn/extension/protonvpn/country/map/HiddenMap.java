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

import java.util.Map;
import java.util.WeakHashMap;

import android.graphics.Canvas;
import android.view.View;

import app.hxreborn.extension.protonvpn.country.OwnCountry;
import app.hxreborn.extension.protonvpn.country.VpnCountry;
import app.hxreborn.extension.protonvpn.country.map.globe.VisibleArea;
import app.hxreborn.extension.protonvpn.country.map.world.MapColors;

@SuppressWarnings("unused")
public final class HiddenMap implements View.OnAttachStateChangeListener {

    private static final VisibleArea VISIBLE_AREA = new VisibleArea(0.434f, 140f, 325f);

    private static final Map<View, HiddenMap> MAPS = new WeakHashMap<>();

    private static MapColors colors;

    private MapAnimation animation;

    private HiddenMap() {

    }

    public static void setColors(int background, int country, int border, int highlight) {
        colors = new MapColors(background, country, border, highlight);
    }

    public static boolean draw(View view, Canvas canvas) {
        HiddenMap map = MAPS.get(view);
        if (map == null) {
            map = new HiddenMap();
            MAPS.put(view, map);
            view.addOnAttachStateChangeListener(map);
        }
        return map.drawStyle(view, canvas, MapStyle.current());
    }

    public static void redraw() {
        for (View view : MAPS.keySet()) {
            view.invalidate();
        }
    }

    private boolean drawStyle(View view, Canvas canvas, MapStyle style) {
        if (colors == null || style == MapStyle.STILL || !(OwnCountry.isHidden() || VpnCountry.isHidden())) {
            stop(view);
            return false;
        }
        if (this.animation == null || !this.animation.hasColors(colors)) {
            this.animation = new MapAnimation(view, colors, VISIBLE_AREA);
            view.setOnTouchListener(new MapTouch(view.getContext(), this.animation));
        }
        return this.animation.draw(canvas, style, StockMap.target(view), StockMap.state(view));
    }

    private void stop(View view) {
        if (this.animation != null) {
            this.animation = null;
            view.setOnTouchListener(null);
        }
    }

    @Override
    public void onViewAttachedToWindow(View view) {
    }

    @Override
    public void onViewDetachedFromWindow(View view) {
        stop(view);
    }

}
