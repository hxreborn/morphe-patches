/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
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
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */
package app.hxreborn.extension.shared.patchesmenu;

import java.time.Duration;

import android.app.Activity;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public class LargeTopAppBarTest {

    private static final String TITLE = "About";

    private static final long TRANSITION_SETTLE_MS = 400L;

    private final Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

    private final SettingsStyle style = new SettingsStyle(this.activity, false, android.R.color.black,
            android.R.color.black, android.R.color.black, android.R.color.black, android.R.color.black) {
        @Override
        protected int backIconResource() {
            return 0;
        }
    };

    private View page(LargeTopAppBar bar) {
        LinearLayout page = MenuLayout.createColumn(this.activity);
        page.addView(bar.pinnedRow());
        page.addView(bar.wrapWithLargeTitle(new LinearLayout(this.activity)));
        return page;
    }

    private LargeTopAppBar bar() {
        return this.style.largeTopAppBar(TITLE, () -> {
        }, null);
    }

    @Test
    public void pageChangeAnimationStillRunsWithTheBarInsideThePage() {
        FrameLayout container = new FrameLayout(this.activity);
        View screen = new View(this.activity);
        container.addView(screen);
        this.activity.setContentView(container);
        View page = page(bar());
        MenuPages pages = new MenuPages();

        pages.open(container, page);

        Assertions.assertThat(container.getChildCount()).isEqualTo(2);
        Assertions.assertThat(page.getAlpha()).isEqualTo(0f);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(TRANSITION_SETTLE_MS));
        Assertions.assertThat(container.getChildCount()).isEqualTo(1);
        Assertions.assertThat(container.getChildAt(0)).isSameAs(page);
        Assertions.assertThat(page.getAlpha()).isEqualTo(1f);
        Assertions.assertThat(page.getTranslationX()).isEqualTo(0f);
    }

    @Test
    public void wrapWithLargeTitleMovesTheLargeTitleToTheNewWrapper() {
        LargeTopAppBar bar = bar();
        LinearLayout first = bar.wrapWithLargeTitle(new LinearLayout(this.activity));

        LinearLayout second = bar.wrapWithLargeTitle(new LinearLayout(this.activity));

        Assertions.assertThat(first.getChildCount()).isEqualTo(1);
        Assertions.assertThat(second.getChildCount()).isEqualTo(2);
        Assertions.assertThat(second.getChildAt(0)).isInstanceOf(TextView.class);
    }

    @Test
    public void weightedContentIsClippedInAColumnThatStartsWithoutClipping() {
        LinearLayout column = MenuLayout.createColumn(this.activity);
        column.setClipChildren(false);

        MenuLayout.addWeightedContent(column, new View(this.activity));

        Assertions.assertThat(column.getClipChildren()).isTrue();
    }

    @Test
    public void searchFieldEndsWhereTheCardsEnd() {
        LargeTopAppBar bar = bar();
        bar.addAction(new View(this.activity), new View(this.activity));
        View field = new View(this.activity);

        bar.showSearchField(field);

        int endMargin = ((LinearLayout.LayoutParams) field.getLayoutParams()).getMarginEnd();
        Assertions.assertThat(bar.pinnedRow().getPaddingEnd() + endMargin)
            .isEqualTo(this.style.dp(SettingsStyle.SCREEN_INSET_DP));
    }

}
