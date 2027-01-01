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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.app.Activity;
import android.app.AlertDialog;
import hx.subtitles.DefaultSubtitleLanguage;
import hx.subtitles.SearchLanguages;
import hx.subtitles.SubtitleLanguage;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

final class SubtitleLanguagePicker {

    private final Activity activity;

    private final SettingsStyle style;

    private final Runnable refreshMenu;

    SubtitleLanguagePicker(Activity activity, SettingsStyle style, Runnable refreshMenu) {
        this.activity = activity;
        this.style = style;
        this.refreshMenu = refreshMenu;
    }

    String defaultTitle() {
        return text("hx_moviebox_default_subtitle", "Default subtitle language");
    }

    String defaultLabel() {
        String code = DefaultSubtitleLanguage.code(this.activity);
        if (DefaultSubtitleLanguage.OFF.equals(code)) {
            return offLabel();
        }
        SubtitleLanguage language = SubtitleLanguage.withCode(code);
        return (language != null) ? language.name : appLanguageLabel();
    }

    String searchTitle() {
        return text("hx_moviebox_search_languages", "Subtitle search languages");
    }

    String searchLabel() {
        int hidden = SearchLanguages.hidden(this.activity).size();
        return (hidden == 0) ? text("hx_moviebox_search_languages_all", "All")
                : MenuStrings.text(this.activity, "hx_moviebox_hidden_count", "%1$d hidden", hidden);
    }

    void showDefault(RestartSetting setting) {
        List<String> codes = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        codes.add(DefaultSubtitleLanguage.MOVIEBOX_CHOICE);
        labels.add(appLanguageLabel());
        codes.add(DefaultSubtitleLanguage.OFF);
        labels.add(offLabel());
        for (SubtitleLanguage language : SubtitleLanguage.OFFERED) {
            codes.add(language.code);
            labels.add(language.name);
        }
        int selected = Math.max(0, codes.indexOf(DefaultSubtitleLanguage.code(this.activity)));
        this.style.styleDialog(new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(defaultTitle())
            .setSingleChoiceItems(labels.toArray(new String[0]), selected, (dialog, index) -> {
                dialog.dismiss();
                if (DefaultSubtitleLanguage.save(this.activity, codes.get(index))) {
                    finishSaving(setting);
                }
            })
            .setNegativeButton(text("hx_menu_cancel", "Cancel"), null)
            .show());
    }

    void showSearch(RestartSetting setting) {
        List<SubtitleLanguage> languages = SearchLanguages.offered(this.activity);
        Set<String> hidden = SearchLanguages.hidden(this.activity);
        String[] labels = new String[languages.size()];
        boolean[] shown = new boolean[labels.length];
        for (int index = 0; index < labels.length; index++) {
            labels[index] = languages.get(index).searchName;
            shown[index] = !hidden.contains(languages.get(index).code);
        }
        this.style.styleDialog(new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(searchTitle())
            .setMultiChoiceItems(labels, shown, (dialog, index, checked) -> shown[index] = checked)
            .setPositiveButton(text("hx_menu_save", "Save"), (dialog, which) -> {
                Set<String> unticked = new HashSet<>();
                for (int index = 0; index < shown.length; index++) {
                    if (!shown[index]) {
                        unticked.add(languages.get(index).code);
                    }
                }
                if (SearchLanguages.saveHidden(this.activity, unticked)) {
                    finishSaving(setting);
                }
            })
            .setNegativeButton(text("hx_menu_cancel", "Cancel"), null)
            .show());
    }

    private void finishSaving(RestartSetting setting) {
        this.refreshMenu.run();
        setting.changed();
    }

    private String appLanguageLabel() {
        return text("hx_moviebox_default_subtitle_app", "App language");
    }

    private String offLabel() {
        return text("hx_menu_off", "Off");
    }

    private String text(String name, String english) {
        return MenuStrings.text(this.activity, name, english);
    }

}
