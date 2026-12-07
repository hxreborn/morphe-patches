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
package hx.gateway;

import hx.source.Endpoints;
import org.json.JSONArray;
import org.json.JSONObject;

final class WithheldLinks {

    private WithheldLinks() {
    }

    static boolean areWithheld(String path, JSONObject data) {
        JSONArray rows = (data != null) ? data.optJSONArray("list") : null;
        if (rows == null || Endpoints.isPlayInfo(path)) {
            return false;
        }
        if (Endpoints.isResourcePosition(path)) {
            return rows.length() == 0 || isWithoutLink(rows.optJSONObject(0));
        }
        return countWithoutLink(rows) > 0;
    }

    static int countWithoutLink(JSONArray rows) {
        int withoutLink = 0;
        for (int i = 0; i < rows.length(); i++) {
            if (isWithoutLink(rows.optJSONObject(i))) {
                withoutLink++;
            }
        }
        return withoutLink;
    }

    private static boolean isWithoutLink(JSONObject row) {
        return row != null && row.has("resourceLink") && row.optString("resourceLink").isEmpty();
    }

}
