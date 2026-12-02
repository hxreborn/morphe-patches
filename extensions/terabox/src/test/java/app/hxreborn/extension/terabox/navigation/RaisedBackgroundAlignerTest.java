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
package app.hxreborn.extension.terabox.navigation;

import android.view.View;
import android.widget.FrameLayout;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 })
public final class RaisedBackgroundAlignerTest {

    private static final int BAR_WIDTH = 1080;

    private static final int BAR_HEIGHT = 170;

    private FrameLayout tabBar;

    private View background;

    private View teraAiTab;

    private RaisedBackgroundAligner aligner;

    @Before
    public void createTabBar() {
        this.tabBar = new FrameLayout(RuntimeEnvironment.getApplication());
        this.background = new View(RuntimeEnvironment.getApplication());
        this.teraAiTab = new View(RuntimeEnvironment.getApplication());
        this.tabBar.addView(this.background, new FrameLayout.LayoutParams(0, BAR_HEIGHT));
        this.tabBar.addView(this.teraAiTab);
        this.tabBar.layout(0, 0, BAR_WIDTH, BAR_HEIGHT);
        this.aligner = new RaisedBackgroundAligner(this.background, this.teraAiTab);
    }

    @Test
    public void keepsCenteredTeraAiBackgroundInPlace() {
        alignWithTeraAiAt(432, 648);

        Assert.assertEquals(0f, this.background.getTranslationX(), 0f);
        Assert.assertEquals(0, this.background.getLayoutParams().width);
    }

    @Test
    public void movesRaisedBackgroundUnderOffCenterTeraAi() {
        alignWithTeraAiAt(540, 810);

        Assert.assertEquals(135f, this.background.getTranslationX(), 0f);
        Assert.assertEquals(BAR_WIDTH + 540, this.background.getLayoutParams().width);
    }

    @Test
    public void movesRaisedBackgroundLeftOfCenter() {
        alignWithTeraAiAt(270, 540);

        Assert.assertEquals(-135f, this.background.getTranslationX(), 0f);
        Assert.assertEquals(BAR_WIDTH + 540, this.background.getLayoutParams().width);
    }

    @Test
    public void restoresBackgroundWhenTeraAiIsHidden() {
        alignWithTeraAiAt(540, 810);
        this.teraAiTab.setVisibility(View.GONE);

        alignWithTeraAiAt(540, 810);

        Assert.assertEquals(0f, this.background.getTranslationX(), 0f);
        Assert.assertEquals(0, this.background.getLayoutParams().width);
    }

    private void alignWithTeraAiAt(int left, int right) {
        this.teraAiTab.layout(left, 0, right, BAR_HEIGHT);
        this.aligner.onLayoutChange(this.tabBar, 0, 0, BAR_WIDTH, BAR_HEIGHT, 0, 0, BAR_WIDTH, BAR_HEIGHT);
        ShadowLooper.idleMainLooper();
    }

}
