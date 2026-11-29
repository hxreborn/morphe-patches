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
package hx.source;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Endpoints {

    public static final String API_PATH_PREFIX = "/wefeed-mobile-bff/";

    public static final String RESOURCE_POSITION = "wefeed-mobile-bff/subject-api/resource-position";

    public static final String USER_PROFILE = "wefeed-mobile-bff/user-api/profile";

    public static final String MEMBER_DETAIL = "wefeed-mobile-bff/vip/member/detail";

    public static final String APP_TAB = "wefeed-mobile-bff/subject-api/bottom-tab";

    public static final String OPERATING_PAGE = "wefeed-mobile-bff/tab-operating-page";

    public static final String SKU_PROMOTION = "wefeed-mobile-bff/activity/marketing/sku-promotion";

    static final String PLAY_INFO = "wefeed-mobile-bff/subject-api/play-info/v2";

    static final String RESOURCE_POSITION_V2 = "wefeed-mobile-bff/subject-api/resource-position/v2";

    static final String RESOURCE_LIST = "wefeed-mobile-bff/subject-api/resource";

    static final String RESOURCE_LIST_V2 = "wefeed-mobile-bff/subject-api/resource/v2";

    static final String UPGRADE_NOTICE_PATH = "aoneroom.com/other/";

    private static final String ESCAPED_UPGRADE_NOTICE_PATH = "aoneroom.com\\/other\\/";

    private static final Pattern PLAY_INFO_PATTERN = endpointPattern("play-info");

    private static final Pattern RESOURCE_LIST_PATTERN = endpointPattern("resource");

    private static final Pattern RESOURCE_POSITION_PATTERN = endpointPattern("resource-position");

    private Endpoints() {
    }

    public static boolean isPlayInfo(String path) {
        return matches(PLAY_INFO_PATTERN, path);
    }

    public static boolean isResourceList(String path) {
        return matches(RESOURCE_LIST_PATTERN, path);
    }

    public static String unversionedResourceList(String path) {
        if (path == null) {
            return null;
        }
        Matcher listing = RESOURCE_LIST_PATTERN.matcher(path);
        return (listing.matches() && listing.group(2) != null) ? listing.group(1) : null;
    }

    public static boolean isResourcePosition(String path) {
        return matches(RESOURCE_POSITION_PATTERN, path);
    }

    public static boolean limitsStreamsByLocation(String path) {
        return isPlayInfo(path) || listsResourceLinks(path);
    }

    public static boolean listsResourceLinks(String path) {
        return isResourceList(path) || isResourcePosition(path);
    }

    public static boolean carriesUpgradeNotice(String body) {
        return body.contains(UPGRADE_NOTICE_PATH) || body.contains(ESCAPED_UPGRADE_NOTICE_PATH);
    }

    private static Pattern endpointPattern(String endpoint) {
        return Pattern.compile("\\A(/(?:[^/?#]+/)*wefeed-mobile-bff/subject-api/" + endpoint + ")(/v[0-9]+)?/?\\z");
    }

    private static boolean matches(Pattern pattern, String path) {
        return path != null && pattern.matcher(path).matches();
    }

}
