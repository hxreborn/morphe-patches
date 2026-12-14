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
package app.hxreborn.extension.outlook.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import android.app.Activity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class ContentReserveTest {

    private static final int HOLDER_WIDTH = 400;

    private static final int HOLDER_HEIGHT = 800;

    private static final int STRIP_HEIGHT = 100;

    private static final int LIST_PADDING = 8;

    private static final int RESERVE = 120;

    @Test
    public void listReachingTheBottomGainsPaddingAndDrawsBehindTheBar() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout holder = holder(activity);
        ScrollView list = list(activity, HOLDER_HEIGHT);
        holder.addView(list);
        layOut(holder);
        ContentReserve content = new ContentReserve(holder);

        content.reserve(RESERVE);
        content.apply();

        assertEquals(LIST_PADDING + RESERVE, list.getPaddingBottom());
        assertFalse(list.getClipToPadding());
    }

    @Test
    public void releasingTheReserveRestoresTheListPadding() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout holder = holder(activity);
        ScrollView list = list(activity, HOLDER_HEIGHT);
        holder.addView(list);
        layOut(holder);
        ContentReserve content = new ContentReserve(holder);
        content.reserve(RESERVE);
        content.apply();

        content.reserve(0);
        content.apply();

        assertEquals(LIST_PADDING, list.getPaddingBottom());
    }

    @Test
    public void listEndingAboveTheBottomKeepsItsPadding() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout holder = holder(activity);
        ScrollView strip = list(activity, STRIP_HEIGHT);
        holder.addView(strip);
        layOut(holder);
        ContentReserve content = new ContentReserve(holder);

        content.reserve(RESERVE);
        content.apply();

        assertEquals(LIST_PADDING, strip.getPaddingBottom());
    }

    @Test
    public void listNestedInsideAContainerIsFound() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout holder = holder(activity);
        LinearLayout container = new LinearLayout(activity);
        ScrollView list = list(activity, HOLDER_HEIGHT);
        container.addView(list);
        holder.addView(container);
        layOut(holder);
        ContentReserve content = new ContentReserve(holder);

        content.reserve(RESERVE);
        content.apply();

        assertEquals(LIST_PADDING + RESERVE, list.getPaddingBottom());
    }

    @Test
    public void hiddenListKeepsItsPadding() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout holder = holder(activity);
        ScrollView list = list(activity, HOLDER_HEIGHT);
        list.setVisibility(View.GONE);
        holder.addView(list);
        layOut(holder);
        ContentReserve content = new ContentReserve(holder);

        content.reserve(RESERVE);
        content.apply();

        assertEquals(LIST_PADDING, list.getPaddingBottom());
    }

    private static FrameLayout holder(Activity activity) {
        return new FrameLayout(activity);
    }

    private static ScrollView list(Activity activity, int height) {
        ScrollView list = new ScrollView(activity);
        list.setPadding(0, 0, 0, LIST_PADDING);
        list.setLayoutParams(new FrameLayout.LayoutParams(HOLDER_WIDTH, height));
        return list;
    }

    private static void layOut(FrameLayout holder) {
        holder.measure(View.MeasureSpec.makeMeasureSpec(HOLDER_WIDTH, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(HOLDER_HEIGHT, View.MeasureSpec.EXACTLY));
        holder.layout(0, 0, HOLDER_WIDTH, HOLDER_HEIGHT);
    }

}
