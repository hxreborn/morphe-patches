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
package app.hxreborn.extension.proton.settings;

import java.util.List;

import android.view.View;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.patchesmenu.ChoiceAction;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

public interface SettingsScreen extends PatchesMenuScreen {

    View choiceRow(String iconName, String title, String value, RestartSetting change, ChoiceAction action);

    View switchRow(String iconName, String title, String summary, boolean checked, RestartSetting change,
            CheckedChangeListener onChange);

    View patchSwitchRow(String iconName, String patchName, String summary, boolean checked, RestartSetting change,
            CheckedChangeListener onChange);

    View layoutSwitchRow(String iconName, String title, String summary, String key, RestartPolicy policy);

    View pageRow(String key, String iconName, String title, String summary, Runnable open);

    void addSection(LinearLayout column, String title, List<View> sectionRows);

    void reportPatchState(String patchName, boolean active);

    void recreateContent();

}
