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
package app.hxreborn.extension.tradingview.community;

import java.util.ArrayList;
import java.util.List;

import android.view.View;

import app.hxreborn.extension.tradingview.PatchSettings;
import app.hxreborn.extension.tradingview.settings.PatchSwitch;

@SuppressWarnings("unused")
public final class CommunityTab {

    private CommunityTab() {
    }

    public static void hide(View tab) {
        if (tab != null && PatchSettings.isEnabled(tab.getContext(), PatchSettings.HIDE_COMMUNITY_TAB)) {
            tab.setVisibility(View.GONE);
        }
    }

    public static List<Object> withoutHidden(List<Object> tabs, Object communityTab) {
        if (!PatchSwitch.isOn(PatchSettings.HIDE_COMMUNITY_TAB)) {
            return tabs;
        }
        List<Object> shown = new ArrayList<>(tabs);
        shown.remove(communityTab);
        return shown;
    }

}
