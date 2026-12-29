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
import java.util.Map;

import android.content.res.Configuration;
import android.content.res.Resources;

final class TranslatedResources extends Resources {

    static final String TITLE_NAME = "hx_menu_language";

    static final String ENGLISH_TITLE = "Language";

    static final Map<String, String> TITLES = Map.of("bg", "Език", "ru", "Язык");

    private static final String FILE_NAME = "morphe_translations_file";

    private static final int TITLE_ID = 0x7f010001;

    private static final int FILE_ID = 0x7f010002;

    private final Configuration configuration;

    private final String shownLanguage;

    @SuppressWarnings("deprecation")
    TranslatedResources(Resources base, Locale shown, Locale reported) {
        super(base.getAssets(), base.getDisplayMetrics(), base.getConfiguration());
        this.shownLanguage = shown.getLanguage();
        this.configuration = new Configuration(base.getConfiguration());
        this.configuration.setLocale(reported);
    }

    @Override
    public Configuration getConfiguration() {
        return this.configuration;
    }

    @Override
    public int getIdentifier(String name, String type, String packageName) {
        return switch (name) {
            case TITLE_NAME -> TITLE_ID;
            case FILE_NAME -> FILE_ID;
            default -> 0;
        };
    }

    @Override
    public String getResourceEntryName(int id) {
        return (id == TITLE_ID) ? TITLE_NAME : super.getResourceEntryName(id);
    }

    @Override
    public CharSequence getText(int id) {
        return switch (id) {
            case TITLE_ID -> ENGLISH_TITLE;
            case FILE_ID -> TITLES.containsKey(this.shownLanguage) ? this.shownLanguage : "";
            default -> super.getText(id);
        };
    }

}
