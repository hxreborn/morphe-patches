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
package app.hxreborn.extension.oneweather.settings;

import android.content.Context;

import app.hxreborn.extension.oneweather.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum PatchToggle implements PatchSwitch {

    HIDE_SHORTS(SettingSection.TODAY, AppliedPatches.HIDE_SHORTS, PatchSettings.HIDE_SHORTS, RestartPolicy.REQUIRED,
            "hx_oneweather_ic_shorts", "Hides the 1Weather Shorts card"),
    HIDE_SPONSORED_STORIES(SettingSection.TODAY, AppliedPatches.HIDE_SPONSORED_STORIES,
            PatchSettings.HIDE_SPONSORED_STORIES, RestartPolicy.REQUIRED, "hx_oneweather_ic_sponsored",
            "Hides the sponsored feed and promos"),
    HIDE_WILDFIRE_CARDS(SettingSection.TODAY, AppliedPatches.HIDE_WILDFIRE_CARDS, PatchSettings.HIDE_WILDFIRE_CARDS,
            RestartPolicy.REQUIRED, "hx_oneweather_ic_wildfire", "Hides them, even for a fire nearby"),
    HIDE_SKYLA(SettingSection.APP, AppliedPatches.HIDE_SKYLA, PatchSettings.HIDE_SKYLA, RestartPolicy.REQUIRED,
            "hx_oneweather_ic_skyla", "Hides the assistant and Summarize"),
    HIDE_NEWS_TAB(SettingSection.APP, AppliedPatches.HIDE_NEWS_TAB, PatchSettings.HIDE_NEWS_TAB, RestartPolicy.REQUIRED,
            "hx_oneweather_ic_news", "Hides News from the bottom bar"),
    HIDE_RATING_AND_WIDGET_PROMPTS(SettingSection.APP, AppliedPatches.HIDE_RATING_AND_WIDGET_PROMPTS,
            PatchSettings.HIDE_RATING_AND_WIDGET_PROMPTS, RestartPolicy.LIVE, "hx_oneweather_ic_prompts",
            "Hides both prompts at app start");

    final SettingSection section;

    private final String patchKey;

    private final String key;

    private final RestartPolicy restartPolicy;

    private final String iconName;

    private final String description;

    PatchToggle(SettingSection section, String patchKey, String key, RestartPolicy restartPolicy, String iconName,
            String description) {
        this.section = section;
        this.patchKey = patchKey;
        this.key = key;
        this.restartPolicy = restartPolicy;
        this.iconName = iconName;
        this.description = description;
    }

    @Override
    public boolean isApplied() {
        return AppliedPatches.isApplied(this.patchKey);
    }

    @Override
    public String patchName() {
        return AppliedPatches.name(this.patchKey);
    }

    @Override
    public String description(Context context) {
        return this.description;
    }

    @Override
    public String iconName() {
        return this.iconName;
    }

    @Override
    public String key() {
        return this.key;
    }

    @Override
    public RestartPolicy restartPolicy() {
        return this.restartPolicy;
    }

    @Override
    public boolean isEnabled(Context context) {
        return PatchSettings.isEnabled(context, this.key);
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        return PatchSettings.setEnabled(context, this.key, enabled);
    }

}
