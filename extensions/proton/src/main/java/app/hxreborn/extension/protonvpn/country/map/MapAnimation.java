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

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import android.animation.ValueAnimator;
import android.annotation.TargetApi;
import android.content.res.AssetManager;
import android.graphics.Canvas;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.View;
import org.xmlpull.v1.XmlPullParserException;

import app.hxreborn.extension.protonvpn.country.map.flat.CountryTour;
import app.hxreborn.extension.protonvpn.country.map.flat.FlatCamera;
import app.hxreborn.extension.protonvpn.country.map.flat.FlatPainter;
import app.hxreborn.extension.protonvpn.country.map.globe.GlobeMotion;
import app.hxreborn.extension.protonvpn.country.map.globe.GlobePainter;
import app.hxreborn.extension.protonvpn.country.map.globe.GlobePose;
import app.hxreborn.extension.protonvpn.country.map.globe.Ping;
import app.hxreborn.extension.protonvpn.country.map.world.CountryShape;
import app.hxreborn.extension.protonvpn.country.map.world.MapColors;
import app.hxreborn.extension.protonvpn.country.map.world.MapDetail;
import app.hxreborn.extension.protonvpn.country.map.world.MapMath;
import app.hxreborn.extension.protonvpn.country.map.world.MapTarget;
import app.hxreborn.extension.protonvpn.country.map.world.MapTexture;
import app.hxreborn.extension.protonvpn.country.map.world.RobinsonProjection;
import app.hxreborn.extension.protonvpn.country.map.world.WorldShapes;
import app.hxreborn.extension.protonvpn.settings.VpnSettings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@TargetApi(Build.VERSION_CODES.Q)
final class MapAnimation {

    private static final String MAP_ASSET = "world.svg";

    private static final float FADE_IN_S = 0.3f;

    private static final float FLIGHT_S = 1.5f;

    private static final float LANDING_S = 0.3f;

    private static final float MAX_FRAME_S = 0.05f;

    private static final float CLIMB = 0.25f;

    private static final float DRIFT_DEGREES_PER_S = -2.25f;

    private static final float TINT_PER_S = 5f;

    private static final float EXCITED_DEGREES_PER_S = 220f;

    private static final float GLOBE_WIDTH_FRACTION = 0.4f;

    private static final float GLOBE_HEIGHT_FRACTION = 0.38f;

    private static final float VIEW_LEFT = 0.15f * RobinsonProjection.WIDTH;

    private static final float VIEW_WIDTH = 0.6f * RobinsonProjection.WIDTH;

    private static final float VERTICAL_BIAS = 0.4f;

    private static volatile List<CountryShape> shapes;

    private final View view;

    private final MapColors colors;

    private final float focusHeightFraction;

    private final GlobePainter globe;

    private final FlatPainter flat;

    private final GlobeMotion motion = new GlobeMotion();

    private final List<Ping> pings = new ArrayList<>();

    private volatile MapTexture world;

    private volatile boolean unreadable;

    private MapStyle style;

    private MapState state;

    private MapTarget target;

    private MapDetail detail;

    private GlobePose pose;

    private CountryTour tour;

    private long tourMs;

    private float flight;

    private float landing;

    private float opacity;

    private int tint;

    private long lastFrameAt;

    MapAnimation(View view, MapColors colors, float focusHeightFraction) {
        this.view = view;
        this.colors = colors;
        this.focusHeightFraction = focusHeightFraction;
        this.globe = new GlobePainter(colors);
        this.flat = new FlatPainter(colors);
        this.tint = colors.border;
        final AssetManager assets = view.getContext().getAssets();
        new Thread(() -> load(assets), "hidden-country-map").start();
    }

