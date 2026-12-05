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
package app.hxreborn.extension.viber.navigation;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public class BottomSpaceTest {

    private static final int FAB_CONTAINER_ID = 0x7f0b0001;

    private static final int BAR_HEIGHT = 120;

    private static final int BAR_MARGIN = 40;

    private static final int LIST_PADDING = 12;

    private final Context context = RuntimeEnvironment.getApplication();

    @Test
    public void padScrollingListByBarHeightAndMargin() {
        FrameLayout root = new FrameLayout(this.context);
        FrameLayout page = new FrameLayout(this.context);
        ScrollingFrame list = new ScrollingFrame(this.context);
        list.setPadding(0, 0, 0, LIST_PADDING);
        page.addView(list);
        root.addView(page);

        layOut(root, glass(root)).onGlobalLayout();

        Assert.assertEquals(LIST_PADDING + BAR_HEIGHT + BAR_MARGIN, list.getPaddingBottom());
        Assert.assertFalse(list.getClipToPadding());
    }

    @Test
    public void liftFloatingButtonsAboveBar() {
        FrameLayout root = new FrameLayout(this.context);
        FrameLayout fabs = new FrameLayout(this.context);
        fabs.setId(FAB_CONTAINER_ID);
        root.addView(fabs);

        layOut(root, glass(root)).onGlobalLayout();

        Assert.assertEquals(BAR_HEIGHT + BAR_MARGIN, fabs.getPaddingBottom());
    }

    @Test
    public void leaveStaticPageUnpadded() {
        FrameLayout root = new FrameLayout(this.context);
        FrameLayout page = new FrameLayout(this.context);
        root.addView(page);

        layOut(root, glass(root)).onGlobalLayout();

        Assert.assertEquals(0, page.getPaddingBottom());
    }

    @Test
    public void padListOnceAcrossLayouts() {
        FrameLayout root = new FrameLayout(this.context);
        ScrollingFrame list = new ScrollingFrame(this.context);
        root.addView(list);
        BottomSpace space = layOut(root, glass(root));

        space.onGlobalLayout();
        space.onGlobalLayout();

        Assert.assertEquals(BAR_HEIGHT + BAR_MARGIN, list.getPaddingBottom());
    }

    private View glass(FrameLayout root) {
        View glass = new View(this.context);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, BAR_HEIGHT);
        params.bottomMargin = BAR_MARGIN;
        root.addView(glass, params);
        return glass;
    }

    private static BottomSpace layOut(FrameLayout root, View glass) {
        glass.layout(0, 0, 0, BAR_HEIGHT);
        return new BottomSpace(glass, root, FAB_CONTAINER_ID);
    }

    private static final class ScrollingFrame extends FrameLayout {

        ScrollingFrame(Context context) {
            super(context);
        }

        @Override
        public boolean canScrollVertically(int direction) {
            return true;
        }

    }

}
