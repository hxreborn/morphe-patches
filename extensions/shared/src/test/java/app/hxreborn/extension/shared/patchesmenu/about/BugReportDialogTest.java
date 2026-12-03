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

import java.util.HashSet;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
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

    private static final double MINIMUM_LABEL_CONTRAST = 4.5;

    private final Activity activity = AboutFixtures.activity();

    private Button openForm(boolean dark, int accent) {
        FakeAboutHost host = new FakeAboutHost(this.activity, AboutFixtures.style(this.activity, dark, accent),
                new HashSet<>(), AboutFixtures.BUNDLE);
        return dialog(host).getButton(AlertDialog.BUTTON_POSITIVE);
    }

    private static int fillColor(Button button) {
        RippleDrawable ripple = (RippleDrawable) ((InsetDrawable) button.getBackground()).getDrawable();
        return ((GradientDrawable) ripple.getDrawable(0)).getColor().getDefaultColor();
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
    @Config(sdk = 30)
    public void openFormFillsWithTheAccentInBothThemes() {
        for (boolean dark : new boolean[] { false, true }) {
            for (int accent : ACCENTS) {
                Button open = openForm(dark, accent);

                Assertions.assertThat(open.getBackgroundTintList()).isNull();
                Assertions.assertThat(fillColor(open)).isEqualTo(accent);
            }
        }
    }

    @Test
    public void openFormLabelTakesTheHigherContrastColor() {
        for (boolean dark : new boolean[] { false, true }) {
            for (int accent : ACCENTS) {
                int label = openForm(dark, accent).getCurrentTextColor();
                int other = (label == Color.BLACK) ? Color.WHITE : Color.BLACK;

                Assertions.assertThat(label).isIn(Color.BLACK, Color.WHITE);
                Assertions.assertThat(SettingsStyle.contrastRatio(label, accent))
                    .isGreaterThanOrEqualTo(MINIMUM_LABEL_CONTRAST)
                    .isGreaterThanOrEqualTo(SettingsStyle.contrastRatio(other, accent));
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
