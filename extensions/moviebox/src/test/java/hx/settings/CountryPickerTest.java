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
import java.util.List;
import java.util.Locale;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ListView;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class CountryPickerTest {

    private final List<String> chosen = new ArrayList<>();

    private final Locale locale = Locale.getDefault();

    private AlertDialog dialog;

    private ListView list;

    private EditText search;

    @Before
    public void showPicker() {
        Locale.setDefault(Locale.ENGLISH);
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        new CountryPicker(activity, new SettingsStyle(activity, Color.BLACK), "IN").show(this.chosen::add);
        this.dialog = (AlertDialog) ShadowAlertDialog.getLatestDialog();
        findViews(this.dialog.getWindow().getDecorView());
    }

    @After
    public void restoreLocale() {
        Locale.setDefault(this.locale);
    }

    @Test
    public void listsAutomaticFirstAndTicksTheSavedCountry() {
        Assertions.assertThat(names())
            .startsWith("\uD83C\uDF10  Automatic", "\uD83C\uDDE6\uD83C\uDDEB  Afghanistan")
            .contains("\uD83C\uDDEE\uD83C\uDDF3  India");
        Assertions.assertThat(this.list.getItemAtPosition(this.list.getCheckedItemPosition()))
            .isEqualTo("\uD83C\uDDEE\uD83C\uDDF3  India");
    }

    @Test
    public void choosesFromTheFilteredCountries() {
        // when
        this.search.setText("indo");
        this.list.performItemClick(null, 0, 0);

        // then
        Assertions.assertThat(names()).containsExactly("\uD83C\uDDEE\uD83C\uDDE9  Indonesia");
        Assertions.assertThat(this.chosen).containsExactly("ID");
        Assertions.assertThat(this.dialog.isShowing()).isFalse();
    }

    private List<String> names() {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < this.list.getCount(); i++) {
            names.add((String) this.list.getItemAtPosition(i));
        }
        return names;
    }

    private void findViews(View view) {
        if (view instanceof EditText) {
            this.search = (EditText) view;
        }
        if (view instanceof ListView && ((ListView) view).getChoiceMode() == ListView.CHOICE_MODE_SINGLE) {
            this.list = (ListView) view;
        }
        if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                findViews(((ViewGroup) view).getChildAt(i));
            }
        }
    }

}
