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

import java.util.IllegalFormatException;
import java.util.Locale;
import java.util.regex.Pattern;

import android.content.Context;
import android.util.Log;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;

public final class MenuStrings {

    private static final String PATCH_NAME_PREFIX = "hx_patch_name_";

    private static final String PATCH_DESCRIPTION_PREFIX = "hx_patch_description_";

    private static final String PATCH_SUMMARY_PREFIX = "hx_patch_summary_";

    private static final String PATCH_RISK_PREFIX = "hx_patch_risk_";

    private static final Pattern NAME_SEPARATORS = Pattern.compile("[^a-z0-9]+");

    private static final String NAME_SEPARATOR = "_";

    private MenuStrings() {
    }

    public static String patchName(Context context, String patchName) {
        return text(context, resourceName(PATCH_NAME_PREFIX, patchName), patchName);
    }

    public static String patchDescription(Context context, String patchName, String english) {
        return text(context, patchDescriptionName(patchName), english);
    }

    static String patchSummary(Context context, String patchName, String fallback) {
        return text(context, resourceName(PATCH_SUMMARY_PREFIX, patchName), fallback);
    }

    static String patchRisk(Context context, String patchName) {
        return text(context, resourceName(PATCH_RISK_PREFIX, patchName), null);
    }

    static String patchDescriptionName(String patchName) {
        return resourceName(PATCH_DESCRIPTION_PREFIX, patchName);
    }

    public static String resourceName(String prefix, String words) {
        String name = NAME_SEPARATORS.matcher(words.toLowerCase(Locale.ROOT)).replaceAll(NAME_SEPARATOR);
        int start = name.startsWith(NAME_SEPARATOR) ? 1 : 0;
        int end = name.endsWith(NAME_SEPARATOR) ? name.length() - 1 : name.length();
        return prefix + name.substring(start, Math.max(start, end));
    }

    public static void initialize(Context context) {
        if (!Utils.isContextSet() || !MenuLanguage.isApplied()) {
            MenuLanguage.apply(context);
        }
    }

    public static String text(Context context, String name, String english, Object... arguments) {
        int id = ResourceUtils.getIdentifier(context, ResourceType.STRING, name);
        String pattern = english;
        if (id != 0) {
            initialize(context);
            pattern = ResourceUtils.getString(id);
        }
        if (arguments.length == 0) {
            return pattern;
        }
        try {
            return String.format(Locale.ROOT, pattern, arguments);
        } catch (IllegalFormatException ex) {
            Log.w(SettingsRows.LOG_TAG, "String format failed for " + name, ex);
            return String.format(Locale.ROOT, english, arguments);
        }
    }

}
