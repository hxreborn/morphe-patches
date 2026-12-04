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
package app.hxreborn.extension.shared.glass;

import java.time.Duration;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowChoreographer;
import org.robolectric.util.ReflectionHelpers;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public class TabIndicatorTest {

    private static final RectF BAR = new RectF(0f, 0f, 1000f, 200f);

    private static final RectF FIRST_TAB = new RectF(20f, 20f, 240f, 180f);

    private static final RectF LAST_TAB = new RectF(760f, 20f, 980f, 180f);

    private static final long FRAME_MS = 16;

    private static final long SETTLE_MS = 2000;

    private static final float PIXEL = 1f;

    private final View host = new View(RuntimeEnvironment.getApplication());

    private final TabIndicator indicator = new TabIndicator(this.host, Color.BLACK);

    @Before
    public void pauseFrames() {
        ShadowChoreographer.setPaused(true);
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(FRAME_MS));
        this.indicator.setBarBounds(BAR.left, BAR.top, BAR.right, BAR.bottom);
    }

    @After
    public void restoreAnimations() {
        setDurationScale(1f);
    }

    @Test
    public void firstTabAppearsWithoutMotion() {
        this.indicator.slideTo(FIRST_TAB);
        Assert.assertEquals(FIRST_TAB, drawn());
    }

    @Test
    public void slideCrossesTheBarOverSeveralFrames() {
        this.indicator.slideTo(FIRST_TAB);
        this.indicator.slideTo(LAST_TAB);
        idleFor(4 * FRAME_MS);
        RectF midway = drawn();
        Assert.assertTrue(midway.centerX() > FIRST_TAB.centerX() && midway.centerX() < LAST_TAB.centerX());
        idleFor(SETTLE_MS);
        assertDrawn(LAST_TAB);
    }

    @Test
    public void slidingIndicatorIsWiderThanItsTab() {
        this.indicator.slideTo(FIRST_TAB);
        this.indicator.slideTo(LAST_TAB);
        idleFor(4 * FRAME_MS);
        Assert.assertTrue(drawn().width() > LAST_TAB.width());
    }

    @Test
    public void pressedIndicatorFillsBarHeightUntilRelease() {
        this.indicator.slideTo(FIRST_TAB);
        this.indicator.press();
        idleFor(SETTLE_MS);
        RectF pressed = drawn();
        Assert.assertEquals(BAR.top, pressed.top, PIXEL);
        Assert.assertEquals(BAR.bottom, pressed.bottom, PIXEL);
        Assert.assertTrue(pressed.width() > FIRST_TAB.width());
        this.indicator.release();
        idleFor(SETTLE_MS);
        assertDrawn(FIRST_TAB);
    }

    @Test
    public void pressedSlideStaysInsideTheBar() {
        this.indicator.slideTo(FIRST_TAB);
        this.indicator.press();
        this.indicator.slideTo(LAST_TAB);
        for (long elapsed = 0; elapsed < SETTLE_MS; elapsed += FRAME_MS) {
            idleFor(FRAME_MS);
            Assert.assertTrue(BAR.contains(drawn()));
        }
    }

    @Test
    public void disabledAnimationsMoveIndicatorAtOnce() {
        disableAnimations();
        this.indicator.slideTo(FIRST_TAB);
        this.indicator.press();
        this.indicator.slideTo(LAST_TAB);
        Assert.assertEquals(LAST_TAB, drawn());
        idleFor(SETTLE_MS);
        Assert.assertEquals(LAST_TAB, drawn());
    }

    @Test
    public void jumpToTargetEndsSlideAtOnce() {
        this.indicator.slideTo(FIRST_TAB);
        this.indicator.slideTo(LAST_TAB);
        idleFor(4 * FRAME_MS);
        this.indicator.jumpToTarget();
        Assert.assertEquals(LAST_TAB, drawn());
    }

    @Test
    public void hiddenIndicatorDrawsNothing() {
        this.indicator.slideTo(FIRST_TAB);
        this.indicator.hide();
        Assert.assertNull(drawn());
    }

    private static void disableAnimations() {
        setDurationScale(0f);
        Settings.Global.putFloat(RuntimeEnvironment.getApplication().getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, 0f);
    }

    private static void setDurationScale(float scale) {
        ReflectionHelpers.callStaticMethod(ValueAnimator.class, "setDurationScale",
                ReflectionHelpers.ClassParameter.from(float.class, scale));
    }

    private static void idleFor(long millis) {
        for (long elapsed = 0; elapsed < millis; elapsed += FRAME_MS) {
            Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(FRAME_MS));
        }
    }

    private void assertDrawn(RectF expected) {
        RectF drawn = drawn();
        Assert.assertEquals(expected.left, drawn.left, PIXEL);
        Assert.assertEquals(expected.top, drawn.top, PIXEL);
        Assert.assertEquals(expected.right, drawn.right, PIXEL);
        Assert.assertEquals(expected.bottom, drawn.bottom, PIXEL);
    }

    private RectF drawn() {
        RecordingCanvas canvas = new RecordingCanvas();
        this.indicator.draw(canvas);
        return canvas.pill;
    }

    private static final class RecordingCanvas extends Canvas {

        RectF pill;

        @Override
        public void drawRoundRect(RectF bounds, float rx, float ry, Paint paint) {
            this.pill = new RectF(bounds);
        }

    }

}
