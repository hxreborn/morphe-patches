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

import java.util.Locale;

import android.content.Context;
import android.content.res.Configuration;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.AppLanguage;
import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.settings.StringSetting;

public final class MenuLanguage {

    public static final String KEY = "hx_menu_language_tag";

    private static StringSetting savedTag;

    private MenuLanguage() {
    }

    public static Locale selected() {
        return Locale.forLanguageTag(savedTag().get());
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
        Locale language = selected();
        if (!Locale.ROOT.equals(language)) {
            Configuration configuration = new Configuration(application.getResources().getConfiguration());
            configuration.setLocale(language);
            Utils.setContext(application.createConfigurationContext(configuration));
            ResourceUtils.useActivityContextIfAvailable = false;
        }
    }

    public static RestartSetting restartSetting(Context context, SettingsMenu menu) {
        MenuStrings.initialize(context);
        return menu.setting(KEY, RestartPolicy.REQUIRED, MenuLanguage::selected);
    }

    static void resetToDefault(Context context) {
        select(Locale.ROOT);
        apply(context);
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

    private static StringSetting savedTag() {
        if (savedTag == null) {
            savedTag = new StringSetting(KEY, "");
        }
        return savedTag;
    }

}
