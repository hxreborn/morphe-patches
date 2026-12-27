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
package app.hxreborn.extension.bittorrent.settings;

import android.content.SharedPreferences;

import app.hxreborn.extension.bittorrent.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.torrent.TorrentSettingsActivity;
import app.hxreborn.extension.shared.torrent.TorrentSettingsStyle;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends TorrentSettingsActivity {

    private static final String SETTING_DESCRIPTION = "Makes dialogs and cards pure black";

    @Override
    protected String amoledKey() {
        return PatchSettings.AMOLED_KEY;
    }

    @Override
    protected String amoledDescription() {
        return SETTING_DESCRIPTION;
    }

    @Override
    protected boolean isAmoledEnabled() {
        return PatchSettings.isEnabled();
    }

    @Override
    protected boolean setAmoledEnabled(boolean enabled) {
        return PatchSettings.setEnabled(enabled);
    }

    @Override
    protected void initializeSettings() {
        PatchSettings.initialize(this);
    }

    @Override
    protected SettingsStyle createStyle() {
        return new TorrentSettingsStyle(this, PatchSettings.isDark(this), TorrentSettingsStyle.darkBackgroundId());
    }

    @Override
    protected SharedPreferences preferencesForRestart() {
        return getSharedPreferences(PatchSettings.PREFERENCES_NAME, MODE_PRIVATE);
    }

    @Override
    protected boolean resetToDefaults() {
        return PatchSettings.resetToDefaults();
    }

    @Override
    protected String logTag() {
        return PatchSettings.LOG_TAG;
    }

    @Override
    protected String restartMessage() {
        return "BitTorrent must restart to apply the change";
    }

}
