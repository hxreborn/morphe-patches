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

package app.hxreborn.extension.shared.patchesmenu.update;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class ScopeMatcher {

    private static final Pattern SCOPED_ENTRY = Pattern.compile("^\\*\\*(.+?):\\*\\* (.*)$");

    private static final Pattern SUPPORT_TEXT = Pattern
        .compile("^add support for (`?[^`\\s,]+`?(?:(?:, and|,| and) `?[^`\\s,]+`?)*)");

    private static final String SCOPE_SEPARATOR = ", ";

    private static final String PATCH_SEPARATOR = " - ";

    private static final String SHARED_SCOPE = "Shared";

    private ScopeMatcher() {
    }

    static ChangeEntry match(String body, ChangeType type, String sha, CheckScope checkScope) {
        Matcher scoped = SCOPED_ENTRY.matcher(body);
        if (!scoped.matches()) {
            return null;
        }
        String text = scoped.group(2).trim();
        for (String scope : scoped.group(1).split(SCOPE_SEPARATOR)) {
            ChangeEntry entry = entry(scope.trim(), type, text, sha, checkScope);
            if (entry != null) {
                return entry;
            }
        }
        return null;
    }

    private static ChangeEntry entry(String scope, ChangeType type, String text, String sha, CheckScope checkScope) {
        for (String app : checkScope.appScopes) {
            if (scope.equals(app)) {
                String appText = (type == ChangeType.BUMP) ? supportText(app, text) : capitalize(text);
                return new ChangeEntry(type, null, appText, sha);
            }
            String patch = patchAfter(scope, app);
            if (patch != null) {
                return new ChangeEntry(type, patch, capitalize(text), sha);
            }
        }
        for (String family : checkScope.familyScopes) {
            if (scope.equals(family) && !family.equals(SHARED_SCOPE)) {
                String familyText = (type == ChangeType.BUMP) ? supportText(family, text) : capitalize(text);
                return new ChangeEntry(type, null, familyText, sha);
            }
            String patch = patchAfter(scope, family);
            if (patch != null && checkScope.patchNames.contains(patch)) {
                return new ChangeEntry(type, patch, capitalize(text), sha);
            }
        }
        return null;
    }

    private static String patchAfter(String scope, String owner) {
        String prefix = owner + PATCH_SEPARATOR;
        return scope.startsWith(prefix) ? scope.substring(prefix.length()) : null;
    }

    private static String supportText(String app, String text) {
        Matcher support = SUPPORT_TEXT.matcher(text);
        if (support.find()) {
            return app + " " + support.group(1).replace("`", "");
        }
        return capitalize(text.replace("`", ""));
    }

    private static String capitalize(String text) {
        if (text.isEmpty()) {
            return text;
        }
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

}
