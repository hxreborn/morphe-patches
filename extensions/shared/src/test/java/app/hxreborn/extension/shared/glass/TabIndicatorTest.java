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

    private static final int ACCENT_INK = Color.argb(0x3D, 0xD0, 0x40, 0x20);

    private static final RectF MIDDLE_TAB = new RectF(390f, 20f, 610f, 180f);

    private static final RectF NARROW_TAB = new RectF(440f, 20f, 540f, 180f);

    private static final float PRESSED_SCALE = 78f / 56f;

    private final View host = new View(RuntimeEnvironment.getApplication());

    private final TabIndicator indicator = new TabIndicator(this.host, Color.BLACK);

    @Before
    public void pauseFrames() {
        ShadowChoreographer.setPaused(true);
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(FRAME_MS));
        this.indicator.setBarWidth(BAR.width());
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
    public void pressedIndicatorGrowsPastTheBarUntilRelease() {
        this.indicator.slideTo(MIDDLE_TAB);
        this.indicator.press();
        idleFor(SETTLE_MS);
        RectF pressed = drawn();
        Assert.assertEquals(MIDDLE_TAB.height() * PRESSED_SCALE, pressed.height(), PIXEL);
        Assert.assertTrue(pressed.top < BAR.top && pressed.bottom > BAR.bottom);
        Assert.assertEquals(MIDDLE_TAB.width() * PRESSED_SCALE, pressed.width(), PIXEL);
        Assert.assertTrue(this.indicator.isLens());
        Assert.assertEquals(1f, this.indicator.pressProgress(), 0f);
        this.indicator.release();
        idleFor(SETTLE_MS);
        assertDrawn(MIDDLE_TAB);
        Assert.assertFalse(this.indicator.isLens());
    }

    @Test
    public void pressedIndicatorStaysFlatWhenTheLensIsOff() {
        this.indicator.setGrowsIntoLens(false);
        this.indicator.slideTo(MIDDLE_TAB);
        this.indicator.press();
        idleFor(SETTLE_MS);
        assertDrawn(MIDDLE_TAB);
        Assert.assertEquals(0f, this.indicator.pressProgress(), 0f);
    }

    @Test
    public void inkSetterRepaintsThePillAtTheNewInk() {
        this.indicator.slideTo(FIRST_TAB);
        this.indicator.setInk(ACCENT_INK);
        RecordingCanvas canvas = new RecordingCanvas();
        this.indicator.draw(canvas);
        Assert.assertEquals(ACCENT_INK, canvas.paint.getColor());
        Assert.assertEquals(ACCENT_INK, this.indicator.ink());
    }

    @Test
    public void inkSetterKeepsTheNewAlphaWhileDrawing() {
        this.indicator.slideTo(FIRST_TAB);
        this.indicator.setInk(Color.argb(0x3D, 0x12, 0x34, 0x56));
        RecordingCanvas canvas = new RecordingCanvas();
        this.indicator.draw(canvas);
        Assert.assertEquals(0x3D, Color.alpha(canvas.paint.getColor()));
        Assert.assertEquals(Color.rgb(0x12, 0x34, 0x56), canvas.paint.getColor() | Color.BLACK);
    }

    @Test
    public void pressedIndicatorOnEndTabStaysCentredOnIt() {
        this.indicator.slideTo(FIRST_TAB);
        this.indicator.press();
        idleFor(SETTLE_MS);
        RectF pressed = drawn();
        Assert.assertEquals(FIRST_TAB.centerX(), pressed.centerX(), PIXEL);
        Assert.assertEquals(FIRST_TAB.width() * PRESSED_SCALE, pressed.width(), PIXEL);
    }

    @Test
    public void indicatorOnNarrowTabIsAtLeastRound() {
        this.indicator.slideTo(NARROW_TAB);
        RectF rest = drawn();
        Assert.assertEquals(rest.height(), rest.width(), PIXEL);
        this.indicator.press();
        idleFor(SETTLE_MS);
        RectF pressed = drawn();
        Assert.assertEquals(NARROW_TAB.height() * PRESSED_SCALE, pressed.height(), PIXEL);
        Assert.assertEquals(pressed.height(), pressed.width(), PIXEL);
    }

    @Test
    public void slideWithoutPressTurnsIntoLensWhileTravelling() {
        this.indicator.slideTo(FIRST_TAB);
        this.indicator.slideTo(LAST_TAB);
        idleFor(4 * FRAME_MS);
        Assert.assertTrue(this.indicator.isLens());
        Assert.assertTrue(this.indicator.pressProgress() > 0f);
        idleFor(SETTLE_MS);
        Assert.assertFalse(this.indicator.isLens());
    }

    @Test
    public void dragOffsetReturnsToRestAfterRelease() {
        this.indicator.slideTo(FIRST_TAB);
        this.indicator.press();
        this.indicator.dragBy(300f);
        idleFor(4 * FRAME_MS);
        Assert.assertEquals(300f, this.indicator.dragOffset(), 0f);
        this.indicator.release();
        idleFor(SETTLE_MS);
        Assert.assertEquals(0f, this.indicator.dragOffset(), 0f);
    }

    @Test
    public void dragOffsetIgnoredWithoutPress() {
        this.indicator.slideTo(FIRST_TAB);
        this.indicator.dragBy(300f);
        Assert.assertEquals(0f, this.indicator.dragOffset(), 0f);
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

        Paint paint;

        @Override
        public void drawRoundRect(RectF bounds, float rx, float ry, Paint paint) {
            this.pill = new RectF(bounds);
            this.paint = new Paint(paint);
        }

    }

}
