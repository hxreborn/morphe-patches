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
package app.hxreborn.extension.deepseek.keywordrain;

import android.app.Activity;
import android.text.TextUtils;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings("unused")
public final class KeywordRainRow {

    private static final String ICON = "hx_deepseek_ic_emoji_rain";

    private KeywordRainRow() {
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
        Activity activity = menu.activity();
        String name = AppliedPatches.keywordRainName();
        RainRules rules = RainRules.parse(KeywordRain.saved());
        menu.rows().patchStates().report(name, !rules.isEmpty());
        RestartSetting setting = menu.setting(PatchSettings.KEYWORD_RAIN, RestartPolicy.LIVE, KeywordRain::saved);
        String title = MenuStrings.patchName(activity, name);
        TextView value = menu.rows()
            .valueActionRow(card, ICON, title,
                    MenuStrings.patchDescription(activity, name, AppliedPatches.keywordRainDescription()),
                    () -> new KeywordRainDialog(activity, menu.style()).show(title, () -> {
                        refresh.run();
                        setting.changed();
                    }));
        value.setText(rules.isEmpty() ? MenuStrings.text(activity, "hx_deepseek_rain_unset", "Not set")
                : rules.summary());
        value.setSingleLine(true);
        value.setEllipsize(TextUtils.TruncateAt.END);
    }

}
