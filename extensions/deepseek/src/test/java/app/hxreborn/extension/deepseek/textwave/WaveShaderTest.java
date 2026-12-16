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

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class WaveShaderTest {

    private static final float DENSITY = 2f;

    private static final long PERIOD_MS = 2500L;

    private static final int NEAR_WHITE = 0xFFECECEC;

    private static Paint paintOf(int color) {
        Paint paint = new Paint();
        paint.setColor(color);
        return paint;
    }

    @Test
    public void startTheBandAtTheOriginOnAPeriodBoundary() {
        Assert.assertEquals(0f, WaveShader.shift(PERIOD_MS * 3, PERIOD_MS, 320f), 0f);
    }

    @Test
    public void moveHalfAWavelengthHalfwayThroughAPeriod() {
        float shift = WaveShader.shift(PERIOD_MS / 2, PERIOD_MS, 320f);

        Assert.assertEquals(320f / 2f / (float) Math.sqrt(2.0), shift, 0.001f);
    }

    @Test
    public void shiftFurtherAsTheTimeAdvances() {
        Assert.assertTrue(WaveShader.shift(1000L, PERIOD_MS, 320f) < WaveShader.shift(2000L, PERIOD_MS, 320f));
    }

    @Test
    public void shiftFasterWithAShorterPeriod() {
        Assert.assertTrue(WaveShader.shift(500L, 4000L, 320f) < WaveShader.shift(500L, 1600L, 320f));
    }

    @Test
    public void shadeNeutralText() {
        Assert.assertTrue(
                new WaveShader(DENSITY).forPaint(paintOf(NEAR_WHITE), 100L, PERIOD_MS) instanceof LinearGradient);
    }

    @Test
    public void leaveSaturatedTextAlone() {
        Assert.assertNull(new WaveShader(DENSITY).forPaint(paintOf(0xFF2F6FED), 100L, PERIOD_MS));
    }

    @Test
    public void leaveAPaintThatAlreadyHasAShaderAlone() {
        Paint paint = paintOf(NEAR_WHITE);
        paint.setShader(new LinearGradient(0f, 0f, 1f, 1f, 0xFF000000, 0xFFFFFFFF, Shader.TileMode.CLAMP));

        Assert.assertNull(new WaveShader(DENSITY).forPaint(paint, 100L, PERIOD_MS));
    }

    @Test
    public void shareOneGradientBetweenPaintsOfTheSameColor() {
        WaveShader waves = new WaveShader(DENSITY);

        Assert.assertSame(waves.forPaint(paintOf(NEAR_WHITE), 100L, PERIOD_MS),
                waves.forPaint(paintOf(0x80ECECEC), 100L, PERIOD_MS));
        Assert.assertEquals(1, waves.cachedCount());
    }

    @Test
    public void boundTheGradientCache() {
        WaveShader waves = new WaveShader(DENSITY);

        for (int grey = 0; grey <= WaveShader.MAX_CACHED; grey++) {
            waves.forPaint(paintOf(0xFF000000 | (grey << 16) | (grey << 8) | grey), 100L, PERIOD_MS);
        }

        Assert.assertEquals(1, waves.cachedCount());
    }

}
