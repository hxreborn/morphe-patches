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

import java.util.Collections;
import java.util.List;
import java.util.Set;

public final class CheckScope {

    public final String installedVersion;

    public final List<String> appScopes;

    public final List<String> familyScopes;

    public final Set<String> patchNames;

    public final boolean enabled;

    public CheckScope(String installedVersion, List<String> appScopes, List<String> familyScopes,
            Set<String> patchNames, boolean enabled) {
        this.installedVersion = installedVersion;
        this.appScopes = Collections.unmodifiableList(appScopes);
        this.familyScopes = Collections.unmodifiableList(familyScopes);
        this.patchNames = Collections.unmodifiableSet(patchNames);
        this.enabled = enabled;
    }

}
