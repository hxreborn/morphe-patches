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
package app.hxreborn.extension.protonvpn.pause;

import java.util.List;

import android.app.Activity;
import android.view.View;

import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.SettingsScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class PauseVpnRows {

    private PauseVpnRows() {

    }

    public static void add(SettingsScreen screen, List<View> rows) {
        final Activity activity = screen.activity();
        final PausePreferences preferences = new PausePreferences(activity);
        final PauseStrings strings = new PauseStrings(activity);
        rows.add(screen.choiceRow(PatchesIcons.MORE_TIME, strings.defaultTitle(),
                strings.duration(preferences.defaultMinutes()),
                screen.setting(PausePreferences.DEFAULT_MINUTES_KEY, RestartPolicy.LIVE, preferences::defaultMinutes),
                (change) -> PauseDialog.showChooseDefault(activity, (minutes) -> {
                    screen.recreateContent();
                    change.changed();
                })));
    }

}
