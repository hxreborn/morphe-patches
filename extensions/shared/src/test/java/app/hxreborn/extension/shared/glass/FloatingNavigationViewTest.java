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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public class FloatingNavigationViewTest {

    private static final int TINT_ALPHA = 150;

    private static final int FALLBACK_ALPHA = 224;

    private static final int BLUR_DP = 7;

    private static final int SIZE_PX = 100;

    private static final int BAR_WIDTH_PX = 1080;

    private static final int BAR_HEIGHT_PX = 400;

    private static final int TAB_COUNT = 4;

    private static final int DRIFT_PX = 150;

    private static final int GAP_PX = 60;

    private static final long GESTURE_MS = 300;

    private static final long TAP_MS = 50;

    private static final long LONG_PRESS_MARGIN_MS = 100;

    @Test
    public void raiseTintWhenRequestedBlurCannotDraw() {
        Assert.assertEquals(FALLBACK_ALPHA, drawnTintAlpha(BLUR_DP));
    }

    @Test
    @Config(sdk = { 31, 33, 34 })
    public void keepTintWhenBlurIsOff() {
        Assert.assertEquals(TINT_ALPHA, drawnTintAlpha(0));
    }

    @Test
    public void raiseTintBelowAndroid12WhenBlurIsOff() {
        Assert.assertEquals(FALLBACK_ALPHA, drawnTintAlpha(0));
    }

    private static int drawnTintAlpha(int blurDp) {
        ColorDrawable tint = new ColorDrawable(Color.WHITE);
        GlassSurface surface = new GlassSurface(RuntimeEnvironment.getApplication(), blurDp);
        surface.setTint(tint);
        surface.setTintAlpha(TINT_ALPHA);
        surface.setSize(SIZE_PX, SIZE_PX);
        Bitmap bitmap = Bitmap.createBitmap(SIZE_PX, SIZE_PX, Bitmap.Config.ARGB_8888);
        surface.drawBehind(new Canvas(bitmap), null, new View(RuntimeEnvironment.getApplication()));
        return tint.getAlpha();
    }

    @Test
    public void moveHostBackgroundToTint() {
        FloatingNavigationView navigation = new FloatingNavigationView(RuntimeEnvironment.getApplication(), null);
        View child = new View(RuntimeEnvironment.getApplication());
        child.setBackgroundColor(Color.WHITE);
        navigation.addView(child);
        navigation.onFinishInflate();
        navigation.onPreDraw();
        Assert.assertNotEquals(Color.WHITE, ((ColorDrawable) child.getBackground()).getColor());
        Assert.assertTrue(child.getClipToOutline());
    }

    @Test
    public void dragReleasedAboveBarOpensTabUnderFinger() {
        Bar bar = bar();
        bar.drag(0, bar.centerX(0), bar.centerY(), bar.centerX(2), -DRIFT_PX);
        bar.assertOpened(2);
    }

    @Test
    public void dragReleasedBelowBarOpensTabUnderFinger() {
        Bar bar = bar();
        bar.drag(0, bar.centerX(0), bar.centerY(), bar.centerX(2), BAR_HEIGHT_PX + DRIFT_PX);
        bar.assertOpened(2);
    }

    @Test
    public void dragReleasedInsideBarOpensTabUnderFinger() {
        Bar bar = bar();
        bar.drag(0, bar.centerX(0), bar.centerY(), bar.centerX(3), bar.centerY());
        bar.assertOpened(3);
    }

    @Test
    public void dragReleasedBeyondRightEdgeOpensLastTab() {
        Bar bar = bar();
        bar.drag(0, bar.centerX(0), bar.centerY(), BAR_WIDTH_PX + DRIFT_PX, -DRIFT_PX);
        bar.assertOpened(3);
    }

    @Test
    public void dragReleasedBeyondLeftEdgeOpensFirstTab() {
        Bar bar = bar();
        bar.drag(3, bar.centerX(3), bar.centerY(), -DRIFT_PX, BAR_HEIGHT_PX + DRIFT_PX);
        bar.assertOpened(0);
    }

    @Test
    public void dragStartedBetweenTabsReleasedAboveBarOpensTabUnderFinger() {
        Bar bar = bar();
        bar.row.setPadding(GAP_PX, 0, GAP_PX, 0);
        bar.layoutAgain();
        bar.drag(0, bar.row.getLeft() + GAP_PX / 2f, bar.centerY(), bar.centerX(2), -DRIFT_PX);
        bar.assertOpened(2);
    }

    @Test
    public void slowDragOpensEachTabItCrosses() {
        Bar bar = bar();
        bar.drag(0, bar.centerX(0), bar.centerY(), bar.centerX(3), bar.centerY());
        Assert.assertEquals(List.of(1, 2, 3), bar.opened);
    }

    @Test
    public void dragOpensTabBeforeRelease() {
        Bar bar = bar();
        bar.send(MotionEvent.ACTION_DOWN, 0, bar.centerX(0), bar.centerY());
        bar.send(MotionEvent.ACTION_MOVE, GESTURE_MS, bar.centerX(1), -DRIFT_PX);
        Assert.assertEquals(List.of(1), bar.opened);
    }

    @Test
    public void dragBackToPressedTabOpensItAgain() {
        Bar bar = bar();
        bar.send(MotionEvent.ACTION_DOWN, 0, bar.centerX(0), bar.centerY());
        bar.send(MotionEvent.ACTION_MOVE, GESTURE_MS, bar.centerX(1), bar.centerY());
        bar.send(MotionEvent.ACTION_MOVE, GESTURE_MS * 2, bar.centerX(0), bar.centerY());
        bar.send(MotionEvent.ACTION_UP, GESTURE_MS * 3, bar.centerX(0), bar.centerY());
        Assert.assertEquals(List.of(1, 0), bar.opened);
    }

    @Test
    public void dragAcrossActionItemSkipsIt() {
        Bar bar = bar();
        FloatingNavigationView.markAction(bar.row.getChildAt(1), true);
        bar.drag(0, bar.centerX(0), bar.centerY(), bar.centerX(3), bar.centerY());
        Assert.assertEquals(List.of(2, 3), bar.opened);
    }

    @Test
    public void dragReleasedOnActionItemOpensIt() {
        Bar bar = bar();
        FloatingNavigationView.markAction(bar.row.getChildAt(1), true);
        bar.drag(0, bar.centerX(0), bar.centerY(), bar.centerX(1), -DRIFT_PX);
        Assert.assertEquals(List.of(1), bar.opened);
    }

    @Test
    public void tapOpensPressedTab() {
        Bar bar = attachedBar();
        bar.send(MotionEvent.ACTION_DOWN, 0, bar.centerX(2), bar.centerY());
        bar.send(MotionEvent.ACTION_UP, TAP_MS, bar.centerX(2), bar.centerY());
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        Assert.assertEquals(List.of(2), bar.opened);
    }

    @Test
    public void longPressReachesTabWithoutOpeningIt() {
        Bar bar = attachedBar();
        List<Integer> longPressed = new ArrayList<>();
        bar.row.getChildAt(1).setOnLongClickListener((pressed) -> longPressed.add(1));
        final long heldMs = ViewConfiguration.getLongPressTimeout() + LONG_PRESS_MARGIN_MS;
        bar.send(MotionEvent.ACTION_DOWN, 0, bar.centerX(1), bar.centerY());
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(heldMs, TimeUnit.MILLISECONDS);
        bar.send(MotionEvent.ACTION_UP, heldMs, bar.centerX(1), bar.centerY());
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        Assert.assertEquals(List.of(1), longPressed);
        Assert.assertEquals(Collections.emptyList(), bar.opened);
    }

    @Test
    public void accessibilityClickOpensTab() {
        Bar bar = bar();
        bar.row.getChildAt(2).performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null);
        Assert.assertEquals(List.of(2), bar.opened);
    }

    private static Bar bar() {
        return new Bar();
    }

    private static Bar attachedBar() {
        Bar bar = new Bar();
        Robolectric.buildActivity(Activity.class).setup().get().setContentView((View) bar.view.getParent());
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        return bar;
    }

    private static final class Bar {

        final FloatingNavigationView view = new FloatingNavigationView(RuntimeEnvironment.getApplication(), null);

        final LinearLayout row = new LinearLayout(RuntimeEnvironment.getApplication());

        final List<Integer> opened = new ArrayList<>();

        Bar() {
            this.row.setOrientation(LinearLayout.HORIZONTAL);
            for (int index = 0; index < TAB_COUNT; index++) {
                final int tab = index;
                final FrameLayout item = new FrameLayout(RuntimeEnvironment.getApplication());
                item.setOnClickListener((clicked) -> open(tab));
                this.row.addView(item, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));
            }
            this.view.addView(this.row);
            new FrameLayout(RuntimeEnvironment.getApplication()).addView(this.view);
            layoutAgain();
        }

        void layoutAgain() {
            this.view.measure(View.MeasureSpec.makeMeasureSpec(BAR_WIDTH_PX, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(BAR_HEIGHT_PX, View.MeasureSpec.EXACTLY));
            this.view.layout(0, 0, BAR_WIDTH_PX, BAR_HEIGHT_PX);
        }

        float centerX(int tab) {
            final View item = this.row.getChildAt(tab);
            return this.row.getLeft() + item.getLeft() + item.getWidth() / 2f;
        }

        float centerY() {
            return this.row.getTop() + this.row.getHeight() / 2f;
        }

        void open(int tab) {
            this.opened.add(tab);
            for (int index = 0; index < TAB_COUNT; index++) {
                this.row.getChildAt(index).setSelected(index == tab);
            }
        }

        void assertOpened(int tab) {
            Assert.assertEquals(tab, (int) this.opened.get(this.opened.size() - 1));
            Assert.assertEquals(1, Collections.frequency(this.opened, tab));
        }

        void drag(int fromTab, float fromX, float fromY, float toX, float toY) {
            send(MotionEvent.ACTION_DOWN, 0, fromX, fromY);
            final int steps = 5;
            for (int step = 1; step <= steps; step++) {
                final float fraction = step / (float) steps;
                send(MotionEvent.ACTION_MOVE, GESTURE_MS * step / steps, fromX + (toX - fromX) * fraction,
                        fromY + (toY - fromY) * fraction);
            }
            send(MotionEvent.ACTION_UP, GESTURE_MS * 2, toX, toY);
        }

        void send(int action, long time, float x, float y) {
            final MotionEvent event = MotionEvent.obtain(0, time, action, x, y, 0);
            this.view.dispatchTouchEvent(event);
            event.recycle();
        }

    }

}
