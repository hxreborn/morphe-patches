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

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

import app.hxreborn.extension.shared.dimensions.Dimensions;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 31, 34 })
public class GlassSurfaceTest {

    private static final int BLUR_DP = 7;

    private static final int SIZE_PX = 100;

    private static final float MOVED_PX = 20f;

    private static final int DARK_OUTLINE = 0x33FFFFFF;

    private static final int LIGHT_OUTLINE = 0x1F000000;

    private ActivityController<Activity> controller;

    private GlassSurface surface;

    private FrameLayout source;

    private View content;

    private View header;

    private View bar;

    @Before
    public void attachPage() {
        this.controller = Robolectric.buildActivity(Activity.class).create();
        Activity activity = this.controller.get();
        FrameLayout page = new FrameLayout(activity);
        this.source = new FrameLayout(activity);
        this.content = new View(activity);
        this.header = new View(activity);
        this.source.addView(this.content, strip(Gravity.BOTTOM));
        this.source.addView(this.header, strip(Gravity.TOP));
        this.bar = new View(activity);
        page.addView(this.source);
        page.addView(this.bar, strip(Gravity.BOTTOM));
        activity.setContentView(page);
        this.controller.start().resume().visible();
        showWindow(true);
        this.surface = new GlassSurface(activity, BLUR_DP);
        drawSource();
    }

    @Test
    public void keepStillBackdrop() {
        Assert.assertFalse(this.surface.backdropNeedsRedraw(this.source, this.bar));
    }

    @Test
    public void redrawWhenContentBehindChanges() {
        this.content.invalidate();
        Assert.assertTrue(this.surface.backdropNeedsRedraw(this.source, this.bar));
    }

    @Test
    public void keepBackdropWhenChangeIsAwayFromBar() {
        this.header.invalidate();
        Assert.assertFalse(this.surface.backdropNeedsRedraw(this.source, this.bar));
    }

    @Test
    public void redrawWhenContentBehindIsHidden() {
        this.content.setVisibility(View.INVISIBLE);
        Assert.assertTrue(this.surface.backdropNeedsRedraw(this.source, this.bar));
    }

    @Test
    public void redrawWhenBarMoves() {
        Assert.assertFalse(this.surface.backdropNeedsRedraw(this.source, this.bar));
        this.bar.setTranslationY(MOVED_PX);
        Assert.assertTrue(this.surface.backdropNeedsRedraw(this.source, this.bar));
    }

    @Test
    public void redrawWhenContentBehindMovesBesideChangeAwayFromBar() {
        Assert.assertFalse(this.surface.backdropNeedsRedraw(this.source, this.bar));
        this.content.setTranslationX(MOVED_PX);
        draw(this.content);
        this.header.invalidate();
        Assert.assertTrue(this.surface.backdropNeedsRedraw(this.source, this.bar));
    }

    @Test
    public void keepBackdropWhileOnlyChangeAwayFromBarRepeats() {
        this.header.invalidate();
        Assert.assertFalse(this.surface.backdropNeedsRedraw(this.source, this.bar));
        drawSource();
        this.header.invalidate();
        Assert.assertFalse(this.surface.backdropNeedsRedraw(this.source, this.bar));
    }

    @Test
    public void skipRedrawWhileWindowIsHidden() {
        showWindow(false);
        this.content.invalidate();
        Assert.assertFalse(this.surface.backdropNeedsRedraw(this.source, this.bar));
    }

    @Test
    public void skipRedrawWithoutBlur() {
        GlassSurface flat = new GlassSurface(this.controller.get(), 0);
        this.content.invalidate();
        Assert.assertFalse(flat.backdropNeedsRedraw(this.source, this.bar));
    }

    @Test
    public void outlineStrokesThePlainEdgeInItsColour() {
        PaintRecorder canvas = drawMaterialEdge();
        Assert.assertEquals(LIGHT_OUTLINE, canvas.paint.getColor());
        Assert.assertEquals(Paint.Style.STROKE, canvas.paint.getStyle());
        Assert.assertNull(canvas.paint.getShader());
        Assert.assertEquals(Dimensions.dpExact(RuntimeEnvironment.getApplication(), 1f), canvas.paint.getStrokeWidth(),
                0f);
    }

    @Test
    public void outlineTakesTheTabTintSoForceDarkKeepsItsColour() {
        PaintRecorder canvas = drawMaterialEdge();
        Assert.assertNotNull(canvas.paint.getColorFilter());
        Assert.assertEquals(FloatingNavigationView.tabTint(LIGHT_OUTLINE), canvas.paint.getColorFilter());
    }

