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
package app.hxreborn.extension.shared.patchesmenu.translation;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

import android.app.Activity;
import android.content.res.Configuration;
import android.os.LocaleList;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.shared.patchesmenu.MenuLanguage;
import app.hxreborn.extension.shared.patchesmenu.update.ChangeEntry;
import app.hxreborn.extension.shared.patchesmenu.update.ChangeType;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogRelease;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 })
public final class TranslationLanguageTest {

    private static final Locale RUSSIAN = Locale.forLanguageTag("ru-RU");

    private static final Locale SPANISH = Locale.forLanguageTag("es-ES");

    private static final List<ChangelogRelease> RELEASES = Collections.singletonList(new ChangelogRelease("1.95.0",
            "2026-12-02", true,
            Collections.singletonList(new ChangeEntry(ChangeType.FIX, "Patches menu", "Fade the scroll edges", null))));

    private final Locale phoneLanguage = Locale.getDefault();

    private final Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

    @Before
    public void followThePhoneInTheMenu() {
        MenuLanguage.apply(this.activity);
    }

    @After
    public void restoreLanguages() {
        MenuLanguage.setChangelogLanguage(this.activity, Locale.ROOT);
        MenuLanguage.select(Locale.ROOT);
        MenuLanguage.apply(this.activity);
        Locale.setDefault(this.phoneLanguage);
    }

    private String language() {
        return TranslationLanguage.code(MenuLanguage.readerLanguages(this.activity));
    }

    @Test
    @Config(sdk = 36)
    public void englishAppOffersTheSecondLanguageOfThePhone() {
        LocaleList phoneLanguages = LocaleList.getDefault();
        try {
            LocaleList.setDefault(new LocaleList(Locale.US, SPANISH));

            Assertions.assertThat(language()).isEqualTo("es");
        } finally {
            LocaleList.setDefault(phoneLanguages);
        }
    }

    @Test
    @Config(sdk = 36)
    public void languageOfThePhoneIsOfferedWhenTheAppReplacedTheDefaultLanguages() {
        LocaleList phoneLanguages = LocaleList.getDefault();
        try {
            LocaleList.setDefault(new LocaleList(Locale.US));
            Configuration configuration = new Configuration(this.activity.getResources().getConfiguration());
            configuration.setLocales(new LocaleList(Locale.US, RUSSIAN));

            List<Locale> languages = MenuLanguage
                .readerLanguages(this.activity.createConfigurationContext(configuration));

            Assertions.assertThat(TranslationLanguage.code(languages)).isEqualTo("ru");
        } finally {
            LocaleList.setDefault(phoneLanguages);
        }
    }

    @Test
    public void englishChosenInTheMenuStillOffersTheLanguageOfThePhone() {
        Locale.setDefault(RUSSIAN);
        MenuLanguage.select(Locale.ENGLISH);

        Assertions.assertThat(language()).isEqualTo("ru");
    }

    @Test
    public void languageChosenInTheMenuIsOfferedOnAnEnglishPhone() {
        MenuLanguage.select(RUSSIAN);

        Assertions.assertThat(language()).isEqualTo("ru");
    }

    @Test
    @Config(qualifiers = "bg-rBG")
    public void languageOfTheAppComesBeforeTheLanguagesOfThePhone() {
        Locale.setDefault(RUSSIAN);

        Assertions.assertThat(language()).isEqualTo("bg");
    }

    @Test
    public void languageGoogleRefusesFallsBackToTheClosestOne() {
        MenuLanguage.select(Locale.forLanguageTag("nn-NO"));
        Assertions.assertThat(language()).isEqualTo("no");

        MenuLanguage.select(Locale.forLanguageTag("gsw-CH"));
        Assertions.assertThat(language()).isEqualTo("de");
    }

    @Test
    public void noLanguageIsKnownWhenEveryLanguageIsEnglish() {
        Assertions.assertThat(language()).isNull();
        ChangelogTranslation translation = ChangelogTranslation.of(this.activity, (name) -> null);
        Assertions.assertThat(translation.isOffered(RELEASES)).isTrue();
        Assertions.assertThat(translation.hasLanguage()).isFalse();
    }

    @Test
    public void languageChosenForTheChangelogComesFirst() {
        MenuLanguage.select(RUSSIAN);

        MenuLanguage.setChangelogLanguage(this.activity, Locale.forLanguageTag("pt-PT"));

        Assertions.assertThat(language()).isEqualTo("pt-PT");
    }

}
