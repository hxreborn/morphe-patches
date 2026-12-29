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

import java.time.Duration;

import android.app.Activity;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowChoreographer;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 28, 36 })
public final class PatchStatusMotionTest {

    private static final String FIRST = "AMOLED dark theme";

    private static final long HALFWAY_MS = 80L;

    private static final long FRAME_MS = 16L;

    private static final long SETTLED_MS = 1000L;

    private final Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

    private View page;

    @Before
    public void showThePage() {
        ShadowChoreographer.setPaused(true);
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(FRAME_MS));
        FakeAboutHost host = AboutFixtures.host(this.activity, AboutFixtures.BUNDLE, FIRST, "Material You accent",
                "Show event icons");
        this.page = PatchStatusPage.create(AboutFixtures.content(host, "SUPPORTED", "8.22.05", true));
        this.activity.setContentView(this.page);
        idle(FRAME_MS);
    }

    @After
    public void restoreTheAnimations() {
        ShadowChoreographer.setPaused(false);
        setAnimationScale(1f);
    }

    private void setAnimationScale(float scale) {
        Settings.Global.putFloat(this.activity.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, scale);
    }

    private static void idle(long millis) {
        for (long elapsed = 0L; elapsed < millis; elapsed += FRAME_MS) {
            Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(FRAME_MS));
        }
    }

    private View row(String name) {
        return AboutFixtures.clickableWithText(this.page, name);
    }

    @Test
    public void rowGrowsOverTimeAndMovesTheRowBelowAlong() {
        View row = row(FIRST);
        View next = ((ViewGroup) row.getParent()).getChildAt(1);
        int closed = row.getHeight();

        row.performClick();
        idle(HALFWAY_MS);

        int halfway = row.getHeight();
        Assertions.assertThat(halfway).isGreaterThan(closed);
        Assertions.assertThat(next.getTop()).isGreaterThanOrEqualTo(row.getBottom());
        idle(SETTLED_MS);
        Assertions.assertThat(row.getHeight()).isGreaterThan(halfway);
    }

    @Test
    public void openRowStandsApartAndClosesToTheSameShape() {
        View row = row("Material You accent");
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) row.getLayoutParams();
        int gap = params.topMargin;
        int height = row.getHeight();
        float[] corners = SettingsRows.surface(row).getCornerRadii();

        row.performClick();
        idle(SETTLED_MS);

        Assertions.assertThat(params.topMargin).isGreaterThan(gap);
        Assertions.assertThat(SettingsRows.surface(row).getCornerRadii()[0]).isGreaterThan(corners[0]);
        row.performClick();
        idle(SETTLED_MS);
        Assertions.assertThat(params.topMargin).isEqualTo(gap);
        Assertions.assertThat(row.getHeight()).isEqualTo(height);
        Assertions.assertThat(SettingsRows.surface(row).getCornerRadii()).isEqualTo(corners);
    }

    @Test
    public void tapInTheMiddleTurnsAroundFromTheReachedHeight() {
        View row = row(FIRST);
        int closed = row.getHeight();
        row.performClick();
        idle(HALFWAY_MS);
        int halfway = row.getHeight();

        row.performClick();
        Assertions.assertThat(row.getContentDescription().toString()).endsWith("Collapsed.");
        idle(FRAME_MS);

        Assertions.assertThat(row.getHeight()).isBetween((closed + halfway) / 2, halfway);
        idle(SETTLED_MS);
        Assertions.assertThat(row.getHeight()).isEqualTo(closed);
    }

    @Test
    public void rowChangesAtOnceWhenAnimationsAreOff() {
        View row = row(FIRST);
        row.performClick();
        idle(SETTLED_MS);
        int open = row.getHeight();
        row.performClick();
        idle(SETTLED_MS);
        setAnimationScale(0f);

        row.performClick();
        idle(FRAME_MS);

        Assertions.assertThat(row.getHeight()).isEqualTo(open);
    }

    @Test
    public void expandAllStartsTheRowsFromTopToBottom() {
        View first = row(FIRST);
        View last = row("Show event icons");
        int closed = first.getHeight();

        AboutFixtures.withDescription(this.page, PatchStatusPage.EXPAND_ALL).performClick();
        idle(FRAME_MS * 3);

        Assertions.assertThat(first.getHeight()).isGreaterThan(last.getHeight());
        idle(SETTLED_MS);
        Assertions.assertThat(last.getHeight()).isGreaterThan(closed);
        Assertions.assertThat(AboutFixtures.withDescription(this.page, PatchStatusPage.COLLAPSE_ALL)).isNotNull();
    }

}
