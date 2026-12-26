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

import java.util.List;

import android.Manifest;
import android.app.Activity;
import android.view.View;
import android.widget.FrameLayout;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import app.hxreborn.extension.shared.patchesmenu.update.StoredUpdateResult;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public final class AboutPageTest {

    private final Activity activity = AboutFixtures.activity();

    private final FakeAboutHost host = AboutFixtures.host(this.activity, AboutFixtures.BUNDLE, "AMOLED dark theme",
            "Disable analytics");

    private View page() {
        return AboutPage.create(AboutFixtures.content(this.host, "SUPPORTED", "8.22.05", true));
    }

    @Test
    public void showsPatchRowsAndLinks() {
        List<String> texts = AboutFixtures.visibleTexts(page());

        Assertions.assertThat(texts)
            .contains("About", "hxreborn patches", "Patch status", "2 of 4 applied", "Changelog", "Report a bug",
                    "Links", "GitHub", "Support development", "Made by hxreborn");
    }

    @Test
    public void backArrowClosesThePage() {
        View page = page();

        AboutFixtures.withDescription(page, "Back").performClick();

        Assertions.assertThat(this.host.menu.closes).isEqualTo(1);
    }

    @Test
    public void patchStatusRowOpensThePatchStatusPage() {
        View page = page();

        AboutFixtures.clickableWithText(page, "Patch status").performClick();

        Assertions.assertThat(this.host.menu.pages).hasSize(1);
        Assertions.assertThat(AboutFixtures.visibleTexts(this.host.menu.pages.get(0)))
            .contains("Applied (2)", "Not applied (2)");
    }

    @Test
    public void changelogRowOpensTheChangelogPage() {
        Shadows.shadowOf(this.activity.getApplication()).grantPermissions(Manifest.permission.INTERNET);
        View page = page();

        AboutFixtures.clickableWithText(page, "Changelog").performClick();

        Assertions.assertThat(this.host.menu.pages).hasSize(1);
        Assertions.assertThat(AboutFixtures.visibleTexts(this.host.menu.pages.get(0))).contains("Changelog");
    }

    @Test
    public void licenseRowOpensTheLicensePage() {
        View page = page();

        AboutFixtures.clickableWithText(page, "License").performClick();

        Assertions.assertThat(this.host.menu.pages).hasSize(1);
    }

    @Test
    public void reportABugRowOpensTheDialog() {
        View page = page();

        AboutFixtures.clickableWithText(page, "Report a bug").performClick();

        Assertions.assertThat(org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog()).isNotNull();
    }

    @Test
    public void linksOpenTheirAddressesWithoutInternetAccess() {
        View page = page();

        Assertions.assertThat(openedBy(page, "Changelog")).isEqualTo(AboutLinks.CHANGELOG_URL);
        Assertions.assertThat(openedBy(page, "GitHub")).isEqualTo(AboutLinks.GITHUB_URL);
        Assertions.assertThat(openedBy(page, "Support development")).isEqualTo(AboutLinks.KOFI_URL);
        Assertions.assertThat(openedBy(page, "Made by hxreborn")).isEqualTo(AboutLinks.AUTHOR_URL);
    }

    @Test
    public void summaryCardShowsAResultStoredWhilePatchStatusWasOpen() {
        Shadows.shadowOf(this.activity.getApplication()).grantPermissions(Manifest.permission.INTERNET);
        View page = page();
        Assertions.assertThat(AboutFixtures.visibleTexts(page)).doesNotContain("Up to date");
        StoredUpdateResult.storeUpToDate(this.activity, AboutFixtures.BUNDLE);

        FrameLayout root = new FrameLayout(this.activity);
        this.activity.setContentView(root);
        root.addView(page);
        ShadowLooper.idleMainLooper();

        Assertions.assertThat(AboutFixtures.visibleTexts(page)).contains("Up to date");
    }

    private String openedBy(View page, String label) {
        AboutFixtures.clickableWithText(page, label).performClick();
        return org.robolectric.Shadows.shadowOf(this.activity).getNextStartedActivity().getDataString();
    }

}
