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
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 31, 34 })
public class GlassSurfaceTest {

    private static final int BLUR_DP = 7;

    private static final int SIZE_PX = 100;

    private static final float MOVED_PX = 20f;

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

}
