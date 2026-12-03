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
import android.view.ViewGroup;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.shared.patchesmenu.PatchesMenuDialog;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.TestPatchesSettingsActivity;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class MenuAboutHostDialogTest {

    private static final String SWITCH_PATCH = "AMOLED dark theme";

    private static final String CHOICE_PATCH = "Material You accent";

    private final TestPatchesSettingsActivity activity = Robolectric.buildActivity(TestPatchesSettingsActivity.class)
        .setup()
        .get();

    private final PatchesMenuDialog dialog = new PatchesMenuDialog(this.activity, 0);

    private final View menuScreen = new View(this.activity);

    private final PatchesSettingsDialogBase menu = new PatchesSettingsDialogBase(this.activity, this.dialog) {
        @Override
        public SettingsStyle style() {
            return MenuAboutHostDialogTest.this.activity.style();
        }

        @Override
        public SettingsRows rows() {
            return MenuAboutHostDialogTest.this.activity.rows();
        }

        @Override
        protected View createContent() {
            return new View(MenuAboutHostDialogTest.this.activity);
        }
    };

    private final MenuAboutHost host = new MenuAboutHost(this.menu);

    public MenuAboutHostDialogTest() {
        this.dialog.setContentView(this.menuScreen);
    }

    @Test
    public void addAppendsOneAboutRow() {
        List<View> rows = new ArrayList<>();

        MenuAboutHost.add(this.menu, rows);

        Assertions.assertThat(rows).hasSize(1);
        Assertions.assertThat(rows.get(0).getContentDescription().toString()).startsWith(AboutMenuRow.TITLE);
    }

    @Test
    public void sharesTheDialogActivityStyleAndRows() {
        Assertions.assertThat(this.host.activity()).isSameAs(this.activity);
        Assertions.assertThat(this.host.menu()).isSameAs(this.menu);
        Assertions.assertThat(this.host.style()).isSameAs(this.activity.style());
        Assertions.assertThat(this.host.rows()).isSameAs(this.activity.rows());
    }

    @Test
    public void appliedPatchNamesDefaultToTheTrackedPatches() {
        this.menu.rows()
            .patchStates()
            .trackSwitch(SWITCH_PATCH, this.menu.setting("switch_key", RestartPolicy.LIVE, () -> true));
        this.menu.rows().patchStates().report(CHOICE_PATCH, false);

        Assertions.assertThat(this.host.appliedPatchNames()).containsExactly(SWITCH_PATCH, CHOICE_PATCH);
        Assertions.assertThat(this.host.switchState(SWITCH_PATCH)).isEqualTo(SwitchState.ON);
        Assertions.assertThat(this.host.switchState(CHOICE_PATCH)).isEqualTo(SwitchState.OFF);
    }

    @Test
    public void usesTheSmallTopAppBarByDefault() {
        Assertions.assertThat(this.host.usesLargeTopAppBar()).isFalse();
    }

    @Test
    public void closePageReturnsToTheMenu() {
        this.host.menu().openPage(new View(this.activity));

        this.host.menu().closePage();

        Assertions.assertThat(content().getChildAt(0)).isSameAs(this.menuScreen);
    }

    @Test
    @SuppressWarnings("deprecation")
    public void systemBackReturnsToTheMenu() {
        View page = new View(this.activity);
        this.host.menu().openPage(page);
        Assertions.assertThat(content().getChildAt(0)).isSameAs(page);

        this.dialog.onBackPressed();

        Assertions.assertThat(content().getChildAt(0)).isSameAs(this.menuScreen);
    }

    private ViewGroup content() {
        return this.dialog.findViewById(android.R.id.content);
    }

}
