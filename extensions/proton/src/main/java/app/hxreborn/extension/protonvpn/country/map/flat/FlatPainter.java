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
package app.hxreborn.extension.protonvpn.country.map.flat;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

import app.hxreborn.extension.protonvpn.country.map.world.CountryShape;
import app.hxreborn.extension.protonvpn.country.map.world.MapColors;
import app.hxreborn.extension.protonvpn.country.map.world.MapDetail;
import app.hxreborn.extension.protonvpn.country.map.world.MapMath;
import app.hxreborn.extension.protonvpn.country.map.world.MapTexture;
import app.hxreborn.extension.protonvpn.country.map.world.RobinsonProjection;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

public final class FlatPainter {

    private static final float BORDER_WIDTH = 1.4f;

    private final MapColors colors;

    private final FlatMesh mesh = new FlatMesh();

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private CountryShape outlinedCountry;

    private float outlinedLongitude;

    private Path countryOutline;

    public FlatPainter(MapColors colors) {
        this.colors = colors;
        this.paint.setStrokeJoin(Paint.Join.ROUND);
        this.paint.setStrokeWidth(BORDER_WIDTH);
    }

    public void draw(Canvas canvas, int width, FlatCamera camera, MapTexture world, MapDetail detail) {
        canvas.drawColor(this.colors.background);
        final float scale = width / camera.width;
        canvas.scale(scale, scale);
        canvas.translate(-camera.left, -camera.top);
        this.mesh.draw(canvas, world, camera.longitude, 1f);
        if (detail != null) {
            this.mesh.draw(canvas, detail.texture, camera.longitude, detail.opacityAtScale(scale));
        }
    }

    public void highlight(Canvas canvas, CountryShape country, float longitude, float opacity) {
        if (opacity <= 0f) {
            return;
        }
        final Path outline = outline(country, longitude);
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setColor(SettingsStyle.colorWithAlpha(this.colors.highlight, Math.round(255 * opacity)));
        canvas.drawPath(outline, this.paint);
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setColor(SettingsStyle.colorWithAlpha(this.colors.border, Math.round(255 * opacity)));
        canvas.drawPath(outline, this.paint);
    }

    private Path outline(CountryShape country, float longitude) {
        if (country != this.outlinedCountry || longitude != this.outlinedLongitude) {
            final float shift = MapMath.nearest(country.longitude, longitude) - country.longitude - longitude;
            this.countryOutline = new Path();
            for (float[] outline : country.outlines) {
                final float[] points = new float[outline.length];
                for (int index = 0; index < points.length; index += 2) {
                    final float latitude = outline[index + 1];
                    points[index] = RobinsonProjection.xOffset(outline[index] + shift, latitude);
                    points[index + 1] = RobinsonProjection.y(latitude);
                }
                MapTexture.addOutline(this.countryOutline, points);
            }
            this.outlinedCountry = country;
            this.outlinedLongitude = longitude;
        }
        return this.countryOutline;
    }

}
