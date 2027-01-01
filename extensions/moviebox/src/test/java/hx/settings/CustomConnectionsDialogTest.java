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
package hx.settings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class CustomConnectionsDialogTest {

    private static final String[] REJECTED = { "", "0", "101", "1000", "99999999999", "abc" };

    private static final int[] ACCEPTED = { 1, 5, 50, 100 };

    private final List<Integer> saved = new ArrayList<>();

    private EditText input;

    private Button save;

    @Before
    public void showDialog() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        new CustomConnectionsDialog(activity, new SettingsStyle(activity, Color.BLACK)).show(8, this.saved::add);
        AlertDialog dialog = (AlertDialog) ShadowAlertDialog.getLatestDialog();
        this.save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        ArrayList<View> fields = new ArrayList<>();
        dialog.getWindow()
            .getDecorView()
            .findViewsWithText(fields, "Connections per part", View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
        this.input = (EditText) fields.get(0);
    }

    @Test
    public void startsFromTheSavedNumber() {
        // then
        Assertions.assertThat(this.input.getText().toString()).isEqualTo("8");
        Assertions.assertThat(this.save.isEnabled()).isTrue();
    }

    @Test
    public void savesOnlyAWholeNumberInRange() {
        for (String text : REJECTED) {
            // when
            this.input.setText(text);

            // then
            Assertions.assertThat(this.save.isEnabled()).as(text).isFalse();
        }
        for (int number : ACCEPTED) {
            // when
            this.input.setText(String.valueOf(number));

            // then
            Assertions.assertThat(this.save.isEnabled()).as("%d", number).isTrue();
        }

        // when
        this.save.performClick();
        ShadowLooper.idleMainLooper();

        // then
        Assertions.assertThat(this.saved).isEqualTo(Collections.singletonList(100));
    }

}
