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
package app.hxreborn.extension.shared.patchesmenu.about.translation;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;

import app.hxreborn.extension.shared.patchesmenu.MenuLanguage;
import app.hxreborn.extension.shared.patchesmenu.about.AboutContent;
import app.hxreborn.extension.shared.patchesmenu.about.AboutFixtures;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 })
public final class ChangelogLanguageRowTest {

    private final Activity activity = AboutFixtures.activity();

    private final AboutContent content = AboutFixtures.content(AboutFixtures.host(this.activity, AboutFixtures.BUNDLE),
            "SUPPORTED", "8.22.05", true);

    private int changes;

    private final LinearLayout row = ChangelogLanguageRow.create(this.content, () -> this.changes++);

    @After
    public void followThePhoneAgain() {
        MenuLanguage.setChangelogLanguage(this.activity, Locale.ROOT);
        MenuLanguage.select(Locale.ROOT);
    }

    private static List<String> labels() {
        ListView list = ((AlertDialog) ShadowAlertDialog.getLatestAlertDialog()).getListView();
        List<String> labels = new ArrayList<>();
        for (int index = 0; index < list.getAdapter().getCount(); index++) {
            labels.add(list.getAdapter().getItem(index).toString());
        }
        return labels;
    }

    private void pick(String label) {
        this.row.performClick();
        ListView list = ((AlertDialog) ShadowAlertDialog.getLatestAlertDialog()).getListView();
        int position = labels().indexOf(label);
        list.performItemClick(list.getAdapter().getView(position, null, list), position, position);
        ShadowLooper.idleMainLooper();
    }

    @Test
    public void rowStartsOnAutomatic() {
        Assertions.assertThat(AboutFixtures.visibleTexts(this.row))
            .containsExactly(ChangelogLanguagePicker.TITLE, ChangelogLanguagePicker.AUTOMATIC);
    }

    @Test
    public void automaticNamesTheLanguageItUses() {
        MenuLanguage.select(Locale.forLanguageTag("ru"));

        LinearLayout russian = ChangelogLanguageRow.create(this.content, () -> {
        });

        Assertions.assertThat(AboutFixtures.visibleTexts(russian)).contains("Automatic (Русский)");
    }

    @Test
    public void listStartsWithAutomaticAndNamesEachLanguageOnceInItsOwnWords() {
        this.row.performClick();

        Assertions.assertThat(labels())
            .startsWith(ChangelogLanguagePicker.AUTOMATIC)
            .contains("Español", "Русский", "Deutsch", "简体中文", "繁體中文")
            .doesNotContain("English")
            .doesNotHaveDuplicates();
    }

    @Test
    public void pickedLanguageIsSavedShownAndReported() {
        pick("Deutsch");

        Assertions.assertThat(MenuLanguage.changelogLanguage(this.activity)).isEqualTo(Locale.GERMAN);
        Assertions.assertThat(AboutFixtures.visibleTexts(this.row)).contains("Deutsch");
        Assertions.assertThat(this.changes).isEqualTo(1);
        pick(ChangelogLanguagePicker.AUTOMATIC);
        Assertions.assertThat(MenuLanguage.changelogLanguage(this.activity)).isEqualTo(Locale.ROOT);
        Assertions.assertThat(AboutFixtures.visibleTexts(this.row)).contains(ChangelogLanguagePicker.AUTOMATIC);
    }

    private static EditText searchInput(View root) {
        if (root instanceof EditText input) {
            return input;
        }
        if (root instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                EditText input = searchInput(group.getChildAt(index));
                if (input != null) {
                    return input;
                }
            }
        }
        return null;
    }

    private static void search(String query) {
        searchInput(ShadowAlertDialog.getLatestAlertDialog().getWindow().getDecorView()).setText(query);
        ShadowLooper.idleMainLooper();
    }

    @Test
    public void searchFindsALanguageByItsOwnAndItsEnglishNameWithoutAccents() {
        this.row.performClick();

        for (String query : new String[] { "espanol", "Spanish", "SPAN" }) {
            search(query);
            Assertions.assertThat(labels()).containsExactly("Español");
        }
        search("chinese");
        Assertions.assertThat(labels()).containsExactlyInAnyOrder("简体中文", "繁體中文");
        search("zzzz");
        Assertions.assertThat(labels()).isEmpty();
        search("");
        Assertions.assertThat(labels()).startsWith(ChangelogLanguagePicker.AUTOMATIC).contains("Deutsch");
    }

    @Test
    public void languagePickedFromTheSearchResultIsTheOneSaved() {
        this.row.performClick();
        search("german");
        ListView list = ((AlertDialog) ShadowAlertDialog.getLatestAlertDialog()).getListView();

        list.performItemClick(list.getAdapter().getView(0, null, list), 0, 0);
        ShadowLooper.idleMainLooper();

        Assertions.assertThat(MenuLanguage.changelogLanguage(this.activity)).isEqualTo(Locale.GERMAN);
    }

}
