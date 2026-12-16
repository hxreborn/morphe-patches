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
package app.hxreborn.extension.deepseek.textwave;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.Choreographer;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class TextWave {

    private static final long FRAME_INTERVAL_MS = 50L;

    private static final long ACTIVE_WINDOW_MS = 1500L;

    private static final long CONDITIONS_TTL_MS = 1000L;

    private static final long RECHECK_WINDOW_MS = 30000L;

    private static final long RECHECK_INTERVAL_MS = 1000L;

    private static final WaveNodes NODES = new WaveNodes();

    private static final Choreographer.FrameCallback FRAME = TextWave::onFrame;

    private static final Runnable RECHECK = TextWave::onRecheck;

    private static WaveShader shader;

    private static Paint wavedPaint;

    private static boolean inNode;

    private static boolean ticking;

    private static boolean rechecking;

    private static Handler mainHandler;

    private static boolean conditionsAllow;

    private static long conditionsCheckedAtMs = -CONDITIONS_TTL_MS;

    private static long nodeDrawnAtMs;

    private static long nodePeriodMs;

    private static long lastInvalidatedAtMs;

    private TextWave() {
    }

    public static void beginNode(Runnable node) {
        inNode = false;
        if (Looper.myLooper() != Looper.getMainLooper() || !PatchSettings.textWave()) {
            return;
        }
        long now = SystemClock.uptimeMillis();
        if (!conditionsAllow(now)) {
            return;
        }
        NODES.touch(node, now);
        nodeDrawnAtMs = now;
        nodePeriodMs = WaveSpeed.saved().periodMs();
        inNode = true;
        startTicking();
    }

    public static void endNode() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            return;
        }
        inNode = false;
        restorePaint();
    }

    public static void beginText(Paint paint) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            return;
        }
        restorePaint();
        if (!inNode) {
            return;
        }
        Shader wave = waveShader().forPaint(paint, nodeDrawnAtMs, nodePeriodMs);
        if (wave != null) {
            paint.setShader(wave);
            wavedPaint = paint;
        }
    }

    public static void endText() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            return;
        }
        restorePaint();
    }

    private static void restorePaint() {
        if (wavedPaint != null) {
            wavedPaint.setShader(null);
            wavedPaint = null;
        }
    }

    private static WaveShader waveShader() {
        if (shader == null) {
            shader = new WaveShader(PatchSettings.applicationContext().getResources().getDisplayMetrics().density);
        }
        return shader;
    }

    private static boolean conditionsAllow(long now) {
        long age = now - conditionsCheckedAtMs;
        if (age >= 0L && age < CONDITIONS_TTL_MS) {
            return conditionsAllow;
        }
        conditionsCheckedAtMs = now;
        Context context = PatchSettings.applicationContext();
        if (context == null) {
            conditionsAllow = false;
            return false;
        }
        PowerManager power = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        boolean powerSave = power != null && power.isPowerSaveMode();
        float scale = Settings.Global.getFloat(context.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE,
                1f);
        conditionsAllow = WaveGate.animates(powerSave, scale);
        return conditionsAllow;
    }

    private static void startTicking() {
        if (!ticking) {
            ticking = true;
            Choreographer.getInstance().postFrameCallback(FRAME);
        }
    }

    private static void onFrame(long frameTimeNanos) {
        long now = SystemClock.uptimeMillis();
        if (!PatchSettings.textWave()) {
            ticking = false;
            NODES.invalidateActive(now, ACTIVE_WINDOW_MS);
            return;
        }
        if (!conditionsAllow(now)) {
            ticking = false;
            NODES.invalidateActive(now, ACTIVE_WINDOW_MS);
            scheduleRecheck();
            return;
        }
        if (!NODES.hasActive(now, ACTIVE_WINDOW_MS)) {
            ticking = false;
            return;
        }
        if (now - lastInvalidatedAtMs >= FRAME_INTERVAL_MS) {
            lastInvalidatedAtMs = now;
            NODES.invalidateActive(now, ACTIVE_WINDOW_MS);
        }
        Choreographer.getInstance().postFrameCallback(FRAME);
    }

    private static void scheduleRecheck() {
        if (rechecking) {
            return;
        }
        rechecking = true;
        if (mainHandler == null) {
            mainHandler = new Handler(Looper.getMainLooper());
        }
        mainHandler.postDelayed(RECHECK, RECHECK_INTERVAL_MS);
    }

    private static void onRecheck() {
        rechecking = false;
        long now = SystemClock.uptimeMillis();
        if (!PatchSettings.textWave() || !NODES.hasActive(now, RECHECK_WINDOW_MS)) {
            return;
        }
        if (conditionsAllow(now)) {
            NODES.invalidateActive(now, RECHECK_WINDOW_MS);
        } else {
            scheduleRecheck();
        }
    }

}
