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

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public class FloatingNavigationViewTest {

    private static final int TINT_ALPHA = 150;

    private static final int FALLBACK_ALPHA = 224;

    private static final int BLUR_DP = 7;

    private static final int SIZE_PX = 100;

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

}
