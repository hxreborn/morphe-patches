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
        final PauseDefaults defaults = new PauseDefaults(activity);
        final PauseStrings strings = new PauseStrings(activity);
        rows.add(screen.choiceRow(PatchesIcons.MORE_TIME, strings.defaultTitle(),
                strings.duration(defaults.defaultMinutes()),
                screen.setting(PauseDefaults.DEFAULT_MINUTES_KEY, RestartPolicy.LIVE, defaults::defaultMinutes),
                (change) -> PauseDialog.show(activity, PauseDialogMode.CHOOSE_DEFAULT, (minutes) -> {
                    screen.recreateContent();
                    change.changed();
                })));
    }

}
