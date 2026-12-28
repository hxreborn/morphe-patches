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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.util.function.Predicate;

import android.app.Activity;
import android.app.Dialog;
import android.content.pm.ApplicationInfo;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public final class LargeTopAppBarPageTest {

    private static final String TITLE = "Patch status";

    private static final String LONG_TITLE_LINE = "A very long page title that needs more than one line to be shown in full ";

    private static final int LONG_TITLE_REPEATS = 12;

    private static final String COPY_DESCRIPTION = "Copy";

    private static final float LARGE_TITLE_TOKEN_SP = 36f;

    private static final int COLLAPSE_BLEND_DP = 12;

    private static final int PAGE_WIDTH_PX = 1080;

    private static final int NARROW_PAGE_WIDTH_PX = 420;

    private static final int PAGE_HEIGHT_PX = 1800;

    private static final int TALL_CONTENT_PX = 6000;

    private static final int SHORT_CONTENT_PX = 200;

    private static final int FAR_SCROLL_PX = 5000;

    private final Activity activity = AboutFixtures.activity();

    private FakeAboutHost host(boolean usesLargeTopAppBar) {
        FakeAboutHost host = AboutFixtures.host(this.activity, AboutFixtures.BUNDLE);
        host.usesLargeTopAppBar = usesLargeTopAppBar;
        return host;
    }

    private LinearLayout content(int heightPx) {
        LinearLayout column = new LinearLayout(this.activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.addView(new View(this.activity),
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, heightPx));
        return column;
    }

    private static void layOut(View page, int widthPx) {
        page.measure(View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(PAGE_HEIGHT_PX, View.MeasureSpec.EXACTLY));
        page.layout(0, 0, widthPx, PAGE_HEIGHT_PX);
    }

    private View largePage(String title, View action, int contentHeightPx) {
        View page = PageFrame.create(host(true), title, action, content(contentHeightPx));
        this.activity.setContentView(page);
        layOut(page, PAGE_WIDTH_PX);
        return page;
    }

    private static ViewGroup pinnedRow(View page) {
        return (ViewGroup) ((ViewGroup) page).getChildAt(0);
    }

    private static ScrollView scroll(View page) {
        return (ScrollView) ((ViewGroup) page).getChildAt(1);
    }

    private static TextView largeTitle(View page) {
        return AboutFixtures.findText(scroll(page), TITLE);
    }

    private static TextView smallTitle(View page) {
        return AboutFixtures.findText(pinnedRow(page), TITLE);
    }

    private static int pinnedRowColor(View page) {
        return ((ColorDrawable) pinnedRow(page).getBackground()).getColor();
    }

    private SettingsStyle style() {
        return AboutFixtures.style(this.activity);
    }

    private static int count(View view, Predicate<View> matches) {
        int matched = matches.test(view) ? 1 : 0;
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                matched += count(group.getChildAt(index), matches);
            }
        }
        return matched;
    }

    private static int countHeadings(View page) {
        return count(page, (view) -> view.isAccessibilityHeading());
    }

    private static int countAnnouncedTitles(View page, String title) {
        return count(page,
                (view) -> view instanceof TextView text && title.contentEquals(text.getText())
                        && view.getVisibility() == View.VISIBLE
                        && view.getImportantForAccessibility() != View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Test
    public void expandedAtScrollZeroShowsTheLargeTitleAndHidesTheSmallOne() {
        View page = largePage(TITLE, null, TALL_CONTENT_PX);

        Assertions.assertThat(largeTitle(page).getVisibility()).isEqualTo(View.VISIBLE);
        Assertions.assertThat(largeTitle(page).getTextSize())
            .isEqualTo(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, LARGE_TITLE_TOKEN_SP,
                    this.activity.getResources().getDisplayMetrics()));
        Assertions.assertThat(smallTitle(page).getAlpha()).isEqualTo(0f);
        Assertions.assertThat(pinnedRowColor(page)).isEqualTo(style().screenBackground);
    }

    @Test
    public void scrollBehindTheLargeTopAppBarHasNoFadingEdge() {
        View page = largePage(TITLE, null, TALL_CONTENT_PX);

        Assertions.assertThat(scroll(page).isVerticalFadingEdgeEnabled()).isFalse();
    }

    @Test
    public void scrollingPastTheLargeTitleShowsTheSmallTitleOnTheScrolledContainer() {
        View page = largePage(TITLE, null, TALL_CONTENT_PX);

        scroll(page).scrollTo(0, FAR_SCROLL_PX);

        Assertions.assertThat(smallTitle(page).getAlpha()).isEqualTo(1f);
        Assertions.assertThat(pinnedRowColor(page)).isEqualTo(style().surfaceContainer);
    }

    @Test
    public void scrollingBackToTheTopExpandsTheBarAgain() {
        View page = largePage(TITLE, null, TALL_CONTENT_PX);
        scroll(page).scrollTo(0, FAR_SCROLL_PX);

        scroll(page).scrollTo(0, 0);

        Assertions.assertThat(smallTitle(page).getAlpha()).isEqualTo(0f);
        Assertions.assertThat(pinnedRowColor(page)).isEqualTo(style().screenBackground);
    }

    @Test
    public void smallTitleFadesInWhileTheLargeTitleLeaves() {
        View page = largePage(TITLE, null, TALL_CONTENT_PX);
        int blendPx = style().dp(COLLAPSE_BLEND_DP);

        scroll(page).scrollTo(0, largeTitle(page).getBottom() - blendPx / 2);

        Assertions.assertThat(smallTitle(page).getAlpha()).isBetween(0.01f, 0.99f);
    }

    @Test
    public void noScrollPositionShowsBothTitles() {
        View page = largePage(TITLE, null, TALL_CONTENT_PX);
        TextView large = largeTitle(page);
        int textBottom = large.getBottom() - large.getPaddingBottom();

        for (int scrollY = 0; scrollY <= large.getBottom(); scrollY++) {
            scroll(page).scrollTo(0, scrollY);

            Assertions.assertThat(scrollY < textBottom && smallTitle(page).getAlpha() > 0f)
                .as("both titles at scroll %d", scrollY)
                .isFalse();
        }
        Assertions.assertThat(smallTitle(page).getAlpha()).isEqualTo(1f);
    }

    @Test
    public void pageThatScrollsLessThanItsTitleStillEndsCollapsed() {
        View fitting = largePage(TITLE, null, SHORT_CONTENT_PX);
        int titlePx = largeTitle(fitting).getHeight();
        int contentAreaPx = scroll(fitting).getHeight() - titlePx;

        for (int overflowPx : new int[] { 1, titlePx / 2, titlePx - 1, titlePx, titlePx + 1 }) {
            View page = largePage(TITLE, null, contentAreaPx + overflowPx);

            scroll(page).scrollTo(0, FAR_SCROLL_PX);

            Assertions.assertThat(scroll(page).getScrollY()).isEqualTo(Math.max(titlePx, overflowPx));
            Assertions.assertThat(smallTitle(page).getAlpha()).isEqualTo(1f);
        }
    }

    @Test
    public void pageThatExactlyFillsTheScreenDoesNotScroll() {
        View fitting = largePage(TITLE, null, SHORT_CONTENT_PX);
        int contentAreaPx = scroll(fitting).getHeight() - largeTitle(fitting).getHeight();
        View page = largePage(TITLE, null, contentAreaPx);

        scroll(page).scrollTo(0, FAR_SCROLL_PX);

        Assertions.assertThat(scroll(page).getScrollY()).isEqualTo(0);
        Assertions.assertThat(smallTitle(page).getAlpha()).isEqualTo(0f);
    }

    @Test
    public void detachedPageIgnoresScrollingAndCatchesUpWhenAttachedAgain() {
        View page = largePage(TITLE, null, TALL_CONTENT_PX);
        this.activity.setContentView(new View(this.activity));

        scroll(page).scrollTo(0, FAR_SCROLL_PX);
        float alphaWhileDetached = smallTitle(page).getAlpha();
        this.activity.setContentView(page);
        layOut(page, PAGE_WIDTH_PX);

        Assertions.assertThat(alphaWhileDetached).isEqualTo(0f);
        Assertions.assertThat(smallTitle(page).getAlpha()).isEqualTo(1f);
        Assertions.assertThat(pinnedRowColor(page)).isEqualTo(style().surfaceContainer);
    }

    @Test
    public void pageThatFitsTheScreenStaysExpanded() {
        View page = largePage(TITLE, null, SHORT_CONTENT_PX);

        scroll(page).scrollTo(0, FAR_SCROLL_PX);

        Assertions.assertThat(scroll(page).getScrollY()).isEqualTo(0);
        Assertions.assertThat(smallTitle(page).getAlpha()).isEqualTo(0f);
        Assertions.assertThat(pinnedRowColor(page)).isEqualTo(style().screenBackground);
    }

    @Test
    public void trailingActionSitsLastInThePinnedRowAndStaysClickable() {
        boolean[] clicked = { false };
        View action = style().appBarAction(null, COPY_DESCRIPTION, () -> clicked[0] = true);
        View page = largePage(TITLE, action, TALL_CONTENT_PX);

        scroll(page).scrollTo(0, FAR_SCROLL_PX);
        AboutFixtures.withDescription(page, COPY_DESCRIPTION).performClick();

        ViewGroup row = pinnedRow(page);
        Assertions.assertThat(row.getChildAt(row.getChildCount() - 1)).isSameAs(action);
        Assertions.assertThat(clicked[0]).isTrue();
    }

    @Test
    public void backArrowClosesThePage() {
        FakeAboutHost host = host(true);
        View page = PageFrame.create(host, TITLE, null, content(TALL_CONTENT_PX));
        this.activity.setContentView(page);
        layOut(page, PAGE_WIDTH_PX);

        AboutFixtures.withDescription(page, "Back").performClick();

        Assertions.assertThat(host.menu.closes).isEqualTo(1);
    }

    @Test
    public void talkBackReadsTheTitleOnceWhetherExpandedOrCollapsed() {
        View page = largePage(TITLE, null, TALL_CONTENT_PX);

        Assertions.assertThat(countAnnouncedTitles(page, TITLE)).isEqualTo(1);
        scroll(page).scrollTo(0, FAR_SCROLL_PX);
        Assertions.assertThat(countAnnouncedTitles(page, TITLE)).isEqualTo(1);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            Assertions.assertThat(countHeadings(page)).isEqualTo(1);
            Assertions.assertThat(largeTitle(page).isAccessibilityHeading()).isTrue();
        }
    }

    @Test
    public void longTitleIsCappedAtTwoLinesLargeAndOneLineSmallWithAnEllipsis() {
        View page = PageFrame.create(host(true), longTitle(), null, content(TALL_CONTENT_PX));
        layOut(page, NARROW_PAGE_WIDTH_PX);

        TextView large = AboutFixtures.findText(scroll(page), longTitle());
        TextView small = AboutFixtures.findText(pinnedRow(page), longTitle());

        Assertions.assertThat(large.getMaxLines()).isEqualTo(2);
        Assertions.assertThat(large.getEllipsize()).isEqualTo(TextUtils.TruncateAt.END);
        Assertions.assertThat(small.getMaxLines()).isEqualTo(1);
        Assertions.assertThat(small.getEllipsize()).isEqualTo(TextUtils.TruncateAt.END);
    }

    @Test
    @Config(sdk = { 28, 30 })
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void longTitleWrapsToTwoLinesLargeAndOneLineSmall() {
        View page = PageFrame.create(host(true), longTitle(), null, content(TALL_CONTENT_PX));
        layOut(page, NARROW_PAGE_WIDTH_PX);

        TextView large = AboutFixtures.findText(scroll(page), longTitle());
        TextView small = AboutFixtures.findText(pinnedRow(page), longTitle());

        Assertions.assertThat(large.getLineCount()).isEqualTo(2);
        Assertions.assertThat(large.getLayout().getEllipsisCount(1)).isGreaterThan(0);
        Assertions.assertThat(small.getLineCount()).isEqualTo(1);
        Assertions.assertThat(small.getLayout().getEllipsisCount(0)).isGreaterThan(0);
    }

    private static String longTitle() {
        StringBuilder title = new StringBuilder();
        for (int repeat = 0; repeat < LONG_TITLE_REPEATS; repeat++) {
            title.append(LONG_TITLE_LINE);
        }
        return title.toString();
    }

    @Test
    public void rightToLeftMirrorsTheBackArrowAndTheLargeTitle() {
        this.activity.getApplicationInfo().flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
        FakeAboutHost host = host(true);
        View page = PageFrame.create(host, TITLE, null, content(TALL_CONTENT_PX));
        page.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        layOut(page, PAGE_WIDTH_PX);

        View back = pinnedRow(page).getChildAt(0);

        Assertions.assertThat(page.getLayoutDirection()).isEqualTo(View.LAYOUT_DIRECTION_RTL);
        Assertions.assertThat(back.getLeft()).isGreaterThan(PAGE_WIDTH_PX / 2);
        Assertions.assertThat(largeTitle(page).getPaddingStart()).isEqualTo(style().dp(SettingsStyle.SCREEN_INSET_DP));
        Assertions.assertThat(largeTitle(page).getGravity() & Gravity.RELATIVE_HORIZONTAL_GRAVITY_MASK)
            .isEqualTo(Gravity.START);
    }

    @Test
    public void worksInsideADialogHost() {
        Dialog dialog = new Dialog(this.activity);
        View page = PageFrame.create(host(true), TITLE, null, content(TALL_CONTENT_PX));
        dialog.setContentView(page);
        dialog.show();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        layOut(page, PAGE_WIDTH_PX);

        scroll(page).scrollTo(0, FAR_SCROLL_PX);

        Assertions.assertThat(pinnedRowColor(page)).isEqualTo(style().surfaceContainer);
    }

    @Test
    public void hostWithoutTheLargeTopAppBarKeepsTheSmallTopAppBar() {
        LinearLayout content = content(TALL_CONTENT_PX);
        View page = PageFrame.create(host(false), TITLE, null, content);
        layOut(page, PAGE_WIDTH_PX);

        TextView title = AboutFixtures.findText(page, TITLE);

        Assertions.assertThat(pinnedRow(page).getBackground()).isNull();
        Assertions.assertThat(scroll(page).getChildAt(0)).isSameAs(content);
        Assertions.assertThat(scroll(page).isVerticalFadingEdgeEnabled()).isTrue();
        Assertions.assertThat(AboutFixtures.visibleTexts(page)).containsOnlyOnce(TITLE);
        Assertions.assertThat(title.getTextSize())
            .isEqualTo(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, SettingsStyle.BAR_TITLE_SP,
                    this.activity.getResources().getDisplayMetrics()));
    }

    @Test
    public void styleAppBarIsUnchangedForOtherCallers() {
        LinearLayout bar = style().appBar(TITLE, () -> {
        });

        Assertions.assertThat(AboutFixtures.visibleTexts(bar)).containsExactly(TITLE);
        Assertions.assertThat(bar.getBackground()).isNull();
        Assertions.assertThat(bar.getMinimumHeight()).isEqualTo(style().dp(SettingsStyle.APP_BAR_HEIGHT_DP));
    }

}
