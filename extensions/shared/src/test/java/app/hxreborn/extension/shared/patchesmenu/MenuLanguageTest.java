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

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import android.content.Context;
import app.morphe.extension.shared.Utils;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 })
public final class MenuLanguageTest {

    private static final Locale BULGARIAN = Locale.forLanguageTag("bg");

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private final Context application = RuntimeEnvironment.getApplication();

    @Before
    public void addTranslations() throws IOException {
        File archive = this.folder.newFile("translations.apk");
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(archive))) {
            for (Map.Entry<String, String> title : TranslatedResources.TITLES.entrySet()) {
                zip.putNextEntry(new ZipEntry("assets/morphe/strings/" + title.getKey() + ".json"));
                String json = "{\"" + TranslatedResources.TITLE_NAME + "\":\"" + title.getValue() + "\"}";
                zip.write(json.getBytes(StandardCharsets.UTF_8));
            }
        }
        ReflectionHelpers.callInstanceMethod(this.application.getAssets(), "addAssetPath",
                ReflectionHelpers.ClassParameter.from(String.class, archive.getPath()));
        showEnglish();
    }

    @After
    public void restoreSystemDefault() {
        MenuLanguage.select(Locale.ROOT);
        MenuLanguage.apply(this.application);
    }

    private void showEnglish() {
        Context english = new MislabeledLanguageContext(this.application, Locale.ENGLISH, Locale.ENGLISH);
        Utils.setContext(english);
        Assertions.assertThat(title(english)).isEqualTo(TranslatedResources.ENGLISH_TITLE);
    }

    private static String title(Context app) {
        return MenuStrings.text(app, TranslatedResources.TITLE_NAME, TranslatedResources.ENGLISH_TITLE);
    }

    private static void pick(Context app, Locale language) {
        MenuLanguage.select(language);
        MenuLanguage.apply(app);
    }

    @Test
    public void pickedLanguageShowsWhenAnEnglishAppAlreadyReportsIt() {
        // given
        Context app = new MislabeledLanguageContext(this.application, Locale.ENGLISH, BULGARIAN);
        MenuLanguage.apply(app);
        Assertions.assertThat(title(app)).isEqualTo(TranslatedResources.ENGLISH_TITLE);

        // when
        pick(app, BULGARIAN);

        // then
        Assertions.assertThat(title(app)).isEqualTo("Език");
    }

    @Test
    public void pickedLanguageReplacesTheTranslationTheAppShows() {
        // given
        Context app = new MislabeledLanguageContext(this.application, Locale.forLanguageTag("ru"), BULGARIAN);
        MenuLanguage.apply(app);
        Assertions.assertThat(title(app)).isEqualTo("Язык");

        // when
        pick(app, BULGARIAN);

        // then
        Assertions.assertThat(title(app)).isEqualTo("Език");
    }

    @Test
    public void systemDefaultReturnsToTheLanguageTheAppShows() {
        // given
        Context app = new MislabeledLanguageContext(this.application, Locale.ENGLISH, BULGARIAN);
        pick(app, BULGARIAN);
        Assertions.assertThat(title(app)).isEqualTo("Език");

        // when
        pick(app, Locale.ROOT);

        // then
        Assertions.assertThat(title(app)).isEqualTo(TranslatedResources.ENGLISH_TITLE);
    }

}
