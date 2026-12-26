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
package app.hxreborn.extension.shared.patchesmenu;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import android.content.Context;
import android.widget.LinearLayout;

public final class SectionCards<S extends Enum<S> & SettingsSection> {

    private final PatchesMenuScreen menu;

    private final Map<S, LinearLayout> cards;

    public SectionCards(PatchesMenuScreen menu, Class<S> sections) {
        this.menu = menu;
        this.cards = new EnumMap<>(sections);
        for (S section : sections.getEnumConstants()) {
            this.cards.put(section, menu.rows().card());
        }
    }

    public LinearLayout card(S section) {
        return this.cards.get(section);
    }

    public LinearLayout addSwitch(S section, PatchSwitch patchSwitch) {
        if (!patchSwitch.isApplied()) {
            return null;
        }
        Context context = this.menu.activity();
        return this.menu.rows()
            .savedPatchSwitchRow(card(section), patchSwitch.iconName(), patchSwitch.patchName(),
                    patchSwitch.description(context), patchSwitch.isEnabled(context), this.menu
                        .setting(patchSwitch.key(), patchSwitch.restartPolicy(), () -> patchSwitch.isEnabled(context)),
                    (enabled) -> patchSwitch.save(context, enabled));
    }

    public List<MenuSection> sections() {
        List<MenuSection> sections = new ArrayList<>();
        for (Map.Entry<S, LinearLayout> entry : this.cards.entrySet()) {
            if (entry.getValue().getChildCount() > 0) {
                SectionInfo info = entry.getKey().info();
                sections.add(new MenuSection(info.title(this.menu.activity()), info.iconName,
                        info.summary(this.menu.activity()), entry.getValue()));
            }
        }
        return sections;
    }

}