    @Test
    public void glassStyleAfterMaterialKeepsTheGlassEdge() {
        GlassSurface glass = new GlassSurface(this.controller.get(), BLUR_DP);
        glass.setSize(SIZE_PX, SIZE_PX);
        glass.setMaterial(true);
        glass.setMaterial(false);
        PaintRecorder canvas = new PaintRecorder();
        glass.drawEdge(canvas);
        Assert.assertNotNull(canvas.paint.getShader());
    }

    @Test
    public void surfaceStartsWithTheGlassEdge() {
        this.surface.setSize(SIZE_PX, SIZE_PX);
        PaintRecorder canvas = new PaintRecorder();
        this.surface.drawEdge(canvas);
        Assert.assertNotNull(canvas.paint.getShader());
    }

    @Test
    @Config(qualifiers = "night")
    public void darkSurfaceOutlinesInWhiteAtTwentyPercent() {
        PaintRecorder canvas = drawMaterialEdge();
        Assert.assertEquals(DARK_OUTLINE, canvas.paint.getColor());
        Assert.assertEquals(FloatingNavigationView.tabTint(DARK_OUTLINE), canvas.paint.getColorFilter());
    }

    private PaintRecorder drawMaterialEdge() {
        GlassSurface outlined = new GlassSurface(this.controller.get(), BLUR_DP);
        outlined.setSize(SIZE_PX, SIZE_PX);
        outlined.setMaterial(true);
        PaintRecorder canvas = new PaintRecorder();
        outlined.drawEdge(canvas);
        return canvas;
    }

    @Test
    public void noBlurDropsTheBackdropAndBlurBringsItBack() {
        Assert.assertTrue(this.surface.blursBackdrop());
        this.surface.setBlurStrengthDp(0);
        Assert.assertFalse(this.surface.blursBackdrop());
        this.surface.setBlurStrengthDp(BLUR_DP);
        Assert.assertTrue(this.surface.blursBackdrop());
    }

    private static FrameLayout.LayoutParams strip(int gravity) {
        return new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, SIZE_PX, gravity);
    }

    private void showWindow(boolean visible) {
        ReflectionHelpers.callInstanceMethod(this.bar.getRootView().getParent(), "dispatchAppVisibility",
                ReflectionHelpers.ClassParameter.from(boolean.class, visible));
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private void drawSource() {
        draw(this.source);
    }

    private static void draw(View view) {
        view.draw(new Canvas(Bitmap.createBitmap(SIZE_PX, SIZE_PX, Bitmap.Config.ARGB_8888)));
    }

    @Test
    public void untintedOutlinedSurfaceFillsWithTheWindowColour() {
        GlassSurface outlined = new GlassSurface(this.controller.get(), 0);
        outlined.setSize(SIZE_PX, SIZE_PX);
        outlined.setMaterial(true);
        outlined.resolveBackdropColor(this.bar);
        ColorRecorder canvas = new ColorRecorder();
        outlined.drawBehind(canvas, null, this.bar);
        Assert.assertEquals(255, Color.alpha(canvas.color));
    }

    @Test
    public void untintedMaterialLensFillsOpaque() {
        GlassSurface outlined = new GlassSurface(this.controller.get(), 0);
        outlined.setSize(SIZE_PX, SIZE_PX);
        outlined.setMaterial(true);
        outlined.resolveBackdropColor(this.bar);
        ColorRecorder canvas = new ColorRecorder();
        outlined.drawInLens(canvas, new RectF(0, 0, SIZE_PX / 2f, SIZE_PX), 1f);
        Assert.assertEquals(255, Color.alpha(canvas.color));
    }

    @Test
    public void untintedGlassSurfaceDrawsNoFill() {
        GlassSurface glass = new GlassSurface(this.controller.get(), 0);
        glass.setSize(SIZE_PX, SIZE_PX);
        glass.resolveBackdropColor(this.bar);
        ColorRecorder canvas = new ColorRecorder();
        glass.drawBehind(canvas, null, this.bar);
        Assert.assertEquals(0, canvas.color);
    }

    private static final class ColorRecorder extends Canvas {

        private int color;

        @Override
        public void drawColor(int color) {
            this.color = color;
        }

    }

    private static final class PaintRecorder extends Canvas {

        Paint paint;

        @Override
        public void drawPath(Path path, Paint paint) {
            this.paint = new Paint(paint);
        }

    }

}
