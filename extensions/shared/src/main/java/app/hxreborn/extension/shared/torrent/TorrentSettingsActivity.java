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
package app.hxreborn.extension.shared.torrent;

import java.util.Arrays;
import java.util.Collection;

import android.view.View;

import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@SuppressWarnings("unused")
public abstract class TorrentSettingsActivity extends PatchesSettingsActivityBase {

    private static final String SETTING_TITLE = "Prefer AMOLED in dark mode";

    @Override
    protected View createContent() {
        SectionCards<TorrentSettingSection> cards = new SectionCards<>(this, TorrentSettingSection.class);
        RestartSetting amoled = setting(amoledKey(), RestartPolicy.REQUIRED, this::isAmoledEnabled);
        rows().switchRow(cards.card(TorrentSettingSection.APPEARANCE), TorrentSettingsStyle.themeIconId(),
                SETTING_TITLE, amoledDescription(), isAmoledEnabled(), amoled, this::setAmoledEnabled);
        rows().patchStates().trackSwitch(amoledPatchName(), amoled);
        return createSectionedContent(cards.sections(), this::confirmReset);
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return Arrays.asList(premiumPatchName(), fixScreenInsetsName(), disableTrackingName());
    }

    @Override
    protected int settingsTheme() {
        return menuTheme();
    }

    @Override
    protected SettingsRows createRows(SettingsStyle style) {
        return new TorrentSettingsRows(this, style, switchTrackColor(style));
    }

    protected int switchTrackColor(SettingsStyle style) {
        return style.accent;
    }

    protected abstract String amoledKey();

    protected abstract String amoledDescription();

    protected abstract boolean isAmoledEnabled();

    protected abstract boolean setAmoledEnabled(boolean enabled);

    static int menuTheme() {
        return 0;
    }

    private static String amoledPatchName() {
        return null;
    }

    private static String premiumPatchName() {
        return null;
    }

    private static String fixScreenInsetsName() {
        return null;
    }

    private static String disableTrackingName() {
        return null;
    }

}
