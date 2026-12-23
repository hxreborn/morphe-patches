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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.util.ArrayList;
import java.util.List;

import android.view.View;

import app.hxreborn.extension.shared.patchesmenu.MenuConfirmation;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartReminder;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SettingValue;
import app.hxreborn.extension.shared.patchesmenu.SettingsMenu;

final class RecordingMenu implements SettingsMenu {

    final List<View> pages = new ArrayList<>();

    int closes;

    int restartPrompts;

    private final RestartReminder reminder = new RestartReminder((prompt) -> this.restartPrompts++, () -> {
    });

    @Override
    public RestartSetting setting(String key, RestartPolicy policy, SettingValue value) {
        return this.reminder.setting(key, policy, value);
    }

    @Override
    public void openPage(View page) {
        this.pages.add(page);
    }

    @Override
    public void closePage() {
        this.closes++;
    }

    @Override
    public void confirm(MenuConfirmation confirmation) {
    }

}
