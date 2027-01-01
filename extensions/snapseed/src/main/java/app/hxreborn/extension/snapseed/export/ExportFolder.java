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
package app.hxreborn.extension.snapseed.export;

import java.util.regex.Pattern;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;

import app.hxreborn.extension.snapseed.PatchSettings;

@SuppressWarnings("unused")
public final class ExportFolder {

    static final String DEFAULT = "Snapseed";

    private static final String FOLDER_NAME = "[^\\\\/:*?\"<>|.\\s][^\\\\/:*?\"<>|]*";

    private static final Pattern PATH = Pattern.compile(FOLDER_NAME + "(/" + FOLDER_NAME + ")*");

    private ExportFolder() {
    }

    public static String path() {
        return path(PatchSettings.preferences());
    }

    public static String pathFromPictures() {
        return "/" + path();
    }

    public static String path(Context context) {
        return path(PatchSettings.preferences(context));
    }

    public static boolean isDefault(Context context) {
        return DEFAULT.equals(path(context));
    }

    private static String path(SharedPreferences preferences) {
        return (preferences != null) ? preferences.getString(PatchSettings.EXPORT_FOLDER, DEFAULT) : DEFAULT;
    }

    static boolean isValid(String path) {
        return PATH.matcher(path).matches();
    }

    @SuppressLint("ApplySharedPref")
    static boolean save(Context context, String path) {
        return PatchSettings.preferences(context).edit().putString(PatchSettings.EXPORT_FOLDER, path).commit();
    }

}
