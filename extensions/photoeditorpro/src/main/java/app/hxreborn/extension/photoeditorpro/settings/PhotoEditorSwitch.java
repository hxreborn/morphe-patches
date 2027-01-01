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
package app.hxreborn.extension.photoeditorpro.settings;

import android.content.Context;
import app.morphe.extension.shared.settings.BooleanSetting;

import app.hxreborn.extension.photoeditorpro.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum PhotoEditorSwitch implements PatchSwitch {

    HIDE_ADS(PhotoEditorSection.GENERAL, PatchSettings.HIDE_ADS, "hx_photoeditorpro_ic_ad_off"),
    UNLOCK_PREMIUM(PhotoEditorSection.GENERAL, PatchSettings.UNLOCK_PREMIUM, "hx_photoeditorpro_ic_premium"),
    HIDE_SHARE(PhotoEditorSection.GENERAL, PatchSettings.HIDE_SHARE, "hx_photoeditorpro_ic_share"),
    SHOW_AI_PROGRESS(PhotoEditorSection.AI_TOOLS, PatchSettings.SHOW_AI_PROGRESS, "hx_photoeditorpro_ic_progress");

    final PhotoEditorSection section;

    private final BooleanSetting setting;

    private final String iconName;

    PhotoEditorSwitch(PhotoEditorSection section, BooleanSetting setting, String iconName) {
        this.section = section;
        this.setting = setting;
        this.iconName = iconName;
    }

    @Override
    public boolean isApplied() {
        return PatchPanel.installed(this.setting);
    }

    @Override
    public String patchName() {
        return switch (this) {
            case HIDE_ADS -> PatchPanel.hideAdsName();
            case UNLOCK_PREMIUM -> PatchPanel.unlockPremiumName();
            case HIDE_SHARE -> PatchPanel.hideShareOptionsName();
            case SHOW_AI_PROGRESS -> PatchPanel.showAiProgressName();
        };
    }

    @Override
    public String description(Context context) {
        return switch (this) {
            case HIDE_ADS -> PatchPanel.hideAdsDescription();
            case UNLOCK_PREMIUM -> PatchPanel.unlockPremiumDescription();
            case HIDE_SHARE -> PatchPanel.hideShareOptionsDescription();
            case SHOW_AI_PROGRESS -> PatchPanel.showAiProgressDescription();
        };
    }

    @Override
    public String iconName() {
        return this.iconName;
    }

    @Override
    public String key() {
        return this.setting.key;
    }

    @Override
    public RestartPolicy restartPolicy() {
        return this.setting.rebootApp ? RestartPolicy.REQUIRED : RestartPolicy.LIVE;
    }

    @Override
    public boolean isEnabled(Context context) {
        return this.setting.get();
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        this.setting.save(enabled);
        return true;
    }

}
