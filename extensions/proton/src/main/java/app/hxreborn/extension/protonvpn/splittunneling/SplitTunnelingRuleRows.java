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
package app.hxreborn.extension.protonvpn.splittunneling;

import java.lang.reflect.Proxy;
import java.util.List;

import android.view.View;

import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.SettingsScreen;
import app.hxreborn.extension.protonvpn.settings.VpnSettings;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class SplitTunnelingRuleRows {

    private static volatile Object rulesRowOnClickProxy;

    private SplitTunnelingRuleRows() {

    }

    public static void add(SettingsScreen screen, List<View> rows) {
        SplitTunnelingRules.warmCacheInBackground();
        screen.reportPatchState(VpnSettings.splitTunnelingRulesName(), SplitTunnelingRuleSettings.isActive());
        rows.add(screen.choiceRow(PatchesIcons.ALT_ROUTE, SplitTunnelingRuleEditor.SETTINGS_ROW_TITLE,
                SplitTunnelingRuleEditor.summary(),
                screen.setting(SplitTunnelingRuleSettings.CATEGORIES, RestartPolicy.LIVE,
                        () -> new java.util.ArrayList<>(
                                java.util.Arrays.asList(SplitTunnelingRuleSettings.categories().toString(),
                                        SplitTunnelingRuleSettings.keywordText()))),
                (change) -> SplitTunnelingRuleEditor.show(screen.activity(), () -> {
                    screen.recreateContent();
                    change.changed();
                })));
    }

    public static Object rulesRowOnClick(Class<?> onClickType) {
        if (rulesRowOnClickProxy == null) {
            rulesRowOnClickProxy = Proxy.newProxyInstance(SplitTunnelingRuleRows.class.getClassLoader(),
                    new Class<?>[] { onClickType }, new SplitTunnelingRulesRowClick());
        }
        return rulesRowOnClickProxy;
    }

    public static String rulesRowSummary() {
        SplitTunnelingRules.warmCacheInBackground();
        return SplitTunnelingRuleEditor.summary();
    }

    public static String appsSummary(String pickedApps) {
        SplitTunnelingRules.warmCacheInBackground();
        final int count = SplitTunnelingRuleSettings.matchCount();
        if (!SplitTunnelingRuleSettings.isActive() || count <= 0) {
            return pickedApps;
        }
        return pickedApps + SplitTunnelingRuleEditor.SUMMARY_SEPARATOR + count + " by rules";
    }

}
