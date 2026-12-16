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
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 31, 34 })
public class ActionButtonGlassTest {

    private static final int BLUR_DP = 7;

    private static final int TINT_ALPHA = 120;

    private static final int SIZE_PX = 100;

    private Activity activity;

    @Before
    public void createActivity() {
        this.activity = Robolectric.buildActivity(Activity.class).create().get();
    }

    @Test
    public void liquidGlassButtonBlursAndDrawsTheGlassEdge() {
        ActionButtonGlass button = button(BarStyle.LIQUID_GLASS);
        Assert.assertTrue(button.glassSurface().blursBackdrop());
        Assert.assertNotNull(drawEdge(button).paint.getShader());
    }

    @Test
    public void materialButtonDropsBlurAndDrawsThePlainOutline() {
        ActionButtonGlass button = button(BarStyle.MATERIAL_3);
        Assert.assertFalse(button.glassSurface().blursBackdrop());
        PaintRecorder canvas = drawEdge(button);
        Assert.assertNull(canvas.paint.getShader());
        Assert.assertEquals(Paint.Style.STROKE, canvas.paint.getStyle());
    }

    private ActionButtonGlass button(BarStyle style) {
        return new ActionButtonGlass(this.activity, null, null, BLUR_DP, TINT_ALPHA, style);
    }

    private static PaintRecorder drawEdge(ActionButtonGlass button) {
        GlassSurface surface = button.glassSurface();
        surface.setSize(SIZE_PX, SIZE_PX);
        PaintRecorder canvas = new PaintRecorder();
        surface.drawEdge(canvas);
        return canvas;
    }

    private static final class PaintRecorder extends Canvas {

        Paint paint;

        @Override
        public void drawPath(Path path, Paint paint) {
            this.paint = new Paint(paint);
        }

    }

}
