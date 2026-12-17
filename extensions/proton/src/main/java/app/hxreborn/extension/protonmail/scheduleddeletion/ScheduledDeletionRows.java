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
package app.hxreborn.extension.protonmail.scheduleddeletion;

import java.util.List;

import android.view.View;

import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.SettingsScreen;
import app.hxreborn.extension.protonmail.settings.MailSettings;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class ScheduledDeletionRows {

    private ScheduledDeletionRows() {
    }

    public static void add(SettingsScreen screen, List<View> rows) {
        screen.reportPatchState(MailSettings.scheduledDeletionName(),
                ScheduledDeletionSettings.isActive(screen.activity()));
        rows.add(screen.choiceRow(PatchesIcons.AUTO_DELETE, ScheduledDeletionEditor.SETTINGS_ROW_TITLE,
                ScheduledDeletionEditor.summary(screen.activity()),
                screen.setting("interval_seconds", RestartPolicy.LIVE,
                        () -> ScheduledDeletionEditor.summary(screen.activity())),
                (change) -> ScheduledDeletionEditor.show(screen.activity(), () -> {
                    screen.recreateContent();
                    change.changed();
                })));
    }

}
