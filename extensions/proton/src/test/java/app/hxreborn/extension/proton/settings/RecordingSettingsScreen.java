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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import android.app.Activity;
import android.view.View;
import android.widget.LinearLayout;

import org.robolectric.Robolectric;

import app.hxreborn.extension.shared.patchesmenu.ChoiceAction;
import app.hxreborn.extension.shared.patchesmenu.MenuConfirmation;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartReminder;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SettingValue;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

public final class RecordingSettingsScreen implements SettingsScreen {

    @SuppressWarnings("resource")
    private final Activity activity = Robolectric.buildActivity(Activity.class).get();

    private final List<String> titles = new ArrayList<>();

    private final List<View> views = new ArrayList<>();

    private final List<String> icons = new ArrayList<>();

    private final Map<String, Boolean> patchStates = new HashMap<>();

    public List<String> titles() {
        return this.titles;
    }

    public List<View> views() {
        return this.views;
    }

    public List<String> icons() {
        return this.icons;
    }

    public Map<String, Boolean> patchStates() {
        return this.patchStates;
    }

    public List<View> rowsFrom(AppSettings settings, String section) {
        this.views.clear();
        this.titles.clear();
        this.icons.clear();
        if ("general".equals(section)) {
            settings.generalRows(this, this.views);
        } else {
            settings.layoutRows(this, this.views);
        }
        return this.views;
    }

    @Override
    public RestartSetting setting(String key, RestartPolicy policy, SettingValue value) {
        return new RestartReminder((prompt) -> {
            throw new AssertionError("No setting changed");
        }, () -> {
            throw new AssertionError("No restart requested");
        }).setting(key, policy, value);
    }

    @Override
    public View choiceRow(String iconName, String title, String value, RestartSetting change, ChoiceAction action) {
        return record(iconName, title);
    }

    @Override
    public Activity activity() {
        return this.activity;
    }

    @Override
    public View switchRow(String iconName, String title, String summary, boolean checked, RestartSetting change,
            CheckedChangeListener onChange) {
        return record(iconName, title);
    }

    @Override
    public View patchSwitchRow(String iconName, String patchName, String summary, boolean checked,
            RestartSetting change, CheckedChangeListener onChange) {
        return record(iconName, patchName);
    }

    @Override
    public View layoutSwitchRow(String iconName, String title, String summary, String key, RestartPolicy policy) {
        return record(iconName, title);
    }

    @Override
    public void reportPatchState(String patchName, boolean active) {
        this.patchStates.put(patchName, active);
    }

    @Override
    public View pageRow(String key, String iconName, String title, String summary, Runnable open) {
        return record(iconName, title);
    }

    @Override
    public void recreateContent() {
    }

    @Override
    public void addSection(LinearLayout column, String title, List<View> sectionRows) {
        throw new AssertionError("No section added");
    }

    @Override
    public void openPage(View page) {
        throw new AssertionError("No page opened");
    }

    @Override
    public void closePage() {
        throw new AssertionError("No page closed");
    }

    @Override
    public void confirm(MenuConfirmation confirmation) {
        throw new AssertionError("No confirmation requested");
    }

    @Override
    public SettingsStyle style() {
        throw new AssertionError("No style read");
    }

    @Override
    public SettingsRows rows() {
        throw new AssertionError("No shared rows read");
    }

    @Override
    public Set<String> appliedPatchNames() {
        return this.patchStates.keySet();
    }

    @Override
    public boolean usesLargeTopAppBar() {
        return true;
    }

    private View record(String iconName, String title) {
        this.icons.add(iconName);
        this.titles.add(title);
        return new View(this.activity);
    }

}
