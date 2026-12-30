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

import java.util.Locale;

import android.content.Context;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.patchesmenu.MenuLanguage;
import app.hxreborn.extension.shared.patchesmenu.about.AboutContent;
import app.hxreborn.extension.shared.patchesmenu.about.AboutIcons;
import app.hxreborn.extension.shared.patchesmenu.about.IconRow;
import app.hxreborn.extension.shared.patchesmenu.about.LanguageRow;
import app.hxreborn.extension.shared.patchesmenu.translation.ChangelogTranslation;

public final class ChangelogLanguageRow {

    private ChangelogLanguageRow() {
    }

    public static LinearLayout create(AboutContent content, Runnable changed) {
        LinearLayout row = IconRow.create(content.host, AboutIcons.translate(content.host.style().primaryText),
                content.text("hx_menu_changelog_language", ChangelogLanguagePicker.TITLE), detail(content));
        ChangelogLanguagePicker picker = new ChangelogLanguagePicker(content);
        row.setOnClickListener((view) -> picker.chooseOrFollowThePhone(() -> {
            showLanguage(content, row);
            changed.run();
        }));
        return row;
    }

    public static void showLanguage(AboutContent content, LinearLayout row) {
        IconRow.detail(row).setText(detail(content));
    }

    private static String detail(AboutContent content) {
        Context context = content.host.activity();
        Locale chosen = MenuLanguage.changelogLanguage(context);
        if (!Locale.ROOT.equals(chosen)) {
            return LanguageRow.ownName(chosen);
        }
        String automatic = content.text("hx_menu_automatic", ChangelogLanguagePicker.AUTOMATIC);
        String code = ChangelogTranslation.languageCode(context);
        return (code != null) ? automatic + " (" + LanguageRow.ownName(Locale.forLanguageTag(code)) + ")" : automatic;
    }

}
