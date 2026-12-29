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
package app.hxreborn.extension.protonmail.composer;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.proton.WebAssets;
import app.hxreborn.extension.protonmail.settings.MailSettings;

@SuppressWarnings("unused")
public final class ComposerTextSize {

    public static final String KEY = "composer_text_size";

    private ComposerTextSize() {

    }

    public static boolean isKept() {
        return PatchSettings.isFeatureEnabled(MailSettings.composerTextSize(), KEY);
    }

    public static void setKept(boolean kept) {
        PatchSettings.setEnabled(KEY, kept);
    }

    public static String extendEditorScript(String script) {
        return isKept() ? script + '\n' + WebAssets.COMPOSER_TEXT_SIZE : script;
    }

}
