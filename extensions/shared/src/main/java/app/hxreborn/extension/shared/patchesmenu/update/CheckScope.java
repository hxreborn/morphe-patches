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
package app.hxreborn.extension.shared.patchesmenu.update;

import java.util.Collections;
import java.util.List;
import java.util.Set;

public final class CheckScope {

    private static final BundleVersion LAST_RELEASE_WITH_SHORT_NAMES = BundleVersion.parse("1.113.0");

    public final String installedVersion;

    public final String appName;

    public final List<String> appScopes;

    public final List<String> familyScopes;

    public final Set<String> patchNames;

    public final boolean enabled;

    public CheckScope(String installedVersion, String appName, List<String> appScopes, List<String> familyScopes,
            Set<String> patchNames, boolean enabled) {
        this.installedVersion = installedVersion;
        this.appName = appName;
        this.appScopes = Collections.unmodifiableList(appScopes);
        this.familyScopes = Collections.unmodifiableList(familyScopes);
        this.patchNames = Collections.unmodifiableSet(patchNames);
        this.enabled = enabled;
    }

    CheckScope forRelease(BundleVersion release) {
        if (release.compareTo(LAST_RELEASE_WITH_SHORT_NAMES) <= 0) {
            return this;
        }
        return new CheckScope(this.installedVersion, this.appName, Collections.singletonList(this.appName),
                Collections.singletonList(ScopeMatcher.SHARED_SCOPE), this.patchNames, this.enabled);
    }

}
