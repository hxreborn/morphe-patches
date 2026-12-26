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
package app.hxreborn.extension.deepseek.background;

import android.app.Activity;
import android.widget.LinearLayout;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class BackgroundRepliesRow {

    private static final String ICON = "hx_deepseek_ic_notifications";

    private BackgroundRepliesRow() {
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu) {
        Activity activity = menu.activity();
        String name = AppliedPatches.name(AppliedPatches.BACKGROUND_REPLIES);
        String key = PatchSettings.BACKGROUND_REPLIES;
        menu.rows()
            .savedPatchSwitchRow(card, ICON, name,
                    MenuStrings.patchDescription(activity, name,
                            AppliedPatches.description(AppliedPatches.BACKGROUND_REPLIES)),
                    PatchSettings.isEnabled(key),
                    menu.setting(key, RestartPolicy.LIVE, () -> PatchSettings.isEnabled(key)), (enabled) -> {
                        boolean saved = PatchSettings.setEnabled(key, enabled);
                        if (saved && enabled) {
                            BackgroundReplies.requestNotifications(activity);
                        }
                        return saved;
                    });
    }

}
