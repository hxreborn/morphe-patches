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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.util.ArrayList;
import java.util.List;

import android.view.View;

import app.hxreborn.extension.shared.patchesmenu.MenuConfirmation;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SettingValue;
import app.hxreborn.extension.shared.patchesmenu.SettingsMenu;

final class RecordingMenu implements SettingsMenu {

    final List<View> pages = new ArrayList<>();

    int closes;

    @Override
    public RestartSetting setting(String key, RestartPolicy policy, SettingValue value) {
        return null;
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
