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
package app.hxreborn.extension.deepseek.localapi.settings;

import java.util.Set;

import android.app.Activity;
import android.graphics.Color;
import android.view.View;

import app.hxreborn.extension.shared.patchesmenu.MenuConfirmation;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartReminder;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SettingValue;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

public final class RecordingMenuScreen implements PatchesMenuScreen {

    private final Activity activity;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final RestartReminder reminder = new RestartReminder((prompt) -> this.restartPrompts++, () -> {
    });

    public View page;

    MenuConfirmation confirmation;

    int restartPrompts;

    public RecordingMenuScreen(Activity activity) {
        this.activity = activity;
        this.style = new SettingsStyle(activity, false, Color.WHITE, Color.WHITE, Color.GRAY, Color.BLACK, Color.DKGRAY,
                Color.BLUE) {
            @Override
            protected int backIconResource() {
                return 0;
            }
        };
        this.rows = new SettingsRows(activity, this.style);
    }

    @Override
    public Activity activity() {
        return this.activity;
    }

    @Override
    public SettingsStyle style() {
        return this.style;
    }

    @Override
    public SettingsRows rows() {
        return this.rows;
    }

    @Override
    public Set<String> appliedPatchNames() {
        return this.rows.patchStates().names();
    }

    @Override
    public boolean usesLargeTopAppBar() {
        return true;
    }

    @Override
    public RestartSetting setting(String key, RestartPolicy policy, SettingValue value) {
        return this.reminder.setting(key, policy, value);
    }

    @Override
    public void openPage(View opened) {
        this.page = opened;
        this.activity.setContentView(opened);
    }

    @Override
    public void closePage() {
        this.activity.setContentView(new View(this.activity));
    }

    @Override
    public void confirm(MenuConfirmation requested) {
        this.confirmation = requested;
    }

}
