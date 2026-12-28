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
package app.hxreborn.extension.oneweather.todaycards;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.hxreborn.extension.oneweather.PatchSettings;
import app.hxreborn.extension.oneweather.settings.AppliedPatches;

@SuppressWarnings("unused")
public final class TodayCards {

    private static volatile List<String> offeredKeys = Collections.emptyList();

    private TodayCards() {
    }

    public static Map<String, Object> removeHidden(Map<String, Object> cards) {
        offeredKeys = new ArrayList<>(cards.keySet());
        Map<String, Object> visible = new LinkedHashMap<>(cards);
        for (SwitchedCards switched : SwitchedCards.values()) {
            if (switched.areHidden()) {
                visible.keySet().removeAll(switched.cardKeys);
            }
        }
        if (AppliedPatches.isApplied(AppliedPatches.HIDE_TODAY_CARDS)) {
            visible.keySet().removeAll(PatchSettings.hiddenTodayCards());
        }
        return visible;
    }

    public static List<TodayCard> offered() {
        List<TodayCard> cards = new ArrayList<>();
        for (String key : offeredKeys) {
            TodayCard card = TodayCard.forKey(key);
            if (card != null) {
                cards.add(card);
            }
        }
        return cards.isEmpty() ? Arrays.asList(TodayCard.values()) : cards;
    }

}
