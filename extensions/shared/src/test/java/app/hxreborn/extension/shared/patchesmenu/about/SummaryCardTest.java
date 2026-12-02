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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.shared.loading.LoadingIndicatorView;
import app.hxreborn.extension.shared.patchesmenu.update.ChangeEntry;
import app.hxreborn.extension.shared.patchesmenu.update.ChangeType;
import app.hxreborn.extension.shared.patchesmenu.update.CheckResult;
import app.hxreborn.extension.shared.patchesmenu.update.UpdateStatus;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public final class SummaryCardTest {

    private static final List<ChangeEntry> CHANGES = Arrays.asList(
            new ChangeEntry(ChangeType.NEW, "Floating navigation bar", "Add a glass search bar option", null),
            new ChangeEntry(ChangeType.FIX, "Floating navigation bar", "Fill the strip behind the bar", null),
            new ChangeEntry(ChangeType.BUMP, null, "Pepper 8.23.01", null));

    private static SummaryCard card(String bundle, String support, String target, boolean updateCheckEnabled) {
        Activity activity = AboutFixtures.activity();
        FakeAboutHost host = AboutFixtures.host(activity, bundle);
        return new SummaryCard(AboutFixtures.content(host, support, target, updateCheckEnabled));
    }

    private static SummaryCard card() {
        return card(AboutFixtures.BUNDLE, "SUPPORTED", "8.22.05", true);
    }

    private static CheckResult state(UpdateStatus status, String live, boolean checkedNow) {
        return new CheckResult(status, live, Collections.emptyList(), checkedNow);
    }

    @Test
    public void headerShowsNameVersionAndSupportedTag() {
        List<String> texts = AboutFixtures.visibleTexts(card());

        Assertions.assertThat(texts)
            .contains("hxreborn patches", "Pre-release", AboutFixtures.BUNDLE, "Pepper 8.22.05", "Supported");
    }

    @Test
    public void stableBundleHasNoPreReleaseTag() {
        SummaryCard card = card(AboutFixtures.STABLE_BUNDLE, "SUPPORTED", "8.22.05", true);

        Assertions.assertThat(AboutFixtures.visibleTexts(card)).doesNotContain("Pre-release");
    }

    @Test
    public void experimentalVersionShowsTagAndLessTestedLine() {
        List<String> texts = AboutFixtures.visibleTexts(card(AboutFixtures.BUNDLE, "EXPERIMENTAL", "8.22.05", true));

        Assertions.assertThat(texts).contains("Experimental", "Less tested than 8.22.05.").doesNotContain("Supported");
    }

    @Test
    public void unsupportedVersionShowsTheNewestSupportedVersionAsTheTag() {
        List<String> texts = AboutFixtures.visibleTexts(card(AboutFixtures.BUNDLE, "NOT_SUPPORTED", "8.22.05", true));

        Assertions.assertThat(texts).contains("Patches target 8.22.05");
        Assertions.assertThat(texts).doesNotContain("Not supported", "Supported", "Experimental");
        Assertions.assertThat(texts).noneMatch((text) -> text.contains("may not work") || text.startsWith("Built for"));
    }

    @Test
    public void experimentalVersionWithEmptyTargetKeepsTagWithoutLine() {
        for (String target : new String[] { "", null }) {
            List<String> texts = AboutFixtures.visibleTexts(card(AboutFixtures.BUNDLE, "EXPERIMENTAL", target, true));

            Assertions.assertThat(texts).contains("Experimental");
            Assertions.assertThat(texts).noneMatch((text) -> text.startsWith("Less tested"));
        }
    }

    @Test
    public void unsupportedVersionWithEmptyTargetShowsNoTag() {
        for (String target : new String[] { "", null }) {
            List<String> texts = AboutFixtures.visibleTexts(card(AboutFixtures.BUNDLE, "NOT_SUPPORTED", target, true));

            Assertions.assertThat(texts).contains("Pepper 8.22.05");
            Assertions.assertThat(texts)
                .noneMatch((text) -> text.startsWith("Patches target") || text.contains("support"));
        }
    }

    @Test
    public void noneAndDisabledHideTheUpdateSection() {
        SummaryCard card = card();
        for (UpdateStatus status : new UpdateStatus[] { UpdateStatus.NONE, UpdateStatus.DISABLED }) {
            card.show(state(status, null, false));

            Assertions.assertThat(AboutFixtures.visibleTexts(card))
                .noneMatch((text) -> text.contains("date") || text.contains("Checking") || text.contains("Tap"));
        }
    }

    @Test
    public void disabledCheckHidesTheUpdateSection() {
        SummaryCard card = card(AboutFixtures.BUNDLE, "SUPPORTED", "8.22.05", false);

        card.show(state(UpdateStatus.UP_TO_DATE, null, true));
        card.show(state(UpdateStatus.DISABLED, null, false));

        Assertions.assertThat(AboutFixtures.visibleTexts(card)).doesNotContain("Up to date");
    }

    @Test
    public void checkingShowsIndicatorAndText() {
        SummaryCard card = card();

        card.show(state(UpdateStatus.CHECKING, null, false));

        Assertions.assertThat(AboutFixtures.visibleTexts(card)).contains("Checking for updates");
        Assertions.assertThat(hasIndicator(card)).isTrue();
    }

    @Test
    public void upToDateJustNowOffersAnotherCheck() {
        SummaryCard card = card();

        card.show(state(UpdateStatus.UP_TO_DATE, "1.94.0-dev.9", true));

        Assertions.assertThat(AboutFixtures.visibleTexts(card))
            .contains("Up to date", "Checked just now. Tap to check again.");
        Assertions.assertThat(hasIndicator(card)).isFalse();
    }

    @Test
    public void upToDateFromCacheOnlyOffersAnotherCheck() {
        SummaryCard card = card();

        card.show(state(UpdateStatus.UP_TO_DATE, "1.94.0-dev.9", false));

        Assertions.assertThat(AboutFixtures.visibleTexts(card)).contains("Up to date", "Tap to check again.");
    }

    @Test
    public void nothingNewNamesTheLiveVersion() {
        SummaryCard card = card();

        card.show(state(UpdateStatus.NOTHING_NEW, "1.94.0-dev.11", false));

        Assertions.assertThat(AboutFixtures.visibleTexts(card))
            .contains("Patches for Pepper are up to date", "1.94.0-dev.11 updates other apps");
    }

    @Test
    public void noNewChangesSaysTheLiveVersionHasNone() {
        SummaryCard card = card();

        card.show(state(UpdateStatus.NO_NEW_CHANGES, "1.95.0", false));

        Assertions.assertThat(AboutFixtures.visibleTexts(card))
            .contains("Patches for Pepper are up to date", "1.95.0 matches your build")
            .doesNotContain("1.95.0 updates other apps");
    }

    @Test
    public void failedShowsTheRetryLine() {
        SummaryCard card = card();

        card.show(state(UpdateStatus.FAILED, null, false));

        Assertions.assertThat(AboutFixtures.visibleTexts(card)).contains("Couldn't check. Tap to try again.");
    }

    @Test
    public void availableShowsCountFoldedListAndButton() {
        SummaryCard card = card();

        card.show(new CheckResult(UpdateStatus.AVAILABLE, "1.94.0-dev.11", CHANGES, false));

        List<String> texts = AboutFixtures.visibleTexts(card);
        Assertions.assertThat(texts).contains("1.94.0-dev.11 available", "3 changes for Pepper", "Open Morphe Manager");
        Assertions.assertThat(texts).doesNotContain("Pepper 8.23.01", "New", "Fix", "Bump");
    }

    @Test
    public void singleChangeUsesSingularCount() {
        SummaryCard card = card();

        card.show(new CheckResult(UpdateStatus.AVAILABLE, "1.94.0-dev.11", CHANGES.subList(0, 1), false));

        Assertions.assertThat(AboutFixtures.visibleTexts(card)).contains("1 change for Pepper");
    }

    @Test
    public void tappingTheHeaderUnfoldsAndFoldsTheChanges() {
        SummaryCard card = card();
        card.show(new CheckResult(UpdateStatus.AVAILABLE, "1.94.0-dev.11", CHANGES, false));
        View header = AboutFixtures.clickableWithText(card, "1.94.0-dev.11 available");

        header.performClick();

        Assertions.assertThat(AboutFixtures.visibleTexts(card))
            .contains("New", "Fix", "Bump", "Pepper 8.23.01", "Floating navigation bar",
                    "Add a glass search bar option");
        Assertions.assertThat(header.getContentDescription().toString()).endsWith("Expanded.");

        header.performClick();

        Assertions.assertThat(AboutFixtures.visibleTexts(card)).doesNotContain("New", "Pepper 8.23.01");
        Assertions.assertThat(header.getContentDescription().toString()).endsWith("Collapsed.");
    }

    @Test
    public void equalResultKeepsTheShownViews() {
        SummaryCard card = card();
        card.show(new CheckResult(UpdateStatus.AVAILABLE, "1.94.0-dev.11", CHANGES, false));
        View header = AboutFixtures.clickableWithText(card, "1.94.0-dev.11 available");

        card.show(new CheckResult(UpdateStatus.AVAILABLE, "1.94.0-dev.11", CHANGES, false));

        Assertions.assertThat(AboutFixtures.clickableWithText(card, "1.94.0-dev.11 available")).isSameAs(header);
    }

    @Test
    public void unfoldedStateSurvivesANewResult() {
        SummaryCard card = card();
        card.show(new CheckResult(UpdateStatus.AVAILABLE, "1.94.0-dev.11", CHANGES, false));
        AboutFixtures.clickableWithText(card, "1.94.0-dev.11 available").performClick();

        card.show(new CheckResult(UpdateStatus.AVAILABLE, "1.94.0-dev.11", CHANGES, true));

        Assertions.assertThat(AboutFixtures.visibleTexts(card)).contains("Pepper 8.23.01");
    }

    @Test
    public void availableResultReplacesTheCheckingLine() {
        SummaryCard card = card();
        card.show(state(UpdateStatus.CHECKING, null, false));

        card.show(new CheckResult(UpdateStatus.AVAILABLE, "1.94.0-dev.11", CHANGES, false));

        Assertions.assertThat(AboutFixtures.visibleTexts(card)).doesNotContain("Checking for updates");
        Assertions.assertThat(hasIndicator(card)).isFalse();
    }

    private static boolean hasIndicator(View root) {
        if (root instanceof LoadingIndicatorView) {
            return true;
        }
        if (root instanceof android.view.ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                if (hasIndicator(group.getChildAt(index))) {
                    return true;
                }
            }
        }
        return false;
    }

    @Test
    public void appLineShowsTheLauncherIcon() {
        Activity activity = AboutFixtures.activity();
        SummaryCard card = new SummaryCard(AboutFixtures.content(AboutFixtures.host(activity, AboutFixtures.BUNDLE),
                "SUPPORTED", "8.22.05", true));
        Drawable launcherIcon = activity.getPackageManager().getApplicationIcon(activity.getApplicationInfo());

        List<Drawable> drawables = drawables(card);

        Assertions.assertThat(drawables).noneMatch((drawable) -> drawable instanceof PathIcon);
        Assertions.assertThat(drawables).anyMatch((drawable) -> drawable.getClass() == launcherIcon.getClass());
    }

    @Test
    public void manualTapShowsTheIndicatorForTheMinimumTime() {
        Activity activity = AboutFixtures.activity();
        Shadows.shadowOf(activity.getApplication()).grantPermissions(Manifest.permission.INTERNET);
        storeUpToDate(activity);
        SummaryCard card = new SummaryCard(AboutFixtures.content(AboutFixtures.host(activity, AboutFixtures.BUNDLE),
                "SUPPORTED", "8.22.05", true));
        FrameLayout root = new FrameLayout(activity);
        activity.setContentView(root);
        root.addView(card);
        idle(0);

        long tappedMs = SystemClock.uptimeMillis();
        AboutFixtures.clickableWithText(card, "Up to date").performClick();

        Assertions.assertThat(AboutFixtures.visibleTexts(card)).contains("Checking for updates");
        idle(tappedMs + SummaryCard.MIN_CHECKING_MS - 1 - SystemClock.uptimeMillis());
        Assertions.assertThat(AboutFixtures.visibleTexts(card))
            .contains("Checking for updates")
            .doesNotContain(SummaryCard.CHECKED_NOW);
        idle(SummaryCard.MIN_CHECKING_MS);
        Assertions.assertThat(AboutFixtures.visibleTexts(card)).contains("Up to date", SummaryCard.CHECKED_NOW);
        Assertions.assertThat(SystemClock.uptimeMillis() - tappedMs)
            .isGreaterThanOrEqualTo(SummaryCard.MIN_CHECKING_MS);
    }

    private static void idle(long millis) {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(millis));
    }

    private static void storeUpToDate(Activity activity) {
        activity.getApplicationContext()
            .getSharedPreferences("hx_patches_about", Context.MODE_PRIVATE)
            .edit()
            .putString("key", "dev|" + AboutFixtures.BUNDLE)
            .putString("status", "UP_TO_DATE")
            .putString("live", AboutFixtures.BUNDLE)
            .putString("changes_v2", "[]")
            .putLong("checked_wall", System.currentTimeMillis())
            .putLong("attempt_elapsed", SystemClock.elapsedRealtime())
            .commit();
    }

    private static List<Drawable> drawables(View view) {
        List<Drawable> found = new ArrayList<>();
        if (view instanceof ImageView && ((ImageView) view).getDrawable() != null) {
            found.add(((ImageView) view).getDrawable());
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                found.addAll(drawables(group.getChildAt(index)));
            }
        }
        return found;
    }

}
