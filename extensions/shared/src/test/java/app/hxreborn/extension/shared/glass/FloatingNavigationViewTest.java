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
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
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

    private static final int SHORT_BAR_HEIGHT_PX = 100;

    private static final int LOW_BAR_HEIGHT_PX = 56;

    private static final int LABELLED_TAB_WIDTH_PX = 76;

    private static final int LABELLED_BAR_HEIGHT_PX = 64;

    private static final int TAB_COUNT = 4;

    private static final int BADGE_ID = 0x7f0a0001;

    private static final int DRIFT_PX = 150;

    private static final int GAP_PX = 60;

    private static final long GESTURE_MS = 300;

    private static final long TAP_MS = 50;

    private static final int WIDE_TAB_PX = 300;

    private static final long SELECTION_WAIT_MS = 300;

    private static final float POSITION_TOLERANCE_PX = 4f;

    private static final int NO_HAPTIC_FEEDBACK = -1;

    private static final long LONG_PRESS_MARGIN_MS = 100;

    private static final int MATERIAL_TINT_ALPHA = 255;

    private static final int DARK_OUTLINE = 0x33FFFFFF;

    private static final int LIGHT_OUTLINE = 0x1F000000;

    private static final int MATERIAL_INK_ALPHA = 0x3D;

    private static final int LIGHT_SURFACE_INK = 0x17000000;

    private static final int ACCENT = Color.rgb(0xD0, 0x40, 0x20);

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
    @Config(sdk = { 31, 34 })
    public void materialStyleDrawsAnOpaqueTintWithoutBackdrop() {
        FloatingNavigationView view = new FloatingNavigationView(RuntimeEnvironment.getApplication(), null, true);
        Assert.assertTrue(view.glassSurface().blursBackdrop());
        view.applyStyle(BarStyle.MATERIAL_3);
        Assert.assertFalse(view.glassSurface().blursBackdrop());
        Assert.assertEquals(MATERIAL_TINT_ALPHA, restingTintAlpha(view.glassSurface()));
    }

    @Test
    @Config(sdk = { 31, 34 })
    public void materialStyleOutlinesTheLightBar() {
        FloatingNavigationView view = new FloatingNavigationView(RuntimeEnvironment.getApplication(), null, true);
        view.applyStyle(BarStyle.MATERIAL_3);
        Assert.assertEquals(LIGHT_OUTLINE, edgePaint(view).getColor());
    }

    @Test
    @Config(sdk = { 31, 34 }, qualifiers = "night")
    public void materialStyleOutlinesTheDarkBar() {
        FloatingNavigationView view = new FloatingNavigationView(RuntimeEnvironment.getApplication(), null, true);
        view.applyStyle(BarStyle.MATERIAL_3);
        Assert.assertEquals(DARK_OUTLINE, edgePaint(view).getColor());
    }

    @Test
    @Config(sdk = { 31, 34 })
    public void glassStyleRestoresTheGlassValuesAfterMaterial() {
        FloatingNavigationView view = new FloatingNavigationView(RuntimeEnvironment.getApplication(), null, true);
        view.applyStyle(BarStyle.MATERIAL_3);
        view.applyStyle(BarStyle.LIQUID_GLASS);
        Assert.assertTrue(view.glassSurface().blursBackdrop());
        Assert.assertNotNull(edgePaint(view).getShader());
        Assert.assertEquals(FALLBACK_ALPHA, restingTintAlpha(view.glassSurface()));
        Assert.assertEquals(LIGHT_SURFACE_INK, view.indicatorInk());
    }

    @Test
    public void reloadReturnsToTheGlassStyleWhenNoStyleIsOffered() {
        FloatingNavigationView view = new FloatingNavigationView(RuntimeEnvironment.getApplication(), null, true);
        view.applyStyle(BarStyle.MATERIAL_3);
        view.reload();
        Assert.assertNotNull(edgePaint(view).getShader());
        Assert.assertEquals(LIGHT_SURFACE_INK, view.indicatorInk());
    }

    @Test
    public void materialIndicatorInkFollowsTheAccentAtTwentyFourPercent() {
        FloatingNavigationView view = new FloatingNavigationView(RuntimeEnvironment.getApplication(), null, true);
        view.applyStyle(BarStyle.MATERIAL_3);
        view.setTabColors(ACCENT, Color.GRAY);
        Assert.assertEquals(Color.argb(MATERIAL_INK_ALPHA, Color.red(ACCENT), Color.green(ACCENT), Color.blue(ACCENT)),
                view.indicatorInk());
    }

    @Test
    public void materialIndicatorInkFallsBackToTheSurfaceInkWithoutAccent() {
        FloatingNavigationView view = new FloatingNavigationView(RuntimeEnvironment.getApplication(), null, true);
        view.applyStyle(BarStyle.MATERIAL_3);
        view.setTabColors(0, Color.GRAY);
        Assert.assertEquals(LIGHT_SURFACE_INK, view.indicatorInk());
    }

    @Test
    public void materialIndicatorInkReturnsToTheSurfaceInkUnderGlass() {
        FloatingNavigationView view = new FloatingNavigationView(RuntimeEnvironment.getApplication(), null, true);
        view.applyStyle(BarStyle.MATERIAL_3);
        view.setTabColors(ACCENT, Color.GRAY);
        view.applyStyle(BarStyle.LIQUID_GLASS);
        Assert.assertEquals(LIGHT_SURFACE_INK, view.indicatorInk());
    }

    @Test
    public void glassIndicatorInkIgnoresTheAccent() {
        FloatingNavigationView view = new FloatingNavigationView(RuntimeEnvironment.getApplication(), null, true);
        view.setTabColors(ACCENT, Color.GRAY);
        Assert.assertEquals(LIGHT_SURFACE_INK, view.indicatorInk());
    }

    @Test
    public void materialStyleKeepsTheTouchSettings() {
        Bar bar = bar();
        bar.view.applyStyle(BarStyle.MATERIAL_3);
        bar.drag(0, bar.centerX(0), bar.centerY(), bar.centerX(2), bar.centerY());
        bar.assertOpened(2);
    }

    private static Paint edgePaint(FloatingNavigationView view) {
        GlassSurface surface = view.glassSurface();
        surface.setSize(SIZE_PX, SIZE_PX);
        EdgeRecorder canvas = new EdgeRecorder();
        surface.drawEdge(canvas);
        return canvas.paint;
    }

    private static int restingTintAlpha(GlassSurface surface) {
        ColorDrawable tint = new ColorDrawable(Color.WHITE);
        surface.setTint(tint);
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
    public void wrapBarBuiltInCode() {
        View child = new View(RuntimeEnvironment.getApplication());
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                BAR_HEIGHT_PX);
        child.setLayoutParams(params);
        FloatingNavigationView navigation = FloatingNavigationView.wrap(child);
        Assert.assertSame(navigation, child.getParent());
        Assert.assertSame(params, child.getLayoutParams());
        Assert.assertTrue(child.getClipToOutline());
    }

    @Test
    public void tabWidthIgnoresBadgeChild() {
        FrameLayout tab = badgedTab();

        Assert.assertEquals(LABELLED_TAB_WIDTH_PX, FloatingNavigationView.widthWithoutBadge(tab, BADGE_ID));
        Assert.assertEquals(LABELLED_TAB_WIDTH_PX + SIZE_PX, FloatingNavigationView.widthWithoutBadge(tab, 0));
    }

    @Test
    public void tabTintBlendsByDefault() {
        Assert.assertTrue(FloatingNavigationView.tabTint(Color.RED) instanceof PorterDuffColorFilter);
    }

    @Test
    public void tabWidthCountsBadgeByDefault() {
        FrameLayout tab = badgedTab();

        Assert.assertEquals(LABELLED_TAB_WIDTH_PX + SIZE_PX, FloatingNavigationView.tabWidth(tab));
    }

    @Test
    public void nonFrameTabKeepsBadgeInWidth() {
        LinearLayout tab = new LinearLayout(RuntimeEnvironment.getApplication());
        tab.addView(new View(RuntimeEnvironment.getApplication()),
                new LinearLayout.LayoutParams(LABELLED_TAB_WIDTH_PX, SIZE_PX));
        View badge = new View(RuntimeEnvironment.getApplication());
        badge.setId(BADGE_ID);
        tab.addView(badge, new LinearLayout.LayoutParams(SIZE_PX, SIZE_PX));

        Assert.assertEquals(LABELLED_TAB_WIDTH_PX + SIZE_PX, FloatingNavigationView.widthWithoutBadge(tab, BADGE_ID));
    }

    @Test
    public void releaseSpaceWhenBarIsGone() {
        FloatingNavigationView navigation = new FloatingNavigationView(RuntimeEnvironment.getApplication(), null);
        View child = new View(RuntimeEnvironment.getApplication());
        navigation.addView(child);
        child.setVisibility(View.GONE);
        navigation.onPreDraw();
        Assert.assertEquals(View.GONE, navigation.getVisibility());
        child.setVisibility(View.VISIBLE);
        navigation.onPreDraw();
        Assert.assertEquals(View.VISIBLE, navigation.getVisibility());
    }

    @Test
    public void collapseInvisibleBarWhenItBecomesGone() {
        FloatingNavigationView navigation = new FloatingNavigationView(RuntimeEnvironment.getApplication(), null);
        View child = new View(RuntimeEnvironment.getApplication());
        navigation.addView(child);
        child.setVisibility(View.INVISIBLE);
        navigation.onPreDraw();
        Assert.assertEquals(View.INVISIBLE, navigation.getVisibility());
        child.setVisibility(View.GONE);
        navigation.onPreDraw();
        Assert.assertEquals(View.GONE, navigation.getVisibility());
        child.setVisibility(View.VISIBLE);
        navigation.onPreDraw();
        Assert.assertEquals(View.VISIBLE, navigation.getVisibility());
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
    public void slowDragOpensOnlyTabUnderFingerOnRelease() {
        Bar bar = bar();
        bar.drag(0, bar.centerX(0), bar.centerY(), bar.centerX(3), bar.centerY());
        Assert.assertEquals(List.of(3), bar.opened);
    }

    @Test
    public void dragOpensNoTabBeforeRelease() {
        Bar bar = bar();
        bar.send(MotionEvent.ACTION_DOWN, 0, bar.centerX(0), bar.centerY());
        bar.send(MotionEvent.ACTION_MOVE, GESTURE_MS, bar.centerX(1), -DRIFT_PX);
        Assert.assertEquals(Collections.emptyList(), bar.opened);
    }

    @Test
    public void dragBackToSelectedTabOpensNothing() {
        Bar bar = bar();
        bar.open(0);
        bar.view.onPreDraw();
        bar.opened.clear();
        bar.send(MotionEvent.ACTION_DOWN, 0, bar.centerX(0), bar.centerY());
        bar.send(MotionEvent.ACTION_MOVE, GESTURE_MS, bar.centerX(1), bar.centerY());
        bar.send(MotionEvent.ACTION_MOVE, GESTURE_MS * 2, bar.centerX(0), bar.centerY());
        bar.send(MotionEvent.ACTION_UP, GESTURE_MS * 3, bar.centerX(0), bar.centerY());
        Assert.assertEquals(Collections.emptyList(), bar.opened);
    }

    @Test
    public void switchingWhileDraggingOpensCrossedTabBeforeRelease() {
        Bar bar = bar();
        bar.open(0);
        bar.view.onPreDraw();
        bar.opened.clear();
        bar.view.setSwitchesWhileDragging(true);
        bar.send(MotionEvent.ACTION_DOWN, 0, bar.centerX(0), bar.centerY());
        bar.send(MotionEvent.ACTION_MOVE, GESTURE_MS, bar.centerX(1), bar.centerY());
        Assert.assertEquals(List.of(1), bar.opened);
        bar.send(MotionEvent.ACTION_MOVE, GESTURE_MS * 2, bar.centerX(2), bar.centerY());
        Assert.assertEquals(List.of(1, 2), bar.opened);
        bar.send(MotionEvent.ACTION_UP, GESTURE_MS * 3, bar.centerX(2), bar.centerY());
        Assert.assertEquals(List.of(1, 2), bar.opened);
    }

    @Test
    public void switchingWhileDraggingSkipsActionItems() {
        Bar bar = bar();
        bar.open(0);
        bar.view.onPreDraw();
        bar.opened.clear();
        bar.view.setSwitchesWhileDragging(true);
        FloatingNavigationView.markAction(bar.row.getChildAt(1), true);
        bar.send(MotionEvent.ACTION_DOWN, 0, bar.centerX(0), bar.centerY());
        bar.send(MotionEvent.ACTION_MOVE, GESTURE_MS, bar.centerX(1), bar.centerY());
        Assert.assertEquals(Collections.emptyList(), bar.opened);
        bar.send(MotionEvent.ACTION_MOVE, GESTURE_MS * 2, bar.centerX(0), bar.centerY());
        bar.send(MotionEvent.ACTION_UP, GESTURE_MS * 3, bar.centerX(0), bar.centerY());
        Assert.assertEquals(Collections.emptyList(), bar.opened);
    }

    @Test
    public void dragAcrossTabsWithoutSwitchingOpensOnlyOnRelease() {
        Bar bar = bar();
        bar.open(0);
        bar.view.onPreDraw();
        bar.opened.clear();
        bar.send(MotionEvent.ACTION_DOWN, 0, bar.centerX(0), bar.centerY());
        bar.send(MotionEvent.ACTION_MOVE, GESTURE_MS, bar.centerX(1), bar.centerY());
        bar.send(MotionEvent.ACTION_MOVE, GESTURE_MS * 2, bar.centerX(2), bar.centerY());
        Assert.assertEquals(Collections.emptyList(), bar.opened);
        bar.send(MotionEvent.ACTION_UP, GESTURE_MS * 3, bar.centerX(2), bar.centerY());
        Assert.assertEquals(List.of(2), bar.opened);
    }

    @Test
    public void switchingWhileDraggingKeepsIndicatorUnderFingerWhenHostSelects() {
        Bar bar = bar();
        bar.open(0);
        bar.view.onPreDraw();
        bar.view.setSwitchesWhileDragging(true);
        bar.send(MotionEvent.ACTION_DOWN, 0, bar.centerX(0), bar.centerY());
        bar.send(MotionEvent.ACTION_MOVE, GESTURE_MS, bar.centerX(2), bar.centerY());
        bar.open(1);
        bar.view.onPreDraw();
        Assert.assertEquals(bar.centerX(2), bar.view.indicatorTarget().centerX(), POSITION_TOLERANCE_PX);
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
    public void releasedDragKeepsIndicatorOnOpenedTabUntilSelectionWaitEnds() {
        Bar bar = bar();
        bar.open(0);
        bar.view.onPreDraw();
        bar.row.getChildAt(2).setOnClickListener((clicked) -> bar.opened.add(2));
        bar.drag(0, bar.centerX(0), bar.centerY(), bar.centerX(2), bar.centerY());
        bar.view.onPreDraw();
        Assert.assertEquals(bar.centerX(2), bar.view.indicatorTarget().centerX(), POSITION_TOLERANCE_PX);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(SELECTION_WAIT_MS, TimeUnit.MILLISECONDS);
        bar.view.onPreDraw();
        Assert.assertEquals(bar.centerX(0), bar.view.indicatorTarget().centerX(), POSITION_TOLERANCE_PX);
    }

    @Test
    public void tapKeepsIndicatorOnTappedTabUntilSelectionWaitEnds() {
        Bar bar = attachedBar();
        bar.open(0);
        bar.view.onPreDraw();
        bar.row.getChildAt(2).setOnClickListener((clicked) -> bar.opened.add(2));
        bar.send(MotionEvent.ACTION_DOWN, 0, bar.centerX(2), bar.centerY());
        bar.send(MotionEvent.ACTION_UP, TAP_MS, bar.centerX(2), bar.centerY());
        bar.view.onPreDraw();
        Assert.assertEquals(bar.centerX(2), bar.view.indicatorTarget().centerX(), POSITION_TOLERANCE_PX);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(SELECTION_WAIT_MS, TimeUnit.MILLISECONDS);
        bar.view.onPreDraw();
        Assert.assertEquals(bar.centerX(0), bar.view.indicatorTarget().centerX(), POSITION_TOLERANCE_PX);
    }

    @Test
    public void tapKeepsIndicatorOnTappedTabWhileHostSelectionFlickers() {
        Bar bar = attachedBar();
        bar.open(0);
        bar.view.onPreDraw();
        bar.send(MotionEvent.ACTION_DOWN, 0, bar.centerX(2), bar.centerY());
        bar.send(MotionEvent.ACTION_UP, TAP_MS, bar.centerX(2), bar.centerY());
        bar.view.onPreDraw();
        bar.open(0);
        bar.view.onPreDraw();
        Assert.assertEquals(bar.centerX(2), bar.view.indicatorTarget().centerX(), POSITION_TOLERANCE_PX);
        bar.open(2);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(SELECTION_WAIT_MS, TimeUnit.MILLISECONDS);
        bar.view.onPreDraw();
        Assert.assertEquals(bar.centerX(2), bar.view.indicatorTarget().centerX(), POSITION_TOLERANCE_PX);
    }

    @Test
    public void hostTabRipplesAreMadeTransparent() {
        Bar bar = attachedBar();
        RecordingRipple ripple = new RecordingRipple();
        bar.row.getChildAt(1).setBackground(ripple);
        bar.view.onPreDraw();
        Assert.assertEquals(Color.TRANSPARENT, ripple.color.getDefaultColor());
    }

    @Test
    public void dragAcrossTabsTicks() {
        Bar bar = bar();
        bar.send(MotionEvent.ACTION_DOWN, 0, bar.centerX(0), bar.centerY());
        Assert.assertEquals(NO_HAPTIC_FEEDBACK, Shadows.shadowOf(bar.view).lastHapticFeedbackPerformed());
        bar.send(MotionEvent.ACTION_MOVE, GESTURE_MS, bar.centerX(1), bar.centerY());
        Assert.assertEquals(HapticFeedbackConstants.CLOCK_TICK,
                Shadows.shadowOf(bar.view).lastHapticFeedbackPerformed());
    }

    @Test
    public void weightedRowSizesEachTabToItsOwnContent() {
        Bar bar = bar();
        bar.row.getChildAt(2).setMinimumWidth(WIDE_TAB_PX);
        bar.layoutAgain(SHORT_BAR_HEIGHT_PX);
        Assert.assertTrue(bar.row.getChildAt(2).getWidth() >= WIDE_TAB_PX);
        Assert.assertTrue(bar.row.getChildAt(0).getWidth() < WIDE_TAB_PX);
        Assert.assertTrue(bar.row.getWidth() < BAR_WIDTH_PX);
    }

    @Test
    public void rowWithoutWeightsFitsItsWidestTabInEverySlot() {
        Bar bar = bar();
        for (int index = 0; index < TAB_COUNT; index++) {
            bar.row.getChildAt(index)
                .setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.MATCH_PARENT));
        }
        bar.row.getChildAt(2).setMinimumWidth(WIDE_TAB_PX);
        bar.layoutAgain();
        Assert.assertTrue(bar.row.getWidth() >= Math.min(BAR_WIDTH_PX, TAB_COUNT * WIDE_TAB_PX));
    }

    @Test
    public void tabsAreAtLeastAsWideAsTheRoundPill() {
        Bar bar = bar();
        bar.layoutAgain(SHORT_BAR_HEIGHT_PX);
        final int narrow = bar.row.getChildAt(0).getWidth();
        bar.layoutAgain(2 * SHORT_BAR_HEIGHT_PX);
        Assert.assertTrue(bar.row.getChildAt(0).getWidth() > narrow);
    }

    @Test
    public void labelledTabsKeepRoomAroundShortLabels() {
        Bar bar = bar();
        bar.layoutAgain(LOW_BAR_HEIGHT_PX);
        Assert.assertTrue(bar.row.getChildAt(0).getWidth() >= LABELLED_TAB_WIDTH_PX);
        Assert.assertTrue(bar.row.getWidth() < BAR_WIDTH_PX);
    }

    @Test
    public void labelledBarIsAtLeastTheStandardHeight() {
        Bar bar = bar();
        bar.view.measure(View.MeasureSpec.makeMeasureSpec(BAR_WIDTH_PX, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(BAR_HEIGHT_PX, View.MeasureSpec.AT_MOST));
        Assert.assertEquals(LABELLED_BAR_HEIGHT_PX, bar.row.getMeasuredHeight());
    }

    @Test
    public void rowKeepsItsOwnHeightInsideTallerBar() {
        Bar bar = bar();
        bar.row.getChildAt(0).setMinimumHeight(LOW_BAR_HEIGHT_PX);
        for (int pass = 0; pass < 2; pass++) {
            bar.view.measure(View.MeasureSpec.makeMeasureSpec(BAR_WIDTH_PX, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(BAR_HEIGHT_PX, View.MeasureSpec.AT_MOST));
            Assert.assertEquals(LABELLED_BAR_HEIGHT_PX, bar.row.getMeasuredHeight());
            Assert.assertEquals(LABELLED_BAR_HEIGHT_PX - LOW_BAR_HEIGHT_PX,
                    bar.row.getPaddingTop() + bar.row.getPaddingBottom());
        }
    }

    @Test
    public void rowWithFixedHeightKeepsThatHeightInsideTallerBar() {
        Bar bar = bar();
        bar.row.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, LOW_BAR_HEIGHT_PX));
        bar.view.measure(View.MeasureSpec.makeMeasureSpec(BAR_WIDTH_PX, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(BAR_HEIGHT_PX, View.MeasureSpec.AT_MOST));
        Assert.assertEquals(LABELLED_BAR_HEIGHT_PX - LOW_BAR_HEIGHT_PX,
                bar.row.getPaddingTop() + bar.row.getPaddingBottom());
    }

    @Test
    public void rowCenteringSurvivesHostChangingOnePaddingSide() {
        Bar bar = bar();
        bar.row.getChildAt(0).setMinimumHeight(LOW_BAR_HEIGHT_PX);
        final int widthSpec = View.MeasureSpec.makeMeasureSpec(BAR_WIDTH_PX, View.MeasureSpec.EXACTLY);
        final int heightSpec = View.MeasureSpec.makeMeasureSpec(BAR_HEIGHT_PX, View.MeasureSpec.AT_MOST);
        bar.view.measure(widthSpec, heightSpec);
        final int top = bar.row.getPaddingTop();
        bar.row.setPadding(0, top, 0, 0);
        bar.view.measure(widthSpec, heightSpec);
        bar.view.measure(widthSpec, heightSpec);
        Assert.assertEquals(top, bar.row.getPaddingTop());
    }

    @Test
    public void rowWithoutTabsKeepsTheFullWidth() {
        FloatingNavigationView view = new FloatingNavigationView(RuntimeEnvironment.getApplication(), null);
        LinearLayout row = new LinearLayout(RuntimeEnvironment.getApplication());
        view.addView(row);
        view.measure(View.MeasureSpec.makeMeasureSpec(BAR_WIDTH_PX, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(BAR_HEIGHT_PX, View.MeasureSpec.EXACTLY));
        Assert.assertEquals(BAR_WIDTH_PX, row.getMeasuredWidth());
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
    public void longPressLeavesIndicatorOnSelectedTab() {
        Bar bar = attachedBar();
        bar.open(0);
        bar.view.onPreDraw();
        bar.row.getChildAt(2).setOnLongClickListener((pressed) -> true);
        final long heldMs = ViewConfiguration.getLongPressTimeout() + LONG_PRESS_MARGIN_MS;
        bar.send(MotionEvent.ACTION_DOWN, 0, bar.centerX(2), bar.centerY());
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(heldMs, TimeUnit.MILLISECONDS);
        bar.send(MotionEvent.ACTION_UP, heldMs, bar.centerX(2), bar.centerY());
        bar.view.onPreDraw();
        Assert.assertEquals(bar.centerX(0), bar.view.indicatorTarget().centerX(), POSITION_TOLERANCE_PX);
    }

    @Test
    public void accessibilityClickOpensTab() {
        Bar bar = bar();
        bar.row.getChildAt(2).performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null);
        Assert.assertEquals(List.of(2), bar.opened);
    }

    private static FrameLayout badgedTab() {
        FrameLayout tab = new FrameLayout(RuntimeEnvironment.getApplication());
        tab.addView(new View(RuntimeEnvironment.getApplication()),
                new FrameLayout.LayoutParams(LABELLED_TAB_WIDTH_PX, SIZE_PX));
        View badge = new View(RuntimeEnvironment.getApplication());
        badge.setId(BADGE_ID);
        FrameLayout.LayoutParams badgeParams = new FrameLayout.LayoutParams(SIZE_PX, SIZE_PX);
        badgeParams.leftMargin = LABELLED_TAB_WIDTH_PX;
        tab.addView(badge, badgeParams);
        return tab;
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

    private static final class RecordingRipple extends RippleDrawable {

        ColorStateList color;

        RecordingRipple() {
            super(ColorStateList.valueOf(Color.WHITE), null, null);
        }

        @Override
        public void setColor(ColorStateList color) {
            this.color = color;
            super.setColor(color);
        }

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
            layoutAgain(BAR_HEIGHT_PX);
        }

        void layoutAgain(int height) {
            this.view.measure(View.MeasureSpec.makeMeasureSpec(BAR_WIDTH_PX, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            this.view.layout(0, 0, BAR_WIDTH_PX, height);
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

    private static final class EdgeRecorder extends Canvas {

        Paint paint;

        @Override
        public void drawPath(Path path, Paint paint) {
            this.paint = new Paint(paint);
        }

    }

}
