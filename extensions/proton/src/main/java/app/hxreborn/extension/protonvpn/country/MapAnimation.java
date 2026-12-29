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
package app.hxreborn.extension.protonvpn.country;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Random;

import android.animation.ValueAnimator;
import android.annotation.TargetApi;
import android.content.res.AssetManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import org.xmlpull.v1.XmlPullParserException;

import app.hxreborn.extension.protonvpn.settings.VpnSettings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@TargetApi(Build.VERSION_CODES.Q)
final class MapAnimation {

    private static final String MAP_ASSET = "world.svg";

    private static final long FADE_IN_MS = 300L;

    private static final float GLOBE_TURN_MS = 80_000f;

    private static final float MAP_TURN_MS = 160_000f;

    private static final float GLOBE_TILT_DEGREES = 20f;

    private static final float GLOBE_WIDTH_FRACTION = 0.4f;

    private static final float GLOBE_HEIGHT_FRACTION = 0.38f;

    private static final float GLOW_RADIUS = 1.16f;

    private static final float RIM_WIDTH = 0.006f;

    private static final float VIEW_LEFT = 0.15f * RobinsonProjection.WIDTH;

    private static final float VIEW_WIDTH = 0.6f * RobinsonProjection.WIDTH;

    private static final float VERTICAL_BIAS = 0.4f;

    private static final float BORDER_WIDTH = 1.4f;

    private static volatile List<CountryShape> shapes;

    private final MapColors colors;

    private final float focusHeightFraction;

    private final Paint worldPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Shader ocean;

    private final Shader shade;

    private final Shader glow;

    private volatile WorldTexture world;

    private volatile boolean unreadable;

    private MapMesh flat;

    private MapMesh globe;

    private CountryTour tour;

    private CountryShape outlinedCountry;

    private Path countryOutline;

    private long shownAt;

    MapAnimation(View view, MapColors colors, float focusHeightFraction) {
        this.colors = colors;
        this.focusHeightFraction = focusHeightFraction;
        this.paint.setStrokeJoin(Paint.Join.ROUND);
        this.ocean = new RadialGradient(-0.35f, -0.4f, 1.5f,
                SettingsStyle.blend(colors.background, colors.country, 0.55f),
                SettingsStyle.blend(colors.background, colors.country, 0.12f), Shader.TileMode.CLAMP);
        final int clear = withAlpha(colors.background, 0f);
        this.shade = new RadialGradient(-0.3f, -0.35f, 1.45f, new int[] { clear, clear, colors.background },
                new float[] { 0f, 0.5f, 1f }, Shader.TileMode.CLAMP);
        final int halo = withAlpha(colors.border, 0.35f);
        this.glow = new RadialGradient(0f, 0f, GLOW_RADIUS, new int[] { halo, halo, withAlpha(colors.border, 0f) },
                new float[] { 0f, 1f / GLOW_RADIUS, 1f }, Shader.TileMode.CLAMP);
        final AssetManager assets = view.getContext().getAssets();
        new Thread(() -> load(assets, view), "hidden-country-map").start();
    }

    private void load(AssetManager assets, View view) {
        try {
            final List<CountryShape> countries = readShapes(assets);
            this.flat = MapMesh.flat();
            this.globe = MapMesh.globe(GLOBE_TILT_DEGREES);
            this.tour = new CountryTour(countries, new Random());
            this.world = WorldTexture.draw(countries, this.colors);
        } catch (IOException | XmlPullParserException | IllegalArgumentException ex) {
            Log.e(VpnSettings.LOG_TAG, "Cannot read the world map", ex);
            this.unreadable = true;
        }
        view.postInvalidate();
    }

    private static List<CountryShape> readShapes(AssetManager assets) throws IOException, XmlPullParserException {
        List<CountryShape> countries = shapes;
        if (countries == null) {
            try (InputStream svg = assets.open(MAP_ASSET)) {
                countries = WorldShapes.read(svg);
            }
            shapes = countries;
        }
        return countries;
    }

    boolean hasColors(MapColors other) {
        return this.colors.equals(other);
    }

