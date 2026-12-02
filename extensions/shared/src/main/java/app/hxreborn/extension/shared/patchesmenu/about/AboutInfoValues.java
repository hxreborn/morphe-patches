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

final class AboutInfoValues {

    final String appName;

    final String supportState;

    final String targetVersion;

    final String catalog;

    final String changelogScopes;

    final String familyScopes;

    final String familyPatchNames;

    final boolean updateCheckEnabled;

    AboutInfoValues(String appName, String supportState, String targetVersion, String catalog, String changelogScopes,
            String familyScopes, String familyPatchNames, boolean updateCheckEnabled) {
        this.appName = appName;
        this.supportState = supportState;
        this.targetVersion = targetVersion;
        this.catalog = catalog;
        this.changelogScopes = changelogScopes;
        this.familyScopes = familyScopes;
        this.familyPatchNames = familyPatchNames;
        this.updateCheckEnabled = updateCheckEnabled;
    }

    static AboutInfoValues fromPatch() {
        return new AboutInfoValues(AboutInfo.appName(), AboutInfo.supportState(), AboutInfo.targetVersion(),
                AboutInfo.catalog(), AboutInfo.changelogScopes(), AboutInfo.familyScopes(),
                AboutInfo.familyPatchNames(), AboutInfo.updateCheckEnabled());
    }

}
