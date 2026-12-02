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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.shared.loading.LoadingIndicatorView;
import app.hxreborn.extension.shared.patchesmenu.update.ChangeEntry;
import app.hxreborn.extension.shared.patchesmenu.update.ChangeType;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogLoader;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogRelease;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogResult;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogStatus;
import app.hxreborn.extension.shared.patchesmenu.update.ScriptedChangelog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public final class ChangelogPageTest {

    private static final List<ChangelogRelease> RELEASES = Arrays.asList(
            new ChangelogRelease("1.95.0", "2026-12-02", true,
                    Arrays.asList(
                            new ChangeEntry(ChangeType.NEW, "Floating navigation bar", "Add a glass search bar", null),
                            new ChangeEntry(ChangeType.FIX, "Patches menu", "Fade the scroll edges", null))),
            new ChangelogRelease("1.94.0", "2026-12-01", false,
                    Collections.singletonList(new ChangeEntry(ChangeType.BUMP, null, "Pepper 8.22.05", null))));

    private static final int PAGE_WIDTH_PX = 1000;

    private static final long AFTER_MANUAL_FLOOR_MS = 31_000L;

    private static final String CHANGELOG_BODY = "## [1.94.0-dev.9](x) (2026-12-01)\n\n### Bug Fixes\n\n"
            + "* **Pepper - Menu:** fade the scroll edges\n";

    private final Activity activity = AboutFixtures.activity();

    private final FakeAboutHost host = AboutFixtures.host(this.activity, AboutFixtures.BUNDLE);

    private AboutContent content(boolean updateCheckEnabled) {
        return AboutFixtures.content(this.host, "SUPPORTED", "8.22.05", updateCheckEnabled);
    }

    private ChangelogPage page() {
        AboutContent content = content(true);
        return new ChangelogPage(content, ChangelogLoader.of(this.activity, content.checkScope));
    }

    private static ChangelogResult loaded(List<ChangelogRelease> releases) {
        return new ChangelogResult(ChangelogStatus.LOADED, releases);
    }

    private static ChangelogResult status(ChangelogStatus status) {
        return new ChangelogResult(status, Collections.<ChangelogRelease>emptyList());
    }

    @Test
    public void startsWithTheCentredLoadingIndicatorAndNoList() {
        ChangelogPage page = page();

        LoadingIndicatorView indicator = findIndicator(page);
        Assertions.assertThat(indicator).isNotNull();
        View holder = (View) indicator.getParent();
        Assertions.assertThat(holder.getLayoutParams().width).isEqualTo(ViewGroup.LayoutParams.MATCH_PARENT);
        Assertions.assertThat(AboutFixtures.visibleTexts(page)).isEmpty();
    }

    @Test
    public void listShowsVersionHeadersDatesChipsTextsAndTheFooter() {
        ChangelogPage page = page();

        page.show(loaded(RELEASES));

        Assertions.assertThat(findIndicator(page)).isNull();
        Assertions.assertThat(AboutFixtures.visibleTexts(page))
            .containsExactly("1.95.0 (2026-12-02)", "Installed", "Fix", "Patches menu", "Fade the scroll edges", "New",
                    "Floating navigation bar", "Add a glass search bar", "1.94.0 (2026-12-01)", "Bump",
                    "Pepper 8.22.05", ChangelogPage.FOOTER);
    }

    @Test
    public void entriesAreOrderedFixNewBumpKeepingOrderWithinATypeAndEachKeepsItsChip() {
        ChangelogPage page = page();
        List<ChangeEntry> changes = Arrays.asList(new ChangeEntry(ChangeType.BUMP, null, "Pepper 8.23.01", null),
                new ChangeEntry(ChangeType.NEW, "Menu", "First new", null),
                new ChangeEntry(ChangeType.FIX, "Menu", "First fix", null),
                new ChangeEntry(ChangeType.NEW, "Menu", "Second new", null),
                new ChangeEntry(ChangeType.FIX, "Menu", "Second fix", null));

        page.show(loaded(Collections.singletonList(new ChangelogRelease("1.96.0", null, false, changes))));

        Assertions.assertThat(AboutFixtures.visibleTexts(page))
            .containsExactly("1.96.0", "Fix", "Menu", "First fix", "Fix", "Menu", "Second fix", "New", "Menu",
                    "First new", "New", "Menu", "Second new", "Bump", "Pepper 8.23.01", ChangelogPage.FOOTER);
    }

    @Test
    public void longPressOnAnEntryWithACommitOpensItOnGitHub() {
        ChangelogPage page = page();
        page.show(loaded(Collections.singletonList(new ChangelogRelease("1.96.0", null, false,
                Collections.singletonList(new ChangeEntry(ChangeType.FIX, "Menu", "Fade", "abc1234"))))));
        View row = (View) AboutFixtures.findText(page, "Fade").getParent().getParent();

        Assertions.assertThat(row.isLongClickable()).isTrue();
        Assertions.assertThat(row.performLongClick()).isTrue();

        Intent intent = Shadows.shadowOf(this.activity).getNextStartedActivity();
        Assertions.assertThat(intent.getAction()).isEqualTo(Intent.ACTION_VIEW);
        Assertions.assertThat(intent.getDataString())
            .isEqualTo("https://github.com/hxreborn/morphe-patches/commit/abc1234");
    }

    @Test
    public void entryShowsTheScopeAboveTheText() {
        ChangelogPage page = page();
        page.show(loaded(Collections.singletonList(new ChangelogRelease("1.96.0", null, false,
                Collections.singletonList(new ChangeEntry(ChangeType.FIX, "Menu", "Fade", null))))));

        TextView scope = AboutFixtures.findText(page, "Menu");
        TextView text = AboutFixtures.findText(page, "Fade");

        Assertions.assertThat(scope.getParent()).isSameAs(text.getParent());
        ViewGroup block = (ViewGroup) text.getParent();
        Assertions.assertThat(block.indexOfChild(scope)).isLessThan(block.indexOfChild(text));
    }

    @Test
    public void entryWithoutAScopeShowsOnlyTheText() {
        ChangelogPage page = page();
        page.show(loaded(Collections.singletonList(new ChangelogRelease("1.96.0", null, false,
                Collections.singletonList(new ChangeEntry(ChangeType.BUMP, null, "Pepper 8.23.01", null))))));

        ViewGroup block = (ViewGroup) AboutFixtures.findText(page, "Pepper 8.23.01").getParent();

        Assertions.assertThat(block.getChildCount()).isEqualTo(1);
    }

    @Test
    public void chipIsCenteredAgainstTheTextBlock() {
        for (String scope : new String[] { "Menu", null }) {
            ChangelogPage page = page();
            page.show(loaded(Collections.singletonList(new ChangelogRelease("1.96.0", null, false, Collections
                .singletonList(new ChangeEntry(ChangeType.FIX, scope, "Fade the scroll edges", null))))));
            View block = (View) AboutFixtures.findText(page, "Fade the scroll edges").getParent();
            ViewGroup row = (ViewGroup) block.getParent();

            row.measure(View.MeasureSpec.makeMeasureSpec(PAGE_WIDTH_PX, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            row.layout(0, 0, row.getMeasuredWidth(), row.getMeasuredHeight());
            View chip = row.getChildAt(0);

            Assertions.assertThat((chip.getTop() + chip.getBottom()) / 2.0)
                .isCloseTo((block.getTop() + block.getBottom()) / 2.0, Assertions.within(1.0));
        }
    }

    @Test
    public void entryWithoutACommitIsNotLongClickable() {
        ChangelogPage page = page();
        page.show(loaded(Collections.singletonList(new ChangelogRelease("1.96.0", null, false,
                Arrays.asList(new ChangeEntry(ChangeType.FIX, "Menu", "Plain", null),
                        new ChangeEntry(ChangeType.FIX, "Menu", "Odd", "not-a-sha"))))));

        Assertions.assertThat(((View) AboutFixtures.findText(page, "Plain").getParent().getParent()).isLongClickable())
            .isFalse();
        Assertions.assertThat(((View) AboutFixtures.findText(page, "Odd").getParent().getParent()).isLongClickable())
            .isFalse();
    }

    @Test
    public void installedTagIsOnlyOnTheMarkedRelease() {
        ChangelogPage page = page();

        page.show(loaded(Arrays.asList(RELEASES.get(1))));

        Assertions.assertThat(AboutFixtures.visibleTexts(page)).doesNotContain("Installed");
    }

    @Test
    public void releaseWithoutADateShowsTheVersionAlone() {
        ChangelogPage page = page();

        page.show(loaded(
                Collections.singletonList(new ChangelogRelease("1.93.0", null, false, RELEASES.get(1).changes))));

        Assertions.assertThat(AboutFixtures.visibleTexts(page)).contains("1.93.0");
    }

    @Test
    public void emptyResultNamesTheAppAndKeepsTheFooter() {
        ChangelogPage page = page();

        page.show(loaded(Collections.<ChangelogRelease>emptyList()));

        Assertions.assertThat(AboutFixtures.visibleTexts(page))
            .containsExactly("No changes for Pepper in the last releases read.", ChangelogPage.FOOTER);
    }

    @Test
    public void failedResultOffersARetryAndTheFooter() {
        ChangelogPage page = page();

        page.show(status(ChangelogStatus.FAILED));

        Assertions.assertThat(AboutFixtures.visibleTexts(page))
            .containsExactly("Couldn't load the changelog. Tap to try again.", ChangelogPage.FOOTER);
        Assertions.assertThat(AboutFixtures.clickableWithText(page, ChangelogPage.FAILED)).isNotNull();
    }

    @Test
    public void retryTapSendsARequestAndHoldsTheResultBehindTheIndicatorForTheMinimumTime() {
        Shadows.shadowOf(this.activity.getApplication()).grantPermissions(Manifest.permission.INTERNET);
        AboutContent content = content(true);
        ScriptedChangelog changelog = new ScriptedChangelog(this.activity, content.checkScope);
        changelog.failNext();
        ChangelogPage page = new ChangelogPage(content, changelog.loader);
        attach(page);
        Assertions.assertThat(AboutFixtures.visibleTexts(page)).contains(ChangelogPage.FAILED);
        changelog.advance(AFTER_MANUAL_FLOOR_MS);
        changelog.answerNext(CHANGELOG_BODY);

        AboutFixtures.clickableWithText(page, ChangelogPage.FAILED).performClick();

        Assertions.assertThat(changelog.requestCount()).isEqualTo(2);
        Assertions.assertThat(findIndicator(page)).isNotNull();
        idle(SummaryCard.MIN_CHECKING_MS - 1);
        Assertions.assertThat(findIndicator(page)).isNotNull();
        Assertions.assertThat(AboutFixtures.visibleTexts(page)).doesNotContain("Fade the scroll edges");
        idle(1);
        Assertions.assertThat(findIndicator(page)).isNull();
        Assertions.assertThat(AboutFixtures.visibleTexts(page)).contains("Fade the scroll edges");
    }

    @Test
    public void freshCacheRendersTheListOnce() {
        Shadows.shadowOf(this.activity.getApplication()).grantPermissions(Manifest.permission.INTERNET);
        AboutContent content = content(true);
        ScriptedChangelog changelog = new ScriptedChangelog(this.activity, content.checkScope);
        changelog.answerNext(CHANGELOG_BODY);
        changelog.loader.request();
        ChangelogPage page = new ChangelogPage(content, changelog.loader);
        View firstChild = page.getChildAt(0);

        attach(page);

        Assertions.assertThat(changelog.requestCount()).isEqualTo(1);
        Assertions.assertThat(page.getChildAt(0)).isSameAs(firstChild);
        Assertions.assertThat(AboutFixtures.visibleTexts(page)).contains("Fade the scroll edges");
    }

    @Test
    public void equalResultKeepsTheShownViews() {
        ChangelogPage page = page();
        page.show(loaded(RELEASES));
        View firstChild = page.getChildAt(0);

        page.show(loaded(RELEASES));

        Assertions.assertThat(page.getChildAt(0)).isSameAs(firstChild);
    }

    @Test
    public void loadingOrFailureWhileAListIsShownKeepsTheList() {
        ChangelogPage page = page();
        page.show(loaded(RELEASES));

        page.show(status(ChangelogStatus.LOADING));
        page.show(status(ChangelogStatus.FAILED));

        Assertions.assertThat(AboutFixtures.visibleTexts(page)).contains("1.95.0 (2026-12-02)");
        Assertions.assertThat(AboutFixtures.visibleTexts(page)).doesNotContain(ChangelogPage.FAILED);
    }

    @Test
    public void footerOpensTheReleasesPage() {
        ChangelogPage page = page();
        page.show(loaded(RELEASES));

        AboutFixtures.clickableWithText(page, ChangelogPage.FOOTER).performClick();

        Assertions.assertThat(Shadows.shadowOf(this.activity).getNextStartedActivity().getDataString())
            .isEqualTo(AboutLinks.CHANGELOG_URL);
    }

    @Test
    public void footerIsAButtonWithTheGitHubLabelAndNoChevronOrCard() {
        ChangelogPage page = page();
        page.show(loaded(RELEASES));

        TextView button = AboutFixtures.findText(page, ChangelogPage.FOOTER);

        Assertions.assertThat(button.getAccessibilityClassName().toString()).isEqualTo("android.widget.Button");
        Assertions.assertThat(button.isClickable()).isTrue();
        Assertions.assertThat(button.getParent()).isSameAs(page);
        Assertions.assertThat(button.getCompoundDrawablesRelative()[0]).isNotNull();
        Assertions.assertThat(button.getCompoundDrawablesRelative()[2]).isNull();
        Assertions.assertThat(button.getMinimumHeight()).isGreaterThanOrEqualTo(this.host.style().dp(48));
    }

    @Test
    public void installedChipIsTheEndChildOfTheHeadingRowInLtr() {
        ChangelogPage page = laidOut(View.LAYOUT_DIRECTION_LTR);

        TextView chip = AboutFixtures.findText(page, ChangelogPage.INSTALLED);
        TextView heading = AboutFixtures.findText(page, "1.95.0 (2026-12-02)");

        ViewGroup row = (ViewGroup) chip.getParent();
        Assertions.assertThat(heading.getParent()).isSameAs(row);
        Assertions.assertThat(row.indexOfChild(chip)).isEqualTo(row.getChildCount() - 1);
        Assertions.assertThat(chip.getRight()).isEqualTo(row.getWidth());
        Assertions.assertThat(heading.getLeft()).isEqualTo(0);
    }

    @Test
    public void installedChipIsTheEndChildOfTheHeadingRowInRtl() {
        ChangelogPage page = laidOut(View.LAYOUT_DIRECTION_RTL);

        TextView chip = AboutFixtures.findText(page, ChangelogPage.INSTALLED);
        TextView heading = AboutFixtures.findText(page, "1.95.0 (2026-12-02)");

        ViewGroup row = (ViewGroup) chip.getParent();
        Assertions.assertThat(chip.getLeft()).isEqualTo(0);
        Assertions.assertThat(heading.getRight()).isEqualTo(row.getWidth());
    }

    @Test
    public void installedChipIsAbsentWhenNoReleaseIsInstalled() {
        ChangelogPage page = page();

        page.show(loaded(Collections.singletonList(RELEASES.get(1))));

        Assertions.assertThat(AboutFixtures.findText(page, ChangelogPage.INSTALLED)).isNull();
    }

    private ChangelogPage laidOut(int layoutDirection) {
        ChangelogPage page = page();
        page.getContext().getApplicationInfo().flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
        page.show(loaded(RELEASES));
        page.setLayoutDirection(layoutDirection);
        page.measure(View.MeasureSpec.makeMeasureSpec(PAGE_WIDTH_PX, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        page.layout(0, 0, page.getMeasuredWidth(), page.getMeasuredHeight());
        return page;
    }

    @Test
    public void backArrowClosesThePage() {
        AboutContent content = content(true);
        View frame = ChangelogPage.create(content, ChangelogLoader.of(this.activity, content.checkScope));

        AboutFixtures.withDescription(frame, "Back").performClick();

        Assertions.assertThat(this.host.menu.closes).isEqualTo(1);
        Assertions.assertThat(AboutFixtures.visibleTexts(frame)).contains("Changelog");
    }

    @Test
    public void tileOpensThePageWhenTheCheckIsOnAndInternetIsGranted() {
        Shadows.shadowOf(this.activity.getApplication()).grantPermissions(Manifest.permission.INTERNET);

        ChangelogPage.open(content(true));

        Assertions.assertThat(this.host.menu.pages).hasSize(1);
        Assertions.assertThat(Shadows.shadowOf(this.activity).getNextStartedActivity()).isNull();
        Assertions.assertThat(AboutFixtures.visibleTexts(this.host.menu.pages.get(0))).contains("Changelog");
    }

    @Test
    public void tileOpensTheReleasesPageWithoutInternet() {
        ChangelogPage.open(content(true));

        Assertions.assertThat(this.host.menu.pages).isEmpty();
        Assertions.assertThat(Shadows.shadowOf(this.activity).getNextStartedActivity().getDataString())
            .isEqualTo(AboutLinks.CHANGELOG_URL);
    }

    @Test
    public void tileOpensTheReleasesPageWhenTheCheckIsOff() {
        Shadows.shadowOf(this.activity.getApplication()).grantPermissions(Manifest.permission.INTERNET);

        ChangelogPage.open(content(false));

        Assertions.assertThat(this.host.menu.pages).isEmpty();
        Assertions.assertThat(Shadows.shadowOf(this.activity).getNextStartedActivity().getDataString())
            .isEqualTo(AboutLinks.CHANGELOG_URL);
    }

    private void attach(View view) {
        FrameLayout root = new FrameLayout(this.activity);
        this.activity.setContentView(root);
        root.addView(view);
    }

    private static void idle(long millis) {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(millis));
    }

    private static LoadingIndicatorView findIndicator(View root) {
        if (root instanceof LoadingIndicatorView) {
            return (LoadingIndicatorView) root;
        }
        if (root instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                LoadingIndicatorView found = findIndicator(group.getChildAt(index));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

}
