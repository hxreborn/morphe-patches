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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.os.LocaleList;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.AppLanguage;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.EnumSetting;
import app.morphe.extension.shared.settings.StringSetting;

import app.hxreborn.extension.shared.patchesmenu.translation.TranslationService;

public final class MenuLanguage {

    public static final String KEY = "hx_menu_language_tag";

    private static final String TRANSLATE_CHANGELOG_KEY = "hx_menu_translate_changelog";

    private static final String CHANGELOG_LANGUAGE_KEY = "hx_menu_changelog_language";

    private static final String TRANSLATION_SERVICE_KEY = "hx_menu_translation_service";

    private static StringSetting savedTag;

    private static BooleanSetting changelogTranslation;

    private static StringSetting changelogLanguage;

    private static EnumSetting<TranslationService> translationService;

    private MenuLanguage() {
    }

    public static Locale selected() {
        return Locale.forLanguageTag(savedTag().get());
    }

    @SuppressWarnings("deprecation")
    public static List<Locale> readerLanguages(Context context) {
        Locale chosen = changelogLanguage(context);
        if (!Locale.ROOT.equals(chosen)) {
            return Collections.singletonList(chosen);
        }
        List<Locale> languages = new ArrayList<>();
        languages.add(selected());
        Configuration configuration = context.getResources().getConfiguration();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            addAll(languages, configuration.getLocales());
            addAll(languages, LocaleList.getDefault());
        } else {
            languages.add(configuration.locale);
            languages.add(Locale.getDefault());
        }
        return languages;
    }

    @TargetApi(Build.VERSION_CODES.N)
    private static void addAll(List<Locale> languages, LocaleList added) {
        for (int index = 0; index < added.size(); index++) {
            languages.add(added.get(index));
        }
    }

    public static boolean translatesChangelog(Context context) {
        return changelogTranslation(context).get();
    }

    public static void setTranslatesChangelog(Context context, boolean translates) {
        changelogTranslation(context).save(translates);
    }

    public static Locale changelogLanguage(Context context) {
        return Locale.forLanguageTag(savedChangelogLanguage(context).get());
    }

    public static void setChangelogLanguage(Context context, Locale language) {
        savedChangelogLanguage(context).save(Locale.ROOT.equals(language) ? "" : language.toLanguageTag());
    }

    public static TranslationService translationService(Context context) {
        return savedTranslationService(context).get();
    }

    public static void setTranslationService(Context context, TranslationService service) {
        savedTranslationService(context).save(service);
    }

    public static void select(Locale language) {
        savedTag().save(language.toLanguageTag());
        BaseSettings.MORPHE_LANGUAGE.resetToDefault();
    }

    public static void apply(Context context) {
        Context application = context.getApplicationContext();
        Utils.setContext(application);
        AppLanguage libraryLanguage = BaseSettings.MORPHE_LANGUAGE.get();
        if (libraryLanguage != AppLanguage.DEFAULT) {
            select(libraryLanguage.getLocale());
        }
        dropLoadedTranslations(application);
        Locale language = selected();
        if (!Locale.ROOT.equals(language)) {
            Utils.setContext(contextIn(application, language));
            ResourceUtils.useActivityContextIfAvailable = false;
        }
    }

    private static void dropLoadedTranslations(Context application) {
        boolean usesActivityContext = ResourceUtils.useActivityContextIfAvailable;
        ResourceUtils.useActivityContextIfAvailable = false;
        Utils.setContext(contextIn(application, Locale.ROOT));
        ResourceUtils.hasTranslations();
        Utils.setContext(application);
        ResourceUtils.useActivityContextIfAvailable = usesActivityContext;
    }

    private static Context contextIn(Context application, Locale language) {
        Configuration configuration = new Configuration(application.getResources().getConfiguration());
        configuration.setLocale(language);
        return application.createConfigurationContext(configuration);
    }

    public static RestartSetting restartSetting(Context context, SettingsMenu menu) {
        MenuStrings.initialize(context);
        return menu.setting(KEY, RestartPolicy.REQUIRED, MenuLanguage::selected);
    }

    static void resetToDefault(Context context) {
        select(Locale.ROOT);
        apply(context);
        changelogTranslation(context).resetToDefault();
        savedChangelogLanguage(context).resetToDefault();
        savedTranslationService(context).resetToDefault();
    }

    @SuppressWarnings("deprecation")
    static boolean isApplied() {
        if (BaseSettings.MORPHE_LANGUAGE.get() != AppLanguage.DEFAULT) {
            return false;
        }
        Locale language = selected();
        return Locale.ROOT.equals(language)
                || language.equals(Utils.getContext().getResources().getConfiguration().locale);
    }

    private static BooleanSetting changelogTranslation(Context context) {
        createChangelogSettings(context);
        return changelogTranslation;
    }

    private static StringSetting savedChangelogLanguage(Context context) {
        createChangelogSettings(context);
        return changelogLanguage;
    }

    private static EnumSetting<TranslationService> savedTranslationService(Context context) {
        createChangelogSettings(context);
        return translationService;
    }

    private static StringSetting savedTag() {
        if (savedTag == null) {
            savedTag = new StringSetting(KEY, "");
        }
        return savedTag;
    }

    private static void createChangelogSettings(Context context) {
        MenuStrings.initialize(context);
        if (translationService == null) {
            changelogTranslation = new BooleanSetting(TRANSLATE_CHANGELOG_KEY, false);
            changelogLanguage = new StringSetting(CHANGELOG_LANGUAGE_KEY, "");
            translationService = new EnumSetting<>(TRANSLATION_SERVICE_KEY, TranslationService.AUTOMATIC);
        }
    }

}
