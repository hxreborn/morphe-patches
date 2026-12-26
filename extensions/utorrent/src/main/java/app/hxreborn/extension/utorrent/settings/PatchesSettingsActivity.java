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
package app.hxreborn.extension.utorrent.settings;

import android.content.SharedPreferences;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.torrent.TorrentSettingsActivity;
import app.hxreborn.extension.shared.torrent.TorrentSettingsStyle;
import app.hxreborn.extension.utorrent.PatchSettings;
import app.hxreborn.extension.utorrent.theme.AmoledTheme;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends TorrentSettingsActivity {

    private static final String SETTING_DESCRIPTION = "Makes dark surfaces pure black";

    private static final int DARK_TRACK_COLOR = 0xFF37802B;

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
        return new TorrentSettingsStyle(this, PatchSettings.isDark(this),
                AmoledTheme.resourceId(TorrentSettingsStyle.darkBackgroundId()));
    }

    @Override
    protected int switchTrackColor(SettingsStyle style) {
        return style.dark ? DARK_TRACK_COLOR : style.accent;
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
        return "µTorrent must restart to apply the change";
    }

}
