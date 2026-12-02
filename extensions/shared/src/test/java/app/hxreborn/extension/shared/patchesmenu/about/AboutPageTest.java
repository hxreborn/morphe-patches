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

import java.util.List;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.os.SystemClock;
import android.view.View;
import android.widget.FrameLayout;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public final class AboutPageTest {

    private final Activity activity = AboutFixtures.activity();

    private final FakeAboutHost host = AboutFixtures.host(this.activity, AboutFixtures.BUNDLE, "AMOLED dark theme",
            "Disable analytics");

    private static final String CACHE_FILE = "hx_patches_about";

    private View page() {
        return AboutPage.create(AboutFixtures.content(this.host, "SUPPORTED", "8.22.05", true));
    }

    @Test
    public void showsPatchStatusLinksAndKofi() {
        List<String> texts = AboutFixtures.visibleTexts(page());

        Assertions.assertThat(texts)
            .contains("About", "hxreborn patches", "Patch status", "2 of 4 applied", "Links", "GitHub", "Changelog",
                    "Report a bug", "Support on Ko-fi");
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
    public void reportABugTileOpensTheDialog() {
        View page = page();

        AboutFixtures.clickableWithText(page, "Report a bug").performClick();

        Assertions.assertThat(org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog()).isNotNull();
    }

    @Test
    public void linkTilesOpenTheirAddresses() {
        View page = page();

        Assertions.assertThat(openedBy(page, "GitHub")).isEqualTo(AboutLinks.GITHUB_URL);
        Assertions.assertThat(openedBy(page, "Changelog")).isEqualTo(AboutLinks.CHANGELOG_URL);
        Assertions.assertThat(openedBy(page, "Support on Ko-fi")).isEqualTo(AboutLinks.KOFI_URL);
    }

    @Test
    public void summaryCardShowsAResultStoredWhilePatchStatusWasOpen() {
        Shadows.shadowOf(this.activity.getApplication()).grantPermissions(Manifest.permission.INTERNET);
        View page = page();
        Assertions.assertThat(AboutFixtures.visibleTexts(page)).doesNotContain("Up to date");
        storeUpToDate();

        FrameLayout root = new FrameLayout(this.activity);
        this.activity.setContentView(root);
        root.addView(page);
        ShadowLooper.idleMainLooper();

        Assertions.assertThat(AboutFixtures.visibleTexts(page)).contains("Up to date");
    }

    private void storeUpToDate() {
        this.activity.getApplicationContext()
            .getSharedPreferences(CACHE_FILE, Context.MODE_PRIVATE)
            .edit()
            .putString("key", "dev|" + AboutFixtures.BUNDLE)
            .putString("status", "UP_TO_DATE")
            .putString("live", AboutFixtures.BUNDLE)
            .putString("changes_v2", "[]")
            .putLong("checked_wall", System.currentTimeMillis())
            .putLong("attempt_elapsed", SystemClock.elapsedRealtime())
            .commit();
    }

    private String openedBy(View page, String label) {
        AboutFixtures.clickableWithText(page, label).performClick();
        return org.robolectric.Shadows.shadowOf(this.activity).getNextStartedActivity().getDataString();
    }

}