    private void load(AssetManager assets) {
        try {
            this.world = MapTexture.world(readShapes(assets), this.colors);
        } catch (IOException | XmlPullParserException | IllegalArgumentException ex) {
            Log.e(VpnSettings.LOG_TAG, "Cannot read the world map", ex);
            this.unreadable = true;
        }
        this.view.postInvalidate();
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

    boolean draw(Canvas canvas, MapStyle newStyle, MapTarget newTarget, MapState newState) {
        if (this.unreadable) {
            return false;
        }
        final boolean animated = ValueAnimator.areAnimatorsEnabled();
        if (this.world == null) {
            if (newTarget == null) {
                canvas.drawColor(this.colors.background);
            }
            return newTarget == null;
        }
        final long now = SystemClock.uptimeMillis();
        final boolean firstFrame = this.lastFrameAt == 0;
        final long frameMs = firstFrame ? 0L : now - this.lastFrameAt;
        this.lastFrameAt = now;
        changeStyle(newStyle);
        changeState(newState, now);
        changeTarget(newTarget, firstFrame || !animated);
        advance(newTarget != null, Math.min(MAX_FRAME_S, frameMs / 1000f), animated);
        if (newTarget != null && this.landing >= 1f) {
            return false;
        }

        final int layer = (this.opacity < 1f) ? canvas.saveLayerAlpha(0f, 0f, this.view.getWidth(),
                this.view.getHeight(), Math.round(255 * this.opacity)) : canvas.save();
        if (newStyle == MapStyle.GLOBE) {
            drawGlobe(canvas, now);
        } else {
            drawFlat(canvas, frameMs, animated);
        }
        canvas.restoreToCount(layer);
        scheduleNextFrame(animated);
        if (this.landing > 0f) {
            canvas.saveLayerAlpha(0f, 0f, this.view.getWidth(), this.view.getHeight(), Math.round(255 * this.landing));
            return false;
        }
        return true;
    }

    private void changeStyle(MapStyle newStyle) {
        if (newStyle != this.style) {
            this.style = newStyle;
            this.motion.continueFrom((newStyle == MapStyle.GLOBE) ? 0f : RobinsonProjection.CENTRAL_LONGITUDE,
                    GlobeMotion.RESTING_TILT);
        }
        this.motion.cruise(cruiseSpeed());
    }

    private float cruiseSpeed() {
        if (this.style != MapStyle.GLOBE) {
            return DRIFT_DEGREES_PER_S;
        }
        return (this.target == null && this.state != null && this.state.connecting)
                ? GlobeMotion.CONNECTING_DEGREES_PER_S : GlobeMotion.CRUISE_DEGREES_PER_S;
    }

    private void changeState(MapState newState, long now) {
        final boolean justConnected = this.state != null && this.state.connecting && newState != null
                && newState.connected;
        if (justConnected && this.target == null && this.pose != null) {
            this.pings.add(new Ping(this.pose.longitude, this.pose.latitude, null, newState.color, now));
        }
        this.state = newState;
    }

    private void changeTarget(MapTarget newTarget, boolean immediately) {
        if (newTarget != null && !newTarget.isSame(this.target)) {
            this.target = newTarget;
            this.detail = null;
            this.motion
                .unwindTo((this.style == MapStyle.GLOBE) ? newTarget.longitude : RobinsonProjection.CENTRAL_LONGITUDE);
            loadDetail(newTarget);
        }
        if (immediately) {
            this.flight = (newTarget != null) ? 1f : 0f;
            this.landing = this.flight;
        } else if (newTarget == null && this.flight >= 1f) {
            this.landing = 0f;
            if (this.style == MapStyle.GLOBE) {
                this.motion.continueFrom(this.target.longitude, this.target.latitude);
            } else if (this.tour != null) {
                this.tourMs += CountryTour.untilNextFlight(this.tourMs) + CountryTour.FLIGHT_MS;
            }
        }
    }

    private void loadDetail(MapTarget detailTarget) {
        final float viewWidth = this.view.getWidth();
        final float viewRatio = this.view.getHeight() / viewWidth;
        new Thread(() -> {
            final MapTexture texture = MapTexture.around(detailTarget, shapes, this.colors, viewRatio);
            this.view.post(() -> {
                if (detailTarget == this.target) {
                    this.detail = new MapDetail(texture, detailTarget, viewWidth);
                }
            });
        }, "hidden-country-detail").start();
    }

    private void advance(boolean landingWanted, float seconds, boolean animated) {
        this.opacity = animated ? Math.min(1f, this.opacity + seconds / FADE_IN_S) : 1f;
        if (landingWanted) {
            if (this.flight >= 1f) {
                this.landing = Math.min(1f, this.landing + seconds / LANDING_S);
            }
            this.flight = Math.min(1f, this.flight + seconds / FLIGHT_S);
        } else {
            this.flight = Math.max(0f, this.flight - seconds / FLIGHT_S);
            this.landing = 0f;
            if (this.flight == 0f) {
                this.target = null;
                this.detail = null;
            }
        }
        if (animated) {
            this.motion.advance(seconds);
        }
        final int wantedTint = (this.state != null) ? this.state.color : this.colors.border;
        this.tint = animated ? SettingsStyle.blend(this.tint, wantedTint, Math.min(1f, seconds * TINT_PER_S))
                : wantedTint;
        final long now = this.lastFrameAt;
        for (Iterator<Ping> iterator = this.pings.iterator(); iterator.hasNext();) {
            if (iterator.next().isOver(now)) {
                iterator.remove();
            }
        }
    }

    private void drawGlobe(Canvas canvas, long now) {
        final int width = this.view.getWidth();
        final int height = this.view.getHeight();
        final float radius = Math.min(width * GLOBE_WIDTH_FRACTION, height * GLOBE_HEIGHT_FRACTION);
        this.pose = new GlobePose(this.motion.getLongitude(), this.motion.getTilt(), radius * this.motion.getZoom(),
                width / 2f, height * this.focusHeightFraction, 0f);
        if (this.target != null) {
            this.pose = GlobePose.between(this.pose, GlobePose.over(this.target, width), this.flight, CLIMB);
        }
        this.globe.draw(canvas, width, height, this.view.getResources().getDisplayMetrics().density, this.pose,
                this.world, this.detail, this.tint, Math.min(1f, this.motion.getSpeed() / EXCITED_DEGREES_PER_S),
                this.pings, now);
    }

    private void drawFlat(Canvas canvas, long frameMs, boolean animated) {
        final int width = this.view.getWidth();
        final float viewRatio = (float) this.view.getHeight() / width;
        final boolean touring = this.style == MapStyle.TOUR && animated;
        FlatCamera camera = touring ? tourCamera(frameMs, viewRatio) : worldCamera(viewRatio);
        if (this.target != null) {
            camera = FlatCamera.between(camera, FlatCamera.over(this.target), this.flight, viewRatio);
        }
        this.flat.draw(canvas, width, camera, this.world, this.detail);
        if (touring) {
            this.flat.highlight(canvas, this.tour.getCountry(), camera.longitude,
                    this.tour.getHighlight() * (1f - MapMath.smooth(4f * this.flight)));
        }
    }

    private FlatCamera worldCamera(float viewRatio) {
        final float width = Math.max(VIEW_WIDTH, RobinsonProjection.HEIGHT / viewRatio);
        final float left = VIEW_LEFT - (width - VIEW_WIDTH) * VERTICAL_BIAS;
        final float longitude = (this.style == MapStyle.DRIFTING) ? this.motion.getLongitude()
                : RobinsonProjection.CENTRAL_LONGITUDE;
        return new FlatCamera(longitude, left - RobinsonProjection.CENTRAL_X,
                (RobinsonProjection.HEIGHT - width * viewRatio) * VERTICAL_BIAS, width);
    }

    private FlatCamera tourCamera(long frameMs, float viewRatio) {
        if (this.tour == null) {
            this.tour = new CountryTour(shapes, new Random());
        }
        if (this.target == null) {
            this.tourMs += frameMs;
        }
        this.tour.moveTo(this.tourMs);
        final float width = this.tour.getViewWidth();
        return new FlatCamera(MapMath.nearest(this.tour.getLongitude(), RobinsonProjection.CENTRAL_LONGITUDE),
                -width / 2,
                RobinsonProjection.y(this.tour.getLatitude()) - width * viewRatio * this.focusHeightFraction, width);
    }

    private void scheduleNextFrame(boolean animated) {
        final boolean settled = this.opacity >= 1f && this.target == null;
        if (!animated || (this.style == MapStyle.STILL && settled)) {
            return;
        }
        final long stillMs = (this.style == MapStyle.TOUR && settled) ? this.tour.getStillMs() : 0L;
        if (stillMs > 0L) {
            this.view.postInvalidateDelayed(stillMs);
        } else {
            this.view.postInvalidateOnAnimation();
        }
    }

    boolean isMovable() {
        return this.world != null && this.target == null && ValueAnimator.areAnimatorsEnabled()
                && (this.style != MapStyle.GLOBE || this.pose != null);
    }

    void hold() {
        this.motion.hold();
    }

    void release() {
        this.motion.release();
    }

    void drag(float rightPx, float downPx) {
        this.motion.drag(-rightPx * degreesPerPx(), downPx * degreesPerPx());
    }

    void fling(float rightPxPerS, float downPxPerS) {
        this.motion.fling(-rightPxPerS * degreesPerPx(), downPxPerS * degreesPerPx());
    }

    void pinch(float factor) {
        this.motion.pinch(factor);
    }

    private float degreesPerPx() {
        return (this.style == MapStyle.GLOBE) ? MapMath.DEGREES_PER_RADIAN / this.pose.radius
                : VIEW_WIDTH / RobinsonProjection.xOffset(1f, 0f) / this.view.getWidth();
    }

    void tap(float x, float y) {
        if (this.style == MapStyle.TOUR) {
            leaveCountry();
        } else if (this.style == MapStyle.GLOBE) {
            pingCountryAt(this.pose.coordinatesAt(x, y));
        }
    }

    private void leaveCountry() {
        final long shownMs = this.tourMs + SystemClock.uptimeMillis() - this.lastFrameAt;
        if (this.tour != null && this.tour.getStillMs() > 0L) {
            this.tourMs += CountryTour.untilNextFlight(shownMs);
            this.view.invalidate();
        }
    }

    private void pingCountryAt(float[] coordinates) {
        if (coordinates == null) {
            return;
        }
        final float longitude = MapMath.nearest(coordinates[0], RobinsonProjection.CENTRAL_LONGITUDE);
        CountryShape tapped = null;
        for (CountryShape shape : shapes) {
            if (shape.contains(longitude, coordinates[1])) {
                tapped = shape;
            }
        }
        this.pings.add(new Ping(longitude, coordinates[1], tapped, this.tint, SystemClock.uptimeMillis()));
        this.view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
    }

}
