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
package app.hxreborn.extension.proton.floatingbar;

import java.time.Duration;

import android.app.Activity;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.annotation.RealObject;
import org.robolectric.util.ReflectionHelpers;

import app.hxreborn.extension.proton.theme.PatchesTheme;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = { NavigationOverlayTest.PlainBar.class, NavigationOverlayTest.Placeholder.class })
public final class NavigationOverlayTest {

    private static final Duration FRAME = Duration.ofMillis(20);

    private static final int FRAMES_TO_SETTLE = 5;

    private static final int FRAMES_TO_SLIDE = 20;

    private static final int BAR_HEIGHT_PX = 100;

    private NavigationOverlay overlay;

    private View shield;

    @Before
    public void attachOverlay() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout content = activity.findViewById(android.R.id.content);
        content.addView(new FrameLayout(activity));
        this.overlay = NavigationOverlay.attach(activity, null);
        this.shield = content.getChildAt(content.getChildCount() - 1);
        idleFrames(FRAMES_TO_SETTLE);
    }

    @After
    public void resetState() {
        Placeholder.attached = false;
        FloatingNavigationBar.setSheetVisible(false);
    }

    @Test
    public void slidesBarOutWhenSheetOpens() {
        // given
        Placeholder.attached = true;
        idleFrames(FRAMES_TO_SETTLE);

        // when
        FloatingNavigationBar.setSheetVisible(true);
        this.overlay.onPreDraw();
        idleFrames(1);

        // then
        Assert.assertEquals(View.VISIBLE, this.shield.getVisibility());
        idleFrames(FRAMES_TO_SLIDE);
        Assert.assertTrue(this.shield.getTranslationY() > 0f);
        Assert.assertEquals(this.shield.getHeight(), this.shield.getTranslationY(), 0f);
    }

    private static void idleFrames(int frames) {
        for (int frame = 0; frame < frames; frame++) {
            Shadows.shadowOf(Looper.getMainLooper()).idleFor(FRAME);
        }
    }

    @Implements(NavigationOverlay.class)
    public static final class PlainBar {

        @RealObject
        private NavigationOverlay overlay;

        @Implementation
        protected void inflateBar(BarTabs tabs) {
            FrameLayout shield = ReflectionHelpers.getField(this.overlay, "shield");
            View bar = new View(shield.getContext());
            shield.addView(bar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, BAR_HEIGHT_PX));
            ReflectionHelpers.setField(this.overlay, "bar", bar);
            ReflectionHelpers.setField(this.overlay, "nightMode", PatchesTheme.uiNightMode());
        }

    }

    @Implements(PlaceholderProbe.class)
    public static final class Placeholder {

        private static boolean attached;

        @Implementation
        protected static boolean isPlaceholderAttached() {
            return attached;
        }

    }

}