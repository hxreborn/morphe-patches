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
package hx.rewrite;

import java.util.ArrayList;
import java.util.List;

import android.net.Uri;
import android.text.TextUtils;
import hx.source.Endpoints;

final class ResourceListRequest {

    private static final String MEMBERSHIP_PARAMETER = "isVip";

    private ResourceListRequest() {
    }

    static String listingUrl(String url) {
        Uri requested = Uri.parse(url);
        String unversionedPath = Endpoints.unversionedResourceList(requested.getEncodedPath());
        if (unversionedPath == null) {
            return null;
        }
        Uri.Builder listing = requested.buildUpon()
            .encodedPath(unversionedPath)
            .encodedQuery(withoutMembershipParameter(requested.getEncodedQuery()));
        return listing.build().toString();
    }

    private static String withoutMembershipParameter(String encodedQuery) {
        if (encodedQuery == null) {
            return null;
        }
        List<String> keptParameters = new ArrayList<>();
        for (String parameter : encodedQuery.split("&", -1)) {
            String name = Uri.decode(parameter.split("=", 2)[0]);
            if (!MEMBERSHIP_PARAMETER.equals(name)) {
                keptParameters.add(parameter);
            }
        }
        return keptParameters.isEmpty() ? null : TextUtils.join("&", keptParameters);
    }

}
