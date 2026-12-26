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

import java.util.Iterator;
import java.util.regex.Pattern;

import org.json.JSONObject;

public final class HomeRow {

    private static final String SEPARATOR = "\t";

    private static final int FIELDS = 4;

    private static final String BANNER_TYPE = "BANNER";

    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    public final String title;

    private final String opId;

    private final String tabId;

    private final String type;

    HomeRow(String opId, String tabId, String type, String title) {
        this.opId = opId;
        this.tabId = tabId;
        this.type = type;
        this.title = title;
    }

    static HomeRow fromItem(String tabId, JSONObject item) {
        String title = WHITESPACE.matcher(item.optString("title")).replaceAll(" ").trim();
        return new HomeRow(item.optString("opId"), tabId, item.optString("type"), title);
    }

    static HomeRow parse(String saved) {
        String[] fields = saved.split(SEPARATOR, FIELDS);
        return (fields.length == FIELDS) ? new HomeRow(fields[0], fields[1], fields[2], fields[3]) : null;
    }

    public String serialize() {
        return this.opId + SEPARATOR + this.tabId + SEPARATOR + this.type + SEPARATOR + this.title;
    }

    static boolean isBanner(JSONObject item) {
        return BANNER_TYPE.equals(item.optString("type"));
    }

    public boolean isBanner() {
        return BANNER_TYPE.equals(this.type);
    }

    public boolean isInCategory(String categoryTabId) {
        return this.tabId.equals(categoryTabId);
    }

    private boolean isSameRow(HomeRow other) {
        if (!this.tabId.equals(other.tabId)) {
            return false;
        }
        if (!this.opId.isEmpty() && this.opId.equals(other.opId)) {
            return true;
        }
        return this.type.equals(other.type)
                && (isBanner() || (!this.title.isEmpty() && this.title.equals(other.title)));
    }

    public void removeFrom(Iterable<HomeRow> rows) {
        for (Iterator<HomeRow> remaining = rows.iterator(); remaining.hasNext();) {
            if (isSameRow(remaining.next())) {
                remaining.remove();
            }
        }
    }

    public boolean isIn(Iterable<HomeRow> rows) {
        for (HomeRow row : rows) {
            if (isSameRow(row)) {
                return true;
            }
        }
        return false;
    }

}
