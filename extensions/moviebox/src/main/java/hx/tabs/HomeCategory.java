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
package hx.tabs;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class HomeCategory {

    static final String TRENDING_TYPE = "TrenTab";

    private static final String SHORT_TV_TYPE = "ShortTvTab";

    private static final Set<String> ROW_TYPES = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(TRENDING_TYPE, "OperateTab", "SubjTab", "TVChannelTab", SHORT_TV_TYPE)));

    private static final String BUZZBOX_TYPE = "CommunityTab";

    public final String code;

    public final String tabId;

    public final String name;

    private final String type;

    HomeCategory(String code, String tabId, String name, String type) {
        this.code = code;
        this.tabId = tabId;
        this.name = name;
        this.type = type;
    }

    static boolean showsRows(String type) {
        return ROW_TYPES.contains(type);
    }

    public boolean hasRows() {
        return showsRows(this.type);
    }

    boolean isShortTv() {
        return SHORT_TV_TYPE.equals(this.type);
    }

    public boolean isBuzzBox() {
        return BUZZBOX_TYPE.equals(this.type);
    }

}
