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

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.patchesmenu.MenuLanguage;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.about.AboutContent;
import app.hxreborn.extension.shared.patchesmenu.about.AboutIcons;
import app.hxreborn.extension.shared.patchesmenu.about.IconRow;
import app.hxreborn.extension.shared.patchesmenu.translation.ChangelogTranslation;
import app.hxreborn.extension.shared.patchesmenu.translation.TranslationService;

public final class TranslationServiceRow {

    static final String TITLE = "Translate with";

    static final String GOOGLE = "Google";

    static final String YANDEX = "Yandex";

    private TranslationServiceRow() {
    }

    public static LinearLayout create(AboutContent content, Runnable changed) {
        Activity activity = content.host.activity();
        LinearLayout row = IconRow.create(content.host, AboutIcons.cloud(content.host.style().primaryText),
                content.text("hx_menu_translation_service", TITLE),
                name(content, MenuLanguage.translationService(activity)));
        row.setOnClickListener((view) -> choose(content, () -> {
            IconRow.detail(row).setText(name(content, MenuLanguage.translationService(activity)));
            changed.run();
        }));
        return row;
    }

    private static void choose(AboutContent content, Runnable changed) {
        Activity activity = content.host.activity();
        SettingsStyle style = content.host.style();
        TranslationService[] services = TranslationService.values();
        String[] names = new String[services.length];
        for (int index = 0; index < names.length; index++) {
            names[index] = name(content, services[index]);
        }
        AlertDialog dialog = new AlertDialog.Builder(activity, style.dialogTheme())
            .setTitle(content.text("hx_menu_translation_service", TITLE))
            .setSingleChoiceItems(names, MenuLanguage.translationService(activity).ordinal(), (shown, which) -> {
                shown.dismiss();
                if (services[which] != MenuLanguage.translationService(activity)) {
                    ChangelogTranslation.changeService(activity, services[which]);
                    changed.run();
                }
            })
            .setNegativeButton(content.text("hx_menu_cancel", "Cancel"), null)
            .show();
        style.styleDialog(dialog);
    }

    private static String name(AboutContent content, TranslationService service) {
        switch (service) {
            case GOOGLE:
                return GOOGLE;
            case YANDEX:
                return YANDEX;
            default:
                return content.text("hx_menu_automatic", ChangelogLanguagePicker.AUTOMATIC) + " (" + GOOGLE + ", "
                        + YANDEX + ")";
        }
    }

}
