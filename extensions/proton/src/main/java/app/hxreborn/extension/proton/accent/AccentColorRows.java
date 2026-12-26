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
package app.hxreborn.extension.proton.accent;

import java.util.List;

import android.view.View;

import app.hxreborn.extension.proton.settings.AppliedPatches;
import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.PatchesSettingsActivity;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class AccentColorRows {

    private AccentColorRows() {
    }

    public static void add(PatchesSettingsActivity activity, List<View> rows) {
        rows.add(activity.choiceRow(PatchesIcons.PALETTE, AppliedPatches.name(AppliedPatches.ACCENT_COLOR),
                AccentColorDialog.getPresetLabel(AccentColor.getPreset()),
                AccentColor.getAccentColor(activity.isDarkTheme()),
                activity.setting(AccentColor.PREFERENCE_KEY, RestartPolicy.REQUIRED, AccentColor::getPreset),
                (change) -> AccentColorDialog.show(activity, () -> {
                    activity.recreateContent();
                    change.changed();
                })));
    }

}
