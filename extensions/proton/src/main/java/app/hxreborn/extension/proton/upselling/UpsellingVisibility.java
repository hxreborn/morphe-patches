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
package app.hxreborn.extension.proton.upselling;

import app.hxreborn.extension.proton.PatchSettings;

@SuppressWarnings("unused")
public final class UpsellingVisibility {

    static final String KEY = "hide_upgrade_promotions";

    private UpsellingVisibility() {

    }

    public static boolean isPatched() {
        return false;
    }

    public static boolean isHidden() {
        return PatchSettings.isFeatureEnabled(isPatched(), KEY);
    }

    public static boolean resolveUpgradeAvailable(boolean available) {
        return available && !isHidden();
    }

    public static void setHidden(boolean hidden) {
        PatchSettings.setEnabled(KEY, hidden);
    }

}
