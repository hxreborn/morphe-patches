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

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.AppLanguage;
import app.morphe.extension.shared.settings.BaseSettings;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.util.ReflectionHelpers;

import app.hxreborn.extension.shared.patchesmenu.MenuConfirmation;
import app.hxreborn.extension.shared.patchesmenu.MenuLanguage;
import app.hxreborn.extension.shared.patchesmenu.TestPatchesSettingsActivity;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 })
public final class LanguageRowTest {

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private final Activity activity = AboutFixtures.activity();

    private FakeAboutHost host;

    @Before
    public void setContext() {
        Utils.setContext(this.activity.getApplicationContext());
        this.host = AboutFixtures.host(this.activity, AboutFixtures.BUNDLE);
    }

    @After
    public void restoreSystemDefault() {
        MenuLanguage.select(Locale.ROOT);
    }

    private void addTranslations(String... folders) throws IOException {
        File archive = this.folder.newFile("translations.apk");
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(archive))) {
            for (String name : folders) {
                zip.putNextEntry(new ZipEntry("assets/morphe/strings/" + name + ".json"));
                zip.write("{}".getBytes(StandardCharsets.UTF_8));
            }
        }
        ReflectionHelpers.callInstanceMethod(this.activity.getAssets(), "addAssetPath",
                ReflectionHelpers.ClassParameter.from(String.class, archive.getPath()));
    }

    private AlertDialog openList() {
        LanguageRow.create(AboutFixtures.content(this.host, "SUPPORTED", "8.22.05", true)).performClick();
        return (AlertDialog) ShadowAlertDialog.getLatestAlertDialog();
    }

    private static TextView feedbackLine(AlertDialog dialog) {
        ListView list = dialog.getListView();
        ListAdapter adapter = list.getAdapter();
        View footer = adapter.getView(adapter.getCount() - 1, null, list);
        return (TextView) ((ViewGroup) footer).getChildAt(0);
    }

    private static List<String> labels(AlertDialog dialog) {
        ListView list = dialog.getListView();
        List<String> labels = new ArrayList<>();
        for (int index = 0; index < list.getAdapter().getCount() - list.getFooterViewsCount(); index++) {
            labels.add(list.getAdapter().getItem(index).toString());
        }
        return labels;
    }

    private static String checkedLabel(AlertDialog dialog) {
        return labels(dialog).get(dialog.getListView().getCheckedItemPosition());
    }

    private void pick(String label) {
        AlertDialog dialog = openList();
        ListView list = dialog.getListView();
        int position = labels(dialog).indexOf(label);
        list.performItemClick(list.getAdapter().getView(position, null, list), position, position);
        ShadowLooper.idleMainLooper();
    }

    private static Locale menuLocale() {
        return Utils.getContext().getResources().getConfiguration().locale;
    }

    @Test
    public void englishOnlyListHasNoFeedbackLine() {
        AlertDialog dialog = openList();

        Assertions.assertThat(dialog.getListView().getFooterViewsCount()).isZero();
    }

    @Test
    public void translatedListAsksForImprovementsBelowTheLanguages() throws IOException {
        addTranslations("ru");

        AlertDialog dialog = openList();

        Assertions.assertThat(dialog.getListView().getFooterViewsCount()).isOne();
        Assertions.assertThat(feedbackLine(dialog).getText().toString())
            .isEqualTo("Missing your language or spotted a mistake? Help on GitHub");
    }

    @Test
    public void feedbackLineOpensTheTranslationsFolder() throws IOException {
        addTranslations("ru");

        feedbackLine(openList()).performClick();

        Intent intent = Shadows.shadowOf(this.activity).getNextStartedActivity();
        Assertions.assertThat(intent.getAction()).isEqualTo(Intent.ACTION_VIEW);
        Assertions.assertThat(intent.getDataString())
            .isEqualTo("https://github.com/hxreborn/morphe-patches/tree/dev/patches/src/main/resources/addresources");
    }

    @Test
    public void listsBothChineseScriptsByTheirOwnNames() throws IOException {
        addTranslations("zh-rCN", "zh-rTW");

        Assertions.assertThat(labels(openList())).containsExactly("System default", "English", "简体中文", "繁體中文");
    }

    @Test
    public void menuResetReturnsToTheSystemLanguage() throws IOException {
        // given
        Locale system = menuLocale();
        addTranslations("ru");
        pick("Русский");
        List<Locale> duringReset = new ArrayList<>();

        // when
        TestPatchesSettingsActivity menu = Robolectric.buildActivity(TestPatchesSettingsActivity.class).setup().get();
        MenuConfirmation.reset(menu, () -> duringReset.add(menuLocale())).confirm();

        // then
        Assertions.assertThat(duringReset).containsExactly(system);
        Assertions.assertThat(MenuLanguage.selected()).isEqualTo(Locale.ROOT);
    }

    @Test
    public void pageResetKeepsThePickedLanguage() throws IOException {
        // given
        addTranslations("ru");
        pick("Русский");

        // when
        MenuConfirmation.reset(this.activity, "Reset the bar?", "Restores the bar", () -> {
        }).confirm();

        // then
        Assertions.assertThat(MenuLanguage.selected()).isEqualTo(Locale.forLanguageTag("ru"));
    }

    @Test
    public void pickedRegionalLanguageIsApplied() throws IOException {
        addTranslations("zh-rCN", "zh-rTW");

        pick("繁體中文");

        Assertions.assertThat(menuLocale()).isEqualTo(Locale.TRADITIONAL_CHINESE);
        Assertions.assertThat(checkedLabel(openList())).isEqualTo("繁體中文");
        Assertions.assertThat(this.host.menu.restartPrompts).isEqualTo(1);
    }

    @Test
    public void systemDefaultDropsThePickedLanguage() throws IOException {
        addTranslations("zh-rCN", "zh-rTW");
        pick("繁體中文");

        pick("System default");

        Assertions.assertThat(MenuLanguage.selected()).isEqualTo(Locale.ROOT);
        Assertions.assertThat(menuLocale()).isNotEqualTo(Locale.TRADITIONAL_CHINESE);
    }

    @Test
    public void pickedLanguageReturnsAfterTheContextIsReset() throws IOException {
        addTranslations("zh-rCN", "zh-rTW");
        pick("繁體中文");
        Utils.setContext(this.activity.getApplicationContext());

        openList();

        Assertions.assertThat(menuLocale()).isEqualTo(Locale.TRADITIONAL_CHINESE);
    }

    @Test
    public void earlierLibraryChoiceStaysSelected() throws IOException {
        addTranslations("bg", "ru");
        BaseSettings.MORPHE_LANGUAGE.save(AppLanguage.RU);

        AlertDialog dialog = openList();

        Assertions.assertThat(checkedLabel(dialog)).isEqualTo("Русский");
        Assertions.assertThat(menuLocale().getLanguage()).isEqualTo("ru");
        Assertions.assertThat(BaseSettings.MORPHE_LANGUAGE.get()).isEqualTo(AppLanguage.DEFAULT);
    }

    @Test
    public void systemDefaultReplacesAnEarlierLibraryChoice() throws IOException {
        addTranslations("ru");
        BaseSettings.MORPHE_LANGUAGE.save(AppLanguage.RU);

        pick("System default");

        Assertions.assertThat(checkedLabel(openList())).isEqualTo("System default");
        Assertions.assertThat(menuLocale().getLanguage()).isNotEqualTo("ru");
    }

}
