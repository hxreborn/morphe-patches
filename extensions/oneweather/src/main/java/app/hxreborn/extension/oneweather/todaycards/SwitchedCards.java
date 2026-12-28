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
package app.hxreborn.extension.oneweather.todaycards;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.hxreborn.extension.oneweather.PatchSettings;
import app.hxreborn.extension.oneweather.settings.AppliedPatches;

enum SwitchedCards {

    SHORTS(AppliedPatches.HIDE_SHORTS, PatchSettings.HIDE_SHORTS, "SHORTS"),
    SPONSORED_STORIES(AppliedPatches.HIDE_SPONSORED_STORIES, PatchSettings.HIDE_SPONSORED_STORIES, "TABOOLA_FEED",
            "NUDGE_CAROUSEL_V2"),
    WILDFIRES(AppliedPatches.HIDE_WILDFIRE_CARDS, PatchSettings.HIDE_WILDFIRE_CARDS, "ACTIVE_WILD_FIRES",
            "WILDFIRE_NEAR_YOU");

    final List<String> cardKeys;

    private final String patchKey;

    private final String switchKey;

    SwitchedCards(String patchKey, String switchKey, String... cardKeys) {
        this.patchKey = patchKey;
        this.switchKey = switchKey;
        this.cardKeys = Collections.unmodifiableList(Arrays.asList(cardKeys));
    }

    boolean areHidden() {
        return AppliedPatches.isApplied(this.patchKey) && PatchSettings.isEnabled(this.switchKey);
    }

}
