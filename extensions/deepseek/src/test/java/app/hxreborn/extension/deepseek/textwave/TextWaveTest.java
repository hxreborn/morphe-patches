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
package app.hxreborn.extension.deepseek.textwave;

import java.time.Duration;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowSystemClock;

import android.content.Context;
import android.graphics.Paint;
import android.os.PowerManager;
import android.provider.Settings;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = TextWaveTest.AppliedTextWave.class)
public final class TextWaveTest {

    private static final int NEAR_WHITE = 0xFFECECEC;

    private static final int LINK_BLUE = 0xFF2F6FED;

    private static final Duration PAST_CONDITIONS_CACHE = Duration.ofSeconds(2);

    private static final Runnable NODE = () -> {
    };

    private static Paint paintOf(int color) {
        Paint paint = new Paint();
        paint.setColor(color);
        return paint;
    }

    private static void setPowerSave(boolean enabled) {
        Context context = RuntimeEnvironment.getApplication();
        PowerManager power = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        Shadows.shadowOf(power).setIsPowerSaveMode(enabled);
        ShadowSystemClock.advanceBy(PAST_CONDITIONS_CACHE);
    }

    private static void setAnimatorScale(float scale) {
        Settings.Global.putFloat(RuntimeEnvironment.getApplication().getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, scale);
        ShadowSystemClock.advanceBy(PAST_CONDITIONS_CACHE);
    }

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
        PatchSettings.setEnabled(PatchSettings.TEXT_WAVE, true);
        ShadowSystemClock.advanceBy(PAST_CONDITIONS_CACHE);
    }

    @After
    public void resetState() {
        TextWave.endNode();
        setPowerSave(false);
        setAnimatorScale(1f);
        PatchSettings.resetToDefaults();
    }

    @Test
    public void shadeNeutralTextInsideANode() {
        Paint paint = paintOf(NEAR_WHITE);

        TextWave.beginNode(NODE);
        TextWave.beginText(paint);

        Assert.assertNotNull(paint.getShader());
    }

    @Test
    public void clearTheShaderWhenTheTextDrawEnds() {
        Paint paint = paintOf(NEAR_WHITE);
        TextWave.beginNode(NODE);
        TextWave.beginText(paint);

        TextWave.endText();

        Assert.assertNull(paint.getShader());
    }

    @Test
    public void clearTheShaderWhenTheNodeEnds() {
        Paint paint = paintOf(NEAR_WHITE);
        TextWave.beginNode(NODE);
        TextWave.beginText(paint);

        TextWave.endNode();

        Assert.assertNull(paint.getShader());
    }

    @Test
    public void clearTheShaderWhenTheNextTextDrawBegins() {
        Paint first = paintOf(NEAR_WHITE);
        TextWave.beginNode(NODE);
        TextWave.beginText(first);

        TextWave.beginText(paintOf(NEAR_WHITE));

        Assert.assertNull(first.getShader());
    }

    @Test
    public void leaveSaturatedTextPlain() {
        Paint paint = paintOf(LINK_BLUE);

        TextWave.beginNode(NODE);
        TextWave.beginText(paint);

        Assert.assertNull(paint.getShader());
    }

    @Test
    public void keepTextPlainOutsideANode() {
        Paint paint = paintOf(NEAR_WHITE);

        TextWave.beginText(paint);

        Assert.assertNull(paint.getShader());
    }

    @Test
    public void keepTextPlainAfterTheNodeEnds() {
        Paint paint = paintOf(NEAR_WHITE);
        TextWave.beginNode(NODE);
        TextWave.endNode();

        TextWave.beginText(paint);

        Assert.assertNull(paint.getShader());
    }

    @Test
    public void keepTextPlainWhenTheSwitchIsOff() {
        PatchSettings.setEnabled(PatchSettings.TEXT_WAVE, false);
        Paint paint = paintOf(NEAR_WHITE);

        TextWave.beginNode(NODE);
        TextWave.beginText(paint);

        Assert.assertNull(paint.getShader());
    }

    @Test
    public void keepTextPlainInBatterySaver() {
        setPowerSave(true);
        Paint paint = paintOf(NEAR_WHITE);

        TextWave.beginNode(NODE);
        TextWave.beginText(paint);

        Assert.assertNull(paint.getShader());
    }

    @Test
    public void keepTextPlainWhenAnimationsAreOff() {
        setAnimatorScale(0f);
        Paint paint = paintOf(NEAR_WHITE);

        TextWave.beginNode(NODE);
        TextWave.beginText(paint);

        Assert.assertNull(paint.getShader());
    }

    @Test
    public void ignoreTextDrawsFromOtherThreads() throws InterruptedException {
        Paint paint = paintOf(NEAR_WHITE);
        TextWave.beginNode(NODE);
        Thread worker = new Thread(() -> {
            TextWave.beginText(paint);
            TextWave.endText();
            TextWave.endNode();
        });

        worker.start();
        worker.join();
        TextWave.beginText(paint);

        Assert.assertNotNull(paint.getShader());
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedTextWave {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.ANIMATED_REPLY_TEXT_WAVE.equals(key)) ? key : null;
        }

    }

}
