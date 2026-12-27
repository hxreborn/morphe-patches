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

import java.util.HashSet;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.widget.Button;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public final class BugReportDialogTest {

    private static final int PEPPER_ORANGE = 0xFFFF6200;

    private static final int MYDEALZ_GREEN = 0xFF4CA022;

    private static final int TRADINGVIEW_BLUE = 0xFF2962FF;

    private static final int[] ACCENTS = { PEPPER_ORANGE, MYDEALZ_GREEN, TRADINGVIEW_BLUE };

    private final Activity activity = AboutFixtures.activity();

    private Button openForm(boolean dark, int accent) {
        FakeAboutHost host = new FakeAboutHost(this.activity, AboutFixtures.style(this.activity, dark, accent),
                new HashSet<>(), AboutFixtures.BUNDLE);
        return dialog(host).getButton(AlertDialog.BUTTON_POSITIVE);
    }

    private AlertDialog dialog() {
        return dialog(AboutFixtures.host(this.activity, AboutFixtures.BUNDLE));
    }

    private static AlertDialog dialog(FakeAboutHost host) {
        return BugReportDialog.show(AboutFixtures.content(host, "SUPPORTED", "8.22.05", true),
                new DeviceInfo("Pixel 8", "15", "arm64-v8a"));
    }

    @Test
    public void showsTheMessageAndTheFilledFields() {
        AlertDialog dialog = dialog();

        Assertions.assertThat(AboutFixtures.visibleTexts(dialog.getWindow().getDecorView()))
            .contains("Report a bug", BugReportDialog.MESSAGE, "App", "Pepper 8.22.05", "Patches", "1.94.0-dev.9",
                    "Device", "Pixel 8, Android 15", "Architecture", "arm64-v8a");
        Assertions.assertThat(dialog.getButton(AlertDialog.BUTTON_POSITIVE).getText().toString())
            .isEqualTo("Open form");
        Assertions.assertThat(dialog.getButton(AlertDialog.BUTTON_NEGATIVE).getText().toString()).isEqualTo("Cancel");
    }

    @Test
    public void openFormLabelIsReadableInBothThemes() {
        for (boolean dark : new boolean[] { false, true }) {
            for (int accent : ACCENTS) {
                SettingsStyle style = AboutFixtures.style(this.activity, dark, accent);

                Assertions.assertThat(openForm(dark, accent).getCurrentTextColor()).isEqualTo(style.accentText);
            }
        }
    }

    @Test
    public void architectureShowsTheValueTheFormReceives() {
        FakeAboutHost host = AboutFixtures.host(this.activity, AboutFixtures.BUNDLE);
        AlertDialog dialog = BugReportDialog.show(AboutFixtures.content(host, "SUPPORTED", "8.22.05", true),
                new DeviceInfo("Pixel 8", "15", "riscv64"));

        Assertions.assertThat(AboutFixtures.visibleTexts(dialog.getWindow().getDecorView())).contains("riscv64");
    }

    @Test
    public void openFormLaunchesThePrefilledAddress() {
        AlertDialog dialog = dialog();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();

        Intent intent = Shadows.shadowOf(this.activity).getNextStartedActivity();
        Assertions.assertThat(intent.getAction()).isEqualTo(Intent.ACTION_VIEW);
        Assertions.assertThat(intent.getDataString())
            .startsWith(BugReport.FORM_URL)
            .contains("app=Pepper%208.22.05")
            .contains("architecture=arm64-v8a");
    }

    @Test
    public void cancelLaunchesNothing() {
        AlertDialog dialog = dialog();

        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
        ShadowLooper.idleMainLooper();

        Assertions.assertThat(Shadows.shadowOf(this.activity).getNextStartedActivity()).isNull();
    }

}
