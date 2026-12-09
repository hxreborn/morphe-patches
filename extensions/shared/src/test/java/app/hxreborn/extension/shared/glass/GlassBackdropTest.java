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

import android.content.Context;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.webkit.WebView;
import android.widget.FrameLayout;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 31, 33 })
public class GlassBackdropTest {

    @Test
    public void blurPageWithoutSurfaces() {
        Assert.assertTrue(GlassBackdrop.canBlur(page(new View(context()))));
    }

    @Test
    public void skipBlurOverNestedSurfaceView() {
        Assert.assertFalse(GlassBackdrop.canBlur(page(page(new SurfaceView(context())))));
    }

    @Test
    public void skipBlurOverTextureView() {
        Assert.assertFalse(GlassBackdrop.canBlur(page(new TextureView(context()))));
    }

    @Test
    @Config(sdk = 34)
    public void blurOverSurfaceViewFromAndroid14() {
        Assert.assertTrue(GlassBackdrop.canBlur(page(new SurfaceView(context()))));
    }

    @Test
    @Config(sdk = { 33, 34 })
    public void blurOverWebViewByDefault() {
        Assert.assertTrue(GlassBackdrop.canBlur(page(page(new WebView(context())))));
    }

    private static Context context() {
        return RuntimeEnvironment.getApplication();
    }

    private static FrameLayout page(View child) {
        FrameLayout page = new FrameLayout(context());
        page.addView(child);
        return page;
    }

}
