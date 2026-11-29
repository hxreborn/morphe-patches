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
package app.hxreborn.extension.proton;

import android.app.Activity;
import android.os.Build;
import android.view.View;
import androidx.annotation.RequiresApi;

import app.hxreborn.extension.shared.patchesmenu.ChoiceAction;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SettingValue;

public interface SettingsScreen {

    Activity activity();

    RestartSetting setting(String key, RestartPolicy policy, SettingValue value);

    View choiceRow(String title, String summary, RestartSetting change, ChoiceAction action);

    View row(String title, String summary, Runnable onClick);

    View switchRow(String title, String summary, boolean checked, RestartSetting change,
            CheckedChangeListener onChange);

    View layoutSwitchRow(String title, String summary, String key, RestartPolicy policy);

    void recreateContent();

    @RequiresApi(Build.VERSION_CODES.O)
    View sliderRow(String title, int min, int max, int value, boolean enabled, RestartSetting change,
            ValueChangeListener onChange);

    View restartRow();

}
