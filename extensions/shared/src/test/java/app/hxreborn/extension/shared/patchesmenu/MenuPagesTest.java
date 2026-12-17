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
import android.content.pm.ApplicationInfo;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.widget.FrameLayout;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public class MenuPagesTest {

    private static final long FRAME_MARGIN_MS = 100L;

    private static final long TRANSITION_SETTLE_MS = MenuMotion.DEFAULT_SPATIAL_SPRING.durationMs() + FRAME_MARGIN_MS;

    private static final long TRANSITION_MIDWAY_MS = 100L;

    private static final float DRAG_PROGRESS = 0.4f;

    private final Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

    private final FrameLayout container = new FrameLayout(this.activity);

    private final View screen = new View(this.activity);

    private final MenuPages pages = new MenuPages();

    public MenuPagesTest() {
        this.container.addView(this.screen);
        this.activity.setContentView(this.container);
    }

    private static void idleFor(long millis) {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(millis));
    }

    private void assertOnlyShown(View expected) {
        Assertions.assertThat(this.container.getChildCount()).isEqualTo(1);
        Assertions.assertThat(this.container.getChildAt(0)).isSameAs(expected);
        Assertions.assertThat(expected.getAlpha()).isEqualTo(1f);
        Assertions.assertThat(expected.getTranslationX()).isEqualTo(0f);
    }

    @Test
    public void openShowsThePageInPlaceOfTheScreen() {
        View page = new View(this.activity);

        this.pages.open(this.container, page);
        idleFor(TRANSITION_SETTLE_MS);

        assertOnlyShown(page);
    }

    @Test
    public void openKeepsBothPagesAttachedWhileAnimating() {
        View page = new View(this.activity);

        this.pages.open(this.container, page);

        Assertions.assertThat(this.container.getChildCount()).isEqualTo(2);
        Assertions.assertThat(this.container.indexOfChild(this.screen)).isGreaterThanOrEqualTo(0);
        Assertions.assertThat(this.container.indexOfChild(page)).isGreaterThanOrEqualTo(0);
    }

    @Test
    public void closeReturnsToTheScreenOnceForOneLevel() {
        View page = new View(this.activity);
        this.pages.open(this.container, page);
        idleFor(TRANSITION_SETTLE_MS);

        boolean closed = this.pages.close();
        idleFor(TRANSITION_SETTLE_MS);

        Assertions.assertThat(closed).isTrue();
        assertOnlyShown(this.screen);
        Assertions.assertThat(page.getAlpha()).isEqualTo(1f);
        Assertions.assertThat(page.getTranslationX()).isEqualTo(0f);
        Assertions.assertThat(this.pages.close()).isFalse();
    }

    @Test
    public void closePopsTwoLevelsInReverseOrder() {
        View first = new View(this.activity);
        View second = new View(this.activity);
        this.pages.open(this.container, first);
        idleFor(TRANSITION_SETTLE_MS);
        this.pages.open(this.container, second);
        idleFor(TRANSITION_SETTLE_MS);

        assertOnlyShown(second);
        Assertions.assertThat(this.pages.close()).isTrue();
        idleFor(TRANSITION_SETTLE_MS);
        assertOnlyShown(first);
        Assertions.assertThat(this.pages.close()).isTrue();
        idleFor(TRANSITION_SETTLE_MS);
        assertOnlyShown(this.screen);
        Assertions.assertThat(this.pages.close()).isFalse();
    }

    @Test
    public void closeWithNothingOpenReturnsFalseAndKeepsTheScreen() {
        boolean closed = this.pages.close();

        Assertions.assertThat(closed).isFalse();
        Assertions.assertThat(this.container.getChildAt(0)).isSameAs(this.screen);
    }

    @Test
    public void openWithoutAScreenThrows() {
        FrameLayout empty = new FrameLayout(this.activity);

        Assertions.assertThatThrownBy(() -> this.pages.open(empty, new View(this.activity)))
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    public void pagesCanBeOpenedAgainAfterClosing() {
        this.pages.open(this.container, new View(this.activity));
        idleFor(TRANSITION_SETTLE_MS);
        this.pages.close();
        idleFor(TRANSITION_SETTLE_MS);
        View again = new View(this.activity);

        this.pages.open(this.container, again);
        idleFor(TRANSITION_SETTLE_MS);

        assertOnlyShown(again);
        this.pages.close();
        idleFor(TRANSITION_SETTLE_MS);
        assertOnlyShown(this.screen);
    }

    @Test
    public void closeDuringTheOpenAnimationLeavesOnlyTheScreen() {
        View page = new View(this.activity);
        this.pages.open(this.container, page);

        Assertions.assertThat(this.pages.close()).isTrue();
        idleFor(TRANSITION_SETTLE_MS);

        assertOnlyShown(this.screen);
        Assertions.assertThat(page.getParent()).isNull();
        Assertions.assertThat(this.pages.close()).isFalse();
    }

    @Test
    public void closeDuringTheOpenAnimationKeepsTheScreenAttachedAndDoesNotSnapIt() {
        View page = new View(this.activity);
        this.pages.open(this.container, page);
        float alphaBeforeClose = this.screen.getAlpha();
        float translationBeforeClose = this.screen.getTranslationX();

        this.pages.close();

        Assertions.assertThat(this.screen.getParent()).isSameAs(this.container);
        Assertions.assertThat(this.container.getChildAt(0)).isSameAs(this.screen);
        Assertions.assertThat(this.screen.getAlpha()).isEqualTo(alphaBeforeClose);
        Assertions.assertThat(this.screen.getTranslationX()).isEqualTo(translationBeforeClose);
        idleFor(TRANSITION_SETTLE_MS);
        assertOnlyShown(this.screen);
        Assertions.assertThat(page.getParent()).isNull();
    }

    @Test
    public void openImmediatelyAfterOpenKeepsTheStackCorrect() {
        View first = new View(this.activity);
        View second = new View(this.activity);
        this.pages.open(this.container, first);
        idleFor(TRANSITION_MIDWAY_MS);
        this.pages.open(this.container, second);
        idleFor(TRANSITION_SETTLE_MS);

        assertOnlyShown(second);
        Assertions.assertThat(first.getParent()).isNull();
        Assertions.assertThat(this.pages.close()).isTrue();
        idleFor(TRANSITION_SETTLE_MS);
        assertOnlyShown(first);
        Assertions.assertThat(this.pages.close()).isTrue();
        idleFor(TRANSITION_SETTLE_MS);
        assertOnlyShown(this.screen);
    }

    @Test
    public void closeImmediatelyAfterCloseKeepsTheStackCorrect() {
        View first = new View(this.activity);
        View second = new View(this.activity);
        this.pages.open(this.container, first);
        idleFor(TRANSITION_SETTLE_MS);
        this.pages.open(this.container, second);
        idleFor(TRANSITION_SETTLE_MS);

        this.pages.close();
        idleFor(TRANSITION_MIDWAY_MS);
        this.pages.close();
        idleFor(TRANSITION_SETTLE_MS);

        assertOnlyShown(this.screen);
        Assertions.assertThat(this.pages.close()).isFalse();
    }

    @Test
    public void arrivingPageStartsOnTheEndSideInLeftToRight() {
        this.container.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        View page = new View(this.activity);

        this.pages.open(this.container, page);

        Assertions.assertThat(page.getTranslationX()).isPositive();
    }

    @Test
    public void arrivingPageStartsOnTheOppositeSideInRightToLeft() {
        this.activity.getApplicationInfo().flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
        this.container.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        Assertions.assertThat(this.container.getLayoutDirection()).isEqualTo(View.LAYOUT_DIRECTION_RTL);
        View page = new View(this.activity);

        this.pages.open(this.container, page);

        Assertions.assertThat(page.getTranslationX()).isNegative();
        idleFor(TRANSITION_SETTLE_MS);
        assertOnlyShown(page);
    }

    @Test
    public void dragShowsTheCoveredScreenUnderThePage() {
        View page = new View(this.activity);
        this.pages.open(this.container, page);
        idleFor(TRANSITION_SETTLE_MS);

        boolean dragging = this.pages.startDrag();
        this.pages.drag(DRAG_PROGRESS);

        Assertions.assertThat(dragging).isTrue();
        Assertions.assertThat(this.container.getChildCount()).isEqualTo(2);
        Assertions.assertThat(this.container.getChildAt(0)).isSameAs(this.screen);
        Assertions.assertThat(page.getTranslationX()).isPositive();
        Assertions.assertThat(this.screen.getAlpha()).isEqualTo(DRAG_PROGRESS);
    }

    @Test
    public void cancelledDragKeepsThePageOpen() {
        View page = new View(this.activity);
        this.pages.open(this.container, page);
        idleFor(TRANSITION_SETTLE_MS);
        this.pages.startDrag();
        this.pages.drag(DRAG_PROGRESS);

        this.pages.cancelDrag();
        idleFor(TRANSITION_SETTLE_MS);

        assertOnlyShown(page);
        Assertions.assertThat(this.screen.getParent()).isNull();
        Assertions.assertThat(this.pages.close()).isTrue();
        idleFor(TRANSITION_SETTLE_MS);
        assertOnlyShown(this.screen);
    }

    @Test
    public void closeAfterDragReturnsToTheScreen() {
        View page = new View(this.activity);
        this.pages.open(this.container, page);
        idleFor(TRANSITION_SETTLE_MS);
        this.pages.startDrag();
        this.pages.drag(DRAG_PROGRESS);

        Assertions.assertThat(this.pages.close()).isTrue();
        idleFor(TRANSITION_SETTLE_MS);

        assertOnlyShown(this.screen);
        Assertions.assertThat(page.getParent()).isNull();
        Assertions.assertThat(this.pages.hasOpenPages()).isFalse();
    }

    @Test
    public void dragDuringTheOpenAnimationSettlesItFirst() {
        View page = new View(this.activity);
        this.pages.open(this.container, page);
        idleFor(TRANSITION_MIDWAY_MS);

        this.pages.startDrag();
        this.pages.drag(0f);

        Assertions.assertThat(this.container.getChildCount()).isEqualTo(2);
        Assertions.assertThat(page.getTranslationX()).isEqualTo(0f);
        Assertions.assertThat(page.getAlpha()).isEqualTo(1f);
    }

    @Test
    public void dragNeedsAnOpenPage() {
        Assertions.assertThat(this.pages.startDrag()).isFalse();
    }

    @Test
    public void depthListenerRunsOnEveryOpenAndClose() {
        int[] changes = { 0 };
        this.pages.setDepthListener(() -> changes[0]++);

        this.pages.open(this.container, new View(this.activity));
        this.pages.close();

        Assertions.assertThat(changes[0]).isEqualTo(2);
    }

    @Test
    public void zeroAnimatorDurationScaleSwapsInstantly() {
        Settings.Global.putFloat(this.activity.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 0f);
        View page = new View(this.activity);

        this.pages.open(this.container, page);

        assertOnlyShown(page);
        Assertions.assertThat(this.pages.startDrag()).isFalse();
        this.pages.close();
        assertOnlyShown(this.screen);
    }

}
