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

import java.util.Collections;

import android.app.Activity;
import android.view.View;
import android.widget.LinearLayout;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.shared.patchesmenu.update.CheckResult;
import app.hxreborn.extension.shared.patchesmenu.update.UpdateStatus;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public final class AboutMenuRowTest {

    private static final int DOT_INDEX = 2;

    private static final String PLAIN_DESCRIPTION = "About, Pepper 8.22.05, hx v1.94.0-dev.9";

    private final Activity activity = AboutFixtures.activity();

    private final FakeAboutHost host = AboutFixtures.host(this.activity, AboutFixtures.BUNDLE);

    private AboutMenuRow entry() {
        return AboutMenuRow.of(AboutFixtures.content(this.host, "SUPPORTED", "8.22.05", true));
    }

    private static CheckResult result(UpdateStatus status) {
        return new CheckResult(status, "1.94.0-dev.11", Collections.emptyList(), false);
    }

    @Test
    public void showsThreeLines() {
        Assertions.assertThat(AboutFixtures.visibleTexts(entry().view()))
            .containsExactly("About", "Pepper 8.22.05", "hx v1.94.0-dev.9");
    }

    @Test
    public void hidesTheDotAndKeepsPlainDescriptionWithoutAnUpdate() {
        AboutMenuRow entry = entry();

        entry.render(result(UpdateStatus.UP_TO_DATE));

        Assertions.assertThat(((LinearLayout) entry.view()).getChildAt(DOT_INDEX).getVisibility()).isEqualTo(View.GONE);
        Assertions.assertThat(entry.view().getContentDescription().toString()).isEqualTo(PLAIN_DESCRIPTION);
    }

    @Test
    public void showsTheDotAndAnnouncesTheUpdate() {
        AboutMenuRow entry = entry();

        entry.render(result(UpdateStatus.AVAILABLE));

        Assertions.assertThat(((LinearLayout) entry.view()).getChildAt(DOT_INDEX).getVisibility())
            .isEqualTo(View.VISIBLE);
        Assertions.assertThat(entry.view().getContentDescription().toString())
            .isEqualTo(PLAIN_DESCRIPTION + ", update available");
    }

    @Test
    public void dotGoesAwayWhenALaterResultHasNoUpdate() {
        AboutMenuRow entry = entry();
        entry.render(result(UpdateStatus.AVAILABLE));

        entry.onCheckResult(result(UpdateStatus.NOTHING_NEW));

        Assertions.assertThat(((LinearLayout) entry.view()).getChildAt(DOT_INDEX).getVisibility()).isEqualTo(View.GONE);
        Assertions.assertThat(entry.view().getContentDescription().toString()).isEqualTo(PLAIN_DESCRIPTION);
    }

    @Test
    public void tappingOpensTheAboutPage() {
        AboutMenuRow entry = entry();

        entry.view().performClick();

        Assertions.assertThat(this.host.menu.pages).hasSize(1);
        Assertions.assertThat(AboutFixtures.visibleTexts(this.host.menu.pages.get(0)))
            .contains("About", "hxreborn patches");
    }

}