    boolean draw(View view, Canvas canvas, MapStyle style) {
        if (this.unreadable) {
            return false;
        }
        canvas.drawColor(this.colors.background);
        final WorldTexture texture = this.world;
        if (texture == null) {
            return true;
        }
        final long now = SystemClock.uptimeMillis();
        if (this.shownAt == 0) {
            this.shownAt = now;
        }
        final boolean moving = style != MapStyle.STILL && ValueAnimator.areAnimatorsEnabled();
        final long elapsed = now - this.shownAt;
        final boolean fading = elapsed < FADE_IN_MS && ValueAnimator.areAnimatorsEnabled();
        final int layer = fading ? canvas.saveLayerAlpha(0f, 0f, view.getWidth(), view.getHeight(),
                Math.round(255f * elapsed / FADE_IN_MS)) : canvas.save();
        if (style == MapStyle.GLOBE) {
            drawGlobe(canvas, view, texture, moving ? elapsed / GLOBE_TURN_MS : 0f);
        } else if (style == MapStyle.TOUR && moving) {
            drawTour(canvas, view, texture, elapsed);
        } else {
            drawWorld(canvas, view, texture, moving ? elapsed / MAP_TURN_MS : 0f);
        }
        canvas.restoreToCount(layer);
        final long stillMs = (style == MapStyle.TOUR && moving) ? this.tour.getStillMs() : 0L;
        if (stillMs > 0 && !fading) {
            view.postInvalidateDelayed(stillMs);
        } else if (moving || fading) {
            view.postInvalidateOnAnimation();
        }
        return true;
    }

    private void drawWorld(Canvas canvas, View view, WorldTexture texture, float turns) {
        final float ratio = (float) view.getHeight() / view.getWidth();
        final float width = Math.max(VIEW_WIDTH, RobinsonProjection.HEIGHT / ratio);
        final float left = VIEW_LEFT - (width - VIEW_WIDTH) * VERTICAL_BIAS;
        final float top = (RobinsonProjection.HEIGHT - width * ratio) * VERTICAL_BIAS;
        showRegion(canvas, view, left - RobinsonProjection.CENTRAL_X, top, width);
        drawFlat(canvas, texture, RobinsonProjection.CENTRAL_LONGITUDE - degrees(turns));
    }

    private void drawTour(Canvas canvas, View view, WorldTexture texture, long elapsed) {
        this.tour.moveTo(elapsed);
        final float width = this.tour.getViewWidth();
        final float height = width * view.getHeight() / view.getWidth();
        showRegion(canvas, view, -width / 2,
                RobinsonProjection.y(this.tour.getLatitude()) - height * this.focusHeightFraction, width);
        drawFlat(canvas, texture, this.tour.getLongitude());

        final Path outline = outline(this.tour.getCountry());
        this.paint.setShader(null);
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setColor(withAlpha(this.colors.highlight, this.tour.getHighlight()));
        canvas.drawPath(outline, this.paint);
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(BORDER_WIDTH);
        this.paint.setColor(withAlpha(this.colors.border, this.tour.getHighlight()));
        canvas.drawPath(outline, this.paint);
    }

    private Path outline(CountryShape country) {
        if (country != this.outlinedCountry) {
            this.countryOutline = new Path();
            for (float[] outline : country.outlines) {
                final float[] points = new float[outline.length];
                for (int index = 0; index < points.length; index += 2) {
                    final float latitude = outline[index + 1];
                    points[index] = RobinsonProjection.xOffset(outline[index] - country.longitude, latitude);
                    points[index + 1] = RobinsonProjection.y(latitude);
                }
                WorldTexture.addOutline(this.countryOutline, points);
            }
            this.outlinedCountry = country;
        }
        return this.countryOutline;
    }

    private static void showRegion(Canvas canvas, View view, float left, float top, float width) {
        final float scale = view.getWidth() / width;
        canvas.scale(scale, scale);
        canvas.translate(-left, -top);
    }

    private void drawFlat(Canvas canvas, WorldTexture texture, float longitude) {
        this.worldPaint.setShader(texture.centeredOn(longitude));
        this.flat.draw(canvas, this.worldPaint);
    }

    private void drawGlobe(Canvas canvas, View view, WorldTexture texture, float turns) {
        final float radius = Math.min(view.getWidth() * GLOBE_WIDTH_FRACTION, view.getHeight() * GLOBE_HEIGHT_FRACTION);
        canvas.translate(view.getWidth() / 2f, view.getHeight() * this.focusHeightFraction);
        canvas.scale(radius, radius);
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setColor(Color.BLACK);
        this.paint.setShader(this.glow);
        canvas.drawCircle(0f, 0f, GLOW_RADIUS, this.paint);
        this.paint.setShader(this.ocean);
        canvas.drawCircle(0f, 0f, 1f, this.paint);

        this.worldPaint.setShader(texture.centeredOn(-degrees(turns)));
        this.globe.draw(canvas, this.worldPaint);

        this.paint.setShader(this.shade);
        canvas.drawCircle(0f, 0f, 1f, this.paint);
        this.paint.setShader(null);
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(RIM_WIDTH);
        this.paint.setColor(this.colors.border);
        canvas.drawCircle(0f, 0f, 1f, this.paint);
    }

    private static float degrees(float turns) {
        return 360f * (turns % 1f);
    }

    private static int withAlpha(int color, float alpha) {
        return SettingsStyle.colorWithAlpha(color, Math.round(255f * alpha));
    }

}
