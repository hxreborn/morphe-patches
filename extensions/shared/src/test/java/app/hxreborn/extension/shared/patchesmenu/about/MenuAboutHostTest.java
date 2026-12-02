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

import java.util.ArrayList;
import java.util.List;

import android.view.View;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.shared.patchesmenu.MenuAboutRows;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.TestPatchesSettingsActivity;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class MenuAboutHostTest {

    private static final String SWITCH_PATCH = "AMOLED dark theme";

    private static final String CHOICE_PATCH = "Material You accent";

    private static final String UNTRACKED_PATCH = "Disable analytics";

    private static final String SWITCH_TITLE = "Prefer AMOLED in dark mode";

    private static final String START_PAGE = "Home";

    private final TestPatchesSettingsActivity activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class)
        .setup()
        .get();

    private final MenuAboutHost host = new MenuAboutHost(this.activity);

    @Test
    public void addAppendsOneAboutRow() {
        List<View> rows = new ArrayList<>();

        MenuAboutHost.add(this.activity, rows);

        Assertions.assertThat(rows).hasSize(1);
        Assertions.assertThat(rows.get(0).getContentDescription().toString()).startsWith(AboutMenuRow.TITLE);
    }

    @Test
    public void unpatchedStubAddsNoAboutRow() {
        List<View> rows = new ArrayList<>();

        MenuAboutRows.add(this.activity, rows);

        Assertions.assertThat(rows).isEmpty();
    }

    @Test
    public void sharesTheActivityStyleAndRows() {
        Assertions.assertThat(this.host.activity()).isSameAs(this.activity);
        Assertions.assertThat(this.host.menu()).isSameAs(this.activity);
        Assertions.assertThat(this.host.style()).isSameAs(this.activity.style());
        Assertions.assertThat(this.host.rows()).isSameAs(this.activity.rows());
    }

    @Test
    public void switchStateFollowsATrackedPatchSwitch() {
        boolean[] enabled = { true };
        this.activity.rows()
            .patchSwitchRow(this.activity.rows().card(), 0, SWITCH_PATCH, "", true,
                    this.activity.setting("switch_key", RestartPolicy.LIVE, () -> enabled[0]), (checked) -> {
                    });

        Assertions.assertThat(this.host.switchState(SWITCH_PATCH)).isEqualTo(SwitchState.ON);
        enabled[0] = false;
        Assertions.assertThat(this.host.switchState(SWITCH_PATCH)).isEqualTo(SwitchState.OFF);
    }

    @Test
    public void patchSwitchRowTracksThePatchNameBehindItsTitle() {
        this.activity.rows()
            .patchSwitchRow(this.activity.rows().card(), 0, SWITCH_PATCH, SWITCH_TITLE, "", false,
                    this.activity.setting("switch_key", RestartPolicy.LIVE, () -> false), (checked) -> {
                    });

        Assertions.assertThat(this.host.switchState(SWITCH_PATCH)).isEqualTo(SwitchState.OFF);
        Assertions.assertThat(this.host.switchState(SWITCH_TITLE)).isEqualTo(SwitchState.NONE);
    }

    @Test
    public void patchChoiceRowFollowsABooleanSetting() {
        this.activity.rows()
            .patchChoiceRow(this.activity.rows().card(), "", CHOICE_PATCH, "", "",
                    this.activity.setting("choice_key", RestartPolicy.LIVE, () -> false), (setting) -> {
                    });

        Assertions.assertThat(this.host.switchState(CHOICE_PATCH)).isEqualTo(SwitchState.OFF);
    }

    @Test
    public void patchChoiceRowReportsActiveForAValueSetting() {
        this.activity.rows()
            .patchChoiceRow(this.activity.rows().card(), "", CHOICE_PATCH, "", START_PAGE,
                    this.activity.setting("choice_key", RestartPolicy.LIVE, () -> START_PAGE), (setting) -> {
                    });

        Assertions.assertThat(this.host.switchState(CHOICE_PATCH)).isEqualTo(SwitchState.ON);
        Assertions.assertThat(this.host.appliedPatchNames()).containsExactly(CHOICE_PATCH);
    }

    @Test
    public void switchStateFollowsAReportedPatchState() {
        this.activity.rows().patchStates().report(CHOICE_PATCH, true);

        Assertions.assertThat(this.host.switchState(CHOICE_PATCH)).isEqualTo(SwitchState.ON);
    }

    @Test
    public void switchStateIsNoneWithoutATrackedPatch() {
        Assertions.assertThat(this.host.switchState(UNTRACKED_PATCH)).isEqualTo(SwitchState.NONE);
        Assertions.assertThat(this.host.switchState(null)).isEqualTo(SwitchState.NONE);
    }

    @Test
    public void appliedPatchNamesDefaultToTheTrackedPatches() {
        this.activity.rows()
            .patchStates()
            .trackSwitch(SWITCH_PATCH, this.activity.setting("switch_key", RestartPolicy.LIVE, () -> true));
        this.activity.rows().patchStates().report(CHOICE_PATCH, false);

        Assertions.assertThat(this.host.appliedPatchNames()).containsExactly(SWITCH_PATCH, CHOICE_PATCH);
    }

    @Test
    public void appliedPatchNamesAppendTheExtraNames() {
        this.activity.rows().patchStates().report(CHOICE_PATCH, true);
        this.activity.extraPatchNames.add(UNTRACKED_PATCH);
        this.activity.extraPatchNames.add(CHOICE_PATCH);

        Assertions.assertThat(this.host.appliedPatchNames()).containsExactly(CHOICE_PATCH, UNTRACKED_PATCH);
    }

    @Test
    public void clearForgetsTrackedPatches() {
        this.activity.rows().patchStates().report(CHOICE_PATCH, true);

        this.activity.rows().patchStates().clear();

        Assertions.assertThat(this.host.switchState(CHOICE_PATCH)).isEqualTo(SwitchState.NONE);
        Assertions.assertThat(this.host.appliedPatchNames()).isEmpty();
    }

    @Test
    public void usesTheSmallTopAppBarByDefault() {
        Assertions.assertThat(this.host.usesLargeTopAppBar()).isFalse();
    }

    @Test
    public void followsTheLargeTopAppBarOfTheMenu() {
        this.activity.largeTopAppBar = true;

        Assertions.assertThat(this.host.usesLargeTopAppBar()).isTrue();
    }

    @Test
    public void unfilledStubLeavesTheBundleVersionUnset() {
        Assertions.assertThat(this.host.bundleVersion()).isNull();
    }

}
