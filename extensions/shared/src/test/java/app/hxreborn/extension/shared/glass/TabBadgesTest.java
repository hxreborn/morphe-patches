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
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class TabBadgesTest {

    private static final int BADGE_ID = 0x7f0b0001;

    private static final int OTHER_ID = 0x7f0b0002;

    private static final int SIZE_PX = 100;

    private final TabBadges badges = new TabBadges();

    private final Canvas canvas = new Canvas(Bitmap.createBitmap(SIZE_PX, SIZE_PX, Bitmap.Config.ARGB_8888));

    private FrameLayout bar;

    private FrameLayout tab;

    private CountingBadge badge;

    @Before
    public void attachTabWithBadge() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        this.bar = new FrameLayout(activity);
        this.tab = new FrameLayout(activity);
        this.badge = new CountingBadge(activity);
        this.badge.setId(BADGE_ID);
        this.tab.addView(this.badge);
        this.bar.addView(this.tab);
        activity.setContentView(this.bar);
        this.badge.draws = 0;
    }

    @Test
    public void drawNoBadgeWhenHostSetsNoId() {
        this.badges.draw(this.canvas, this.bar, this.tab, 0);

        Assert.assertEquals(0, this.badge.draws);
    }

    @Test
    public void drawShownBadgeOnce() {
        this.badges.draw(this.canvas, this.bar, this.tab, BADGE_ID);

        Assert.assertEquals(1, this.badge.draws);
    }

    @Test
    public void skipTabWithoutBadge() {
        this.badges.draw(this.canvas, this.bar, this.tab, OTHER_ID);

        Assert.assertEquals(0, this.badge.draws);
    }

    @Test
    public void skipHiddenBadge() {
        this.badge.setVisibility(View.INVISIBLE);

        this.badges.draw(this.canvas, this.bar, this.tab, BADGE_ID);

        Assert.assertEquals(0, this.badge.draws);
    }

    @Test
    public void skipTransparentBadge() {
        this.badge.setAlpha(0f);

        this.badges.draw(this.canvas, this.bar, this.tab, BADGE_ID);

        Assert.assertEquals(0, this.badge.draws);
    }

    @Test
    public void skipTabRemovedFromBar() {
        this.bar.removeView(this.tab);

        this.badges.draw(this.canvas, this.bar, this.tab, BADGE_ID);

        Assert.assertEquals(0, this.badge.draws);
    }

    private static final class CountingBadge extends TextView {

        private int draws;

        private CountingBadge(Context context) {
            super(context);
        }

        @Override
        public void draw(Canvas canvas) {
            this.draws++;
            super.draw(canvas);
        }

    }

}
