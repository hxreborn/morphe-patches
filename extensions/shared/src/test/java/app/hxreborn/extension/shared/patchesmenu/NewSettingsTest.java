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

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.format.DateUtils;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public class NewSettingsTest {

    private static final String OLD_BUNDLE = "1.0.0";

    private static final String NEW_BUNDLE = "1.1.0";

    private static final long TWO_DAYS_MS = 2 * DateUtils.DAY_IN_MILLIS;

    private final SharedPreferences preferences = RuntimeEnvironment.getApplication()
        .getSharedPreferences(NewSettings.FILE_NAME, Context.MODE_PRIVATE);

    private long nowMs = 1_800_000_000_000L;

    @Test
    public void firstRunMarksNoSetting() {
        Assertions.assertThat(marked(NEW_BUNDLE, "theme", "tabs")).isEmpty();
        Assertions.assertThat(marked(NEW_BUNDLE, "theme", "tabs")).isEmpty();
    }

    @Test
    public void updateMarksItsSettingsUntilTheirSectionIsOpened() {
        // given
        marked(OLD_BUNDLE, "theme");

        // when
        NewSettings updated = menu(NEW_BUNDLE, "theme", "tabs");

        // then
        Assertions.assertThat(updated.unopened()).containsExactly("tabs");
        Assertions.assertThat(marked(NEW_BUNDLE, "theme", "tabs")).containsExactly("tabs");
        updated.open(List.of("theme", "tabs"));
        Assertions.assertThat(updated.opened()).containsExactly("tabs");
        Assertions.assertThat(updated.unopened()).isEmpty();
        Assertions.assertThat(marked(NEW_BUNDLE, "theme", "tabs")).isEmpty();
    }

    @Test
    public void secondLookAtASectionShowsNoMarks() {
        marked(OLD_BUNDLE, "theme");
        NewSettings updated = menu(NEW_BUNDLE, "theme", "tabs");

        updated.open(List.of("tabs"));
        updated.open(List.of("tabs"));

        Assertions.assertThat(updated.opened()).isEmpty();
    }

    @Test
    public void openingOneSectionKeepsTheMarksOfOthers() {
        marked(OLD_BUNDLE, "theme");

        menu(NEW_BUNDLE, "theme", "tabs", "accounts").open(List.of("tabs"));

        Assertions.assertThat(marked(NEW_BUNDLE, "theme", "tabs", "accounts")).containsExactly("accounts");
    }

    @Test
    public void marksLastTwoDaysFromTheFirstLookAfterTheUpdate() {
        // given
        marked(OLD_BUNDLE, "theme");
        this.nowMs += 10 * DateUtils.DAY_IN_MILLIS;
        marked(NEW_BUNDLE, "theme", "tabs");

        // when
        this.nowMs += TWO_DAYS_MS - 1;
        Set<String> beforeTheEnd = marked(NEW_BUNDLE, "theme", "tabs");
        this.nowMs += 1;
        Set<String> afterTheEnd = marked(NEW_BUNDLE, "theme", "tabs");

        // then
        Assertions.assertThat(beforeTheEnd).containsExactly("tabs");
        Assertions.assertThat(afterTheEnd).isEmpty();
        this.nowMs -= TWO_DAYS_MS;
        Assertions.assertThat(marked(NEW_BUNDLE, "theme", "tabs")).isEmpty();
    }

    @Test
    public void nextUpdateMarksOnlyItsOwnSettingsForTwoDays() {
        marked(OLD_BUNDLE, "theme");
        marked(NEW_BUNDLE, "theme", "tabs");
        this.nowMs += TWO_DAYS_MS;

        Assertions.assertThat(marked("1.2.0", "theme", "tabs", "accounts")).containsExactly("accounts");
        this.nowMs += TWO_DAYS_MS - 1;
        Assertions.assertThat(marked("1.2.0", "theme", "tabs", "accounts")).containsExactly("accounts");
    }

    @Test
    public void manySkippedUpdatesMarkEverySettingForTwoDays() {
        // given
        marked(OLD_BUNDLE, "theme");
        this.nowMs += DateUtils.YEAR_IN_MILLIS;
        String[] settings = new String[60];
        for (int index = 0; index < settings.length; index++) {
            settings[index] = "setting_" + index;
        }

        // when
        Set<String> marked = marked("9.0.0", settings);

        // then
        Assertions.assertThat(marked).containsExactlyInAnyOrder(settings);
        this.nowMs += TWO_DAYS_MS;
        Assertions.assertThat(marked("9.0.0", settings)).isEmpty();
    }

    @Test
    public void rowThatAppearsWithoutAnUpdateIsNotNew() {
        marked(NEW_BUNDLE, "theme");

        Assertions.assertThat(marked(NEW_BUNDLE, "theme", "theme_color")).isEmpty();
        Assertions.assertThat(marked("1.2.0", "theme", "theme_color")).isEmpty();
    }

    @Test
    public void rowThatReturnsAfterAnUpdateIsNotNew() {
        marked(OLD_BUNDLE, "theme", "tabs");
        marked(OLD_BUNDLE, "theme");

        Assertions.assertThat(marked(NEW_BUNDLE, "theme", "tabs")).isEmpty();
    }

    @Test
    public void olderBundleAndBackKeepsSeenSettingsSeen() {
        marked(OLD_BUNDLE, "theme");
        menu(NEW_BUNDLE, "theme", "tabs").open(List.of("tabs"));

        Assertions.assertThat(marked(OLD_BUNDLE, "theme")).isEmpty();
        Assertions.assertThat(marked(NEW_BUNDLE, "theme", "tabs")).isEmpty();
    }

    private Set<String> marked(String bundleVersion, String... keys) {
        return menu(bundleVersion, keys).unopened();
    }

    private NewSettings menu(String bundleVersion, String... keys) {
        NewSettings settings = new NewSettings(this.preferences, bundleVersion);
        settings.record(Arrays.asList(keys), this.nowMs);
        return settings;
    }

}
