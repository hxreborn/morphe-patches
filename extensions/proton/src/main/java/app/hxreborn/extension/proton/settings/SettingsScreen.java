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
package app.hxreborn.extension.proton.settings;

import android.app.Activity;
import android.view.View;

import app.hxreborn.extension.shared.patchesmenu.ChoiceAction;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SettingValue;

public interface SettingsScreen {

    Activity activity();

    RestartSetting setting(String key, RestartPolicy policy, SettingValue value);

    View choiceRow(String iconName, String title, String value, RestartSetting change, ChoiceAction action);

    View switchRow(String iconName, String title, String summary, boolean checked, RestartSetting change,
            CheckedChangeListener onChange);

    View patchSwitchRow(String iconName, String patchName, String summary, boolean checked, RestartSetting change,
            CheckedChangeListener onChange);

    View layoutSwitchRow(String iconName, String title, String summary, String key, RestartPolicy policy);

    void reportPatchState(String patchName, boolean active);

    void recreateContent();

}
