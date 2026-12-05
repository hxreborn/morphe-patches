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

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import android.app.AlertDialog;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.morphe.extension.shared.settings.AppLanguage;
import app.morphe.extension.shared.settings.BaseSettings;

import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class LanguageRow {

    private static final String TITLE = "Language";

    private static final String SYSTEM_DEFAULT = "System default";

    private static final String TRANSLATIONS_DIR = "morphe/strings";

    private static final String TRANSLATIONS_EXTENSION = ".json";

    private final AboutContent content;

    private final SettingsStyle style;

    private final RestartSetting setting;

    private TextView detail;

    private LanguageRow(AboutContent content) {
        MenuStrings.initialize(content.host.activity());
        this.content = content;
        this.style = content.host.style();
        this.setting = content.host.menu()
            .setting(BaseSettings.MORPHE_LANGUAGE.key, RestartPolicy.REQUIRED, BaseSettings.MORPHE_LANGUAGE::get);
    }

    static LinearLayout create(AboutContent content) {
        return new LanguageRow(content).row();
    }

    private LinearLayout row() {
        LinearLayout row = IconRow.create(this.content.host, AboutIcons.language(this.style.secondaryText),
                this.content.text("hx_menu_language", TITLE), label(BaseSettings.MORPHE_LANGUAGE.get()));
        this.detail = IconRow.detail(row);
        row.setOnClickListener((view) -> choose());
        return row;
    }

    private void choose() {
        List<AppLanguage> languages = languages(this.content);
        String[] labels = new String[languages.size()];
        AppLanguage current = BaseSettings.MORPHE_LANGUAGE.get();
        int checked = 0;
        for (int index = 0; index < labels.length; index++) {
            AppLanguage language = languages.get(index);
            labels[index] = label(language);
            if (language == current) {
                checked = index;
            }
        }
        AlertDialog dialog = new AlertDialog.Builder(this.content.host.activity(), this.style.dialogTheme())
            .setTitle(this.content.text("hx_menu_language", TITLE))
            .setSingleChoiceItems(labels, checked, (shown, which) -> {
                shown.dismiss();
                select(languages.get(which));
            })
            .setNegativeButton(this.content.text("hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, this.style);
    }

    private void select(AppLanguage language) {
        if (language == BaseSettings.MORPHE_LANGUAGE.get()) {
            return;
        }
        BaseSettings.MORPHE_LANGUAGE.save(language);
        MenuStrings.applyLanguage(this.content.host.activity());
        this.detail.setText(label(language));
        this.setting.changed();
    }

    private String label(AppLanguage language) {
        if (language == AppLanguage.DEFAULT) {
            return this.content.text("hx_menu_language_system", SYSTEM_DEFAULT);
        }
        Locale locale = language.getLocale();
        String name = locale.getDisplayLanguage(locale);
        return name.isEmpty() ? name : name.substring(0, 1).toUpperCase(locale) + name.substring(1);
    }

    private static List<AppLanguage> languages(AboutContent content) {
        List<AppLanguage> languages = new ArrayList<>();
        languages.add(AppLanguage.DEFAULT);
        languages.add(AppLanguage.EN);
        String[] files;
        try {
            files = content.host.activity().getAssets().list(TRANSLATIONS_DIR);
        } catch (IOException ex) {
            Log.w(SettingsRows.LOG_TAG, "Translations listing failed", ex);
            return languages;
        }
        if (files == null) {
            return languages;
        }
        for (String file : files) {
            if (!file.endsWith(TRANSLATIONS_EXTENSION)) {
                continue;
            }
            String code = file.substring(0, file.length() - TRANSLATIONS_EXTENSION.length());
            try {
                AppLanguage language = AppLanguage.valueOf(code.toUpperCase(Locale.ROOT));
                if (!languages.contains(language)) {
                    languages.add(language);
                }
            } catch (IllegalArgumentException ex) {
                Log.w(SettingsRows.LOG_TAG, "No app language for translations " + file, ex);
            }
        }
        return languages;
    }

}
