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
package app.hxreborn.extension.protonvpn.country.map.globe;

import java.util.List;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;

import app.hxreborn.extension.protonvpn.country.map.world.MapColors;
import app.hxreborn.extension.protonvpn.country.map.world.MapDetail;
import app.hxreborn.extension.protonvpn.country.map.world.MapMath;
import app.hxreborn.extension.protonvpn.country.map.world.MapTexture;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

public final class GlobePainter {

    private static final float GLOW_RADIUS = 1.18f;

    private static final float GLOW_OPACITY = 0.38f;

    private static final float FAST_GLOW_OPACITY = 0.75f;

    private static final float RIM_WIDTH = 0.006f;

    private static final int DARK_BRIGHTNESS = 128;

    private static final double RING_REACH = Math.toRadians(130);

    private static final double SECOND_RING_DELAY = 0.16;

    private static final int RING_POINTS = 72;

    private static final float RING_WIDTH = 0.022f;

    private final MapColors colors;

    private final GlobeMesh mesh = new GlobeMesh();

    private final Starfield stars = new Starfield();

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path path = new Path();

    private final float[] coordinates = new float[2];

    private final float[] position = new float[2];

    private final Shader ocean;

    private final Shader shade;

    private Shader glow;

    private int glowColor;

    public GlobePainter(MapColors colors) {
        this.colors = colors;
        this.ocean = new RadialGradient(-0.35f, -0.4f, 1.5f,
                SettingsStyle.blend(colors.background, colors.country, 0.55f),
                SettingsStyle.blend(colors.background, colors.country, 0.12f), Shader.TileMode.CLAMP);
        final int clear = SettingsStyle.colorWithAlpha(colors.background, 0);
        this.shade = new RadialGradient(-0.3f, -0.35f, 1.45f, new int[] { clear, clear, colors.background },
                new float[] { 0f, 0.5f, 1f }, Shader.TileMode.CLAMP);
    }

    public void draw(Canvas canvas, int width, int height, float density, GlobePose pose, MapTexture world,
            MapDetail detail, int tint, float excitement, List<Ping> pings, long now) {
        final float roundness = 1f - pose.flatness;
        canvas.drawColor(this.colors.background);
        if (roundness > 0f && Color.green(this.colors.background) < DARK_BRIGHTNESS) {
            this.stars.draw(canvas, width, height, density, pose, roundness, now);
        }
        canvas.translate(pose.centerX, pose.centerY);
        canvas.scale(pose.radius, pose.radius);
        this.paint.setStyle(Paint.Style.FILL);
        fillCircle(canvas, glow(tint), GLOW_RADIUS,
                roundness * MapMath.mix(GLOW_OPACITY, FAST_GLOW_OPACITY, excitement));
        fillCircle(canvas, this.ocean, 1f, roundness);

        this.mesh.shape(pose);
        this.mesh.draw(canvas, world, pose.longitude, 1f);
        if (detail != null) {
            this.mesh.draw(canvas, detail.texture, pose.longitude, detail.opacityAtRadius(pose.radius));
        }
        for (Ping ping : pings) {
            drawPingedCountry(canvas, pose, ping, roundness * (1f - MapMath.smooth(ping.progress(now))));
        }

        this.paint.setStyle(Paint.Style.FILL);
        fillCircle(canvas, this.shade, 1f, roundness);
        this.paint.setShader(null);
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(RIM_WIDTH);
        this.paint.setColor(SettingsStyle.colorWithAlpha(SettingsStyle.blend(this.colors.border, tint, 0.35f),
                Math.round(255 * roundness)));
        canvas.drawCircle(0f, 0f, 1f, this.paint);
        for (Ping ping : pings) {
            drawRing(canvas, pose, ping, ping.progress(now), roundness);
            drawRing(canvas, pose, ping, ping.progress(now) - SECOND_RING_DELAY, roundness);
        }
    }

    private Shader glow(int tint) {
        final int color = SettingsStyle.blend(this.colors.border, tint, 0.6f);
        if (this.glow == null || color != this.glowColor) {
            this.glowColor = color;
            this.glow = new RadialGradient(0f, 0f, GLOW_RADIUS,
                    new int[] { color, color, SettingsStyle.colorWithAlpha(color, 0) },
                    new float[] { 0f, 1f / GLOW_RADIUS, 1f }, Shader.TileMode.CLAMP);
        }
        return this.glow;
    }

    private void fillCircle(Canvas canvas, Shader shader, float radius, float opacity) {
        if (opacity > 0f) {
            this.paint.setShader(shader);
            this.paint.setColor(Color.BLACK);
            this.paint.setAlpha(Math.round(255 * opacity));
            canvas.drawCircle(0f, 0f, radius, this.paint);
        }
    }

    private void drawPingedCountry(Canvas canvas, GlobePose pose, Ping ping, float opacity) {
        if (ping.country == null || opacity <= 0f) {
            return;
        }
        this.path.rewind();
        for (float[] outline : ping.country.outlines) {
            boolean visible = false;
            final float[] points = new float[outline.length];
            for (int index = 0; index < outline.length; index += 2) {
                final float depth = pose.place(outline[index], outline[index + 1], this.position);
                final float reach = (depth < 0f) ? (float) Math.hypot(this.position[0], this.position[1]) : 1f;
                visible |= depth >= 0f;
                points[index] = this.position[0] / reach;
                points[index + 1] = this.position[1] / reach;
            }
            if (visible) {
                MapTexture.addOutline(this.path, points);
            }
        }
        this.paint.setShader(null);
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setColor(SettingsStyle.colorWithAlpha(ping.color, Math.round(200 * opacity)));
        canvas.drawPath(this.path, this.paint);
    }

    private void drawRing(Canvas canvas, GlobePose pose, Ping ping, double progress, float opacity) {
        if (progress <= 0 || progress >= 1 || opacity <= 0f) {
            return;
        }
        final double distance = RING_REACH * (1 - (1 - progress) * (1 - progress));
        this.path.rewind();
        boolean drawing = false;
        for (int point = 0; point <= RING_POINTS; point++) {
            ping.placeRing(distance, 2 * Math.PI * point / RING_POINTS, this.coordinates);
            if (pose.place(this.coordinates[0], this.coordinates[1], this.position) < 0f) {
                drawing = false;
            } else if (drawing) {
                this.path.lineTo(this.position[0], this.position[1]);
            } else {
                this.path.moveTo(this.position[0], this.position[1]);
                drawing = true;
            }
        }
        final float remaining = (float) (1 - progress);
        this.paint.setShader(null);
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(RING_WIDTH * remaining);
        this.paint.setColor(SettingsStyle.colorWithAlpha(ping.color, Math.round(230 * remaining * opacity)));
        canvas.drawPath(this.path, this.paint);
    }

}
