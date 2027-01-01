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
package hx.source;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import android.net.Uri;
import org.json.JSONArray;
import org.json.JSONObject;

public final class Endpoints {

    public static final String API_PATH_PREFIX = "/wefeed-mobile-bff/";

    public static final String RESOURCE_POSITION = "wefeed-mobile-bff/subject-api/resource-position";

    public static final String USER_PROFILE = "wefeed-mobile-bff/user-api/profile";

    public static final String MEMBER_DETAIL = "wefeed-mobile-bff/vip/member/detail";

    public static final String APP_TAB = "wefeed-mobile-bff/subject-api/bottom-tab";

    public static final String OPERATING_PAGE = "wefeed-mobile-bff/tab-operating-page";

    public static final String SKU_PROMOTION = "wefeed-mobile-bff/activity/marketing/sku-promotion";

    static final String PLAY_INFO = "wefeed-mobile-bff/subject-api/play-info/v2";

    static final String SUBJECT = "wefeed-mobile-bff/subject-api/get";

    static final String WEBSITE_PLAY = "wefeed-h5api-bff/subject/play";

    static final String RESOURCE_POSITION_V2 = "wefeed-mobile-bff/subject-api/resource-position/v2";

    static final String RESOURCE_LIST_V2 = "wefeed-mobile-bff/subject-api/resource/v2";

    static final String LEGACY_RESOURCE_LIST = "wefeed-mobile-bff/subject-api/resource";

    static final String UPLOAD_OF_SUBJECT = "wefeed-mobile-bff/ugc/video/first-by-subject";

    static final String UPLOAD_DOWNLOADS = "wefeed-mobile-bff/ugc/video/download";

    static final String UPLOAD_COLLECTION_DOWNLOADS = "wefeed-mobile-bff/ugc/collection/download-list";

    static final String UPGRADE_NOTICE_PATH = "aoneroom.com/other/";

    static final String TV_PLAY_INFO = "wefeed-tv-bff/subject/play-info/v2";

    private static final String SUBJECT_API = API_PATH_PREFIX + "subject-api/";

    private static final String PREVIEW_PATH_PREFIX = "/preview/";

    private static final String ESCAPED_UPGRADE_NOTICE_PATH = "aoneroom.com\\/other\\/";

    private static final Pattern HOME_ROWS = Pattern.compile(
            "\\A/wefeed-mobile-bff/(?:(?:ugc/operating/)?tab-operating|tab-operating-page|tv-channel-operating)/?\\z");

    private static final Pattern HEIGHT = Pattern.compile("\\d{3,4}");

    private static final Pattern PLAY_INFO_PATTERN = endpointPattern("play-info");

    private static final Pattern RESOURCE_LIST_PATTERN = endpointPattern("resource");

    private static final Pattern RESOURCE_POSITION_PATTERN = endpointPattern("resource-position");

    private Endpoints() {
    }

    public static boolean isApi(String path) {
        return path != null && path.contains(API_PATH_PREFIX);
    }

    public static boolean isSubjectApi(String path) {
        return path != null && path.contains(SUBJECT_API);
    }

    public static boolean isHomeRows(String path) {
        return matches(HOME_ROWS, path);
    }

    public static boolean isPlayInfo(String path) {
        return matches(PLAY_INFO_PATTERN, path);
    }

    public static boolean isResourceList(String path) {
        return matches(RESOURCE_LIST_PATTERN, path);
    }

    public static boolean isLegacyResourceList(String path) {
        if (path == null) {
            return false;
        }
        Matcher resourceList = RESOURCE_LIST_PATTERN.matcher(path);
        return resourceList.matches() && resourceList.group(2) == null;
    }

    public static boolean isResourcePosition(String path) {
        return matches(RESOURCE_POSITION_PATTERN, path);
    }

    public static boolean limitsStreamsByLocation(String path) {
        return isPlayInfo(path) || listsResourceLinks(path);
    }

    public static boolean issuesLinks(String path) {
        return limitsStreamsByLocation(path) || path.endsWith(UPLOAD_OF_SUBJECT) || path.endsWith(UPLOAD_DOWNLOADS)
                || path.endsWith(UPLOAD_COLLECTION_DOWNLOADS);
    }

    public static boolean listsResourceLinks(String path) {
        return isResourceList(path) || isResourcePosition(path);
    }

    public static boolean carriesUpgradeNotice(String body) {
        return body.contains(UPGRADE_NOTICE_PATH) || body.contains(ESCAPED_UPGRADE_NOTICE_PATH);
    }

    public static boolean isPreview(String url) {
        String path = Uri.parse(url).getPath();
        return path != null && path.startsWith(PREVIEW_PATH_PREFIX);
    }

    static JSONArray previewsIn(JSONArray streams) {
        JSONArray previews = new JSONArray();
        for (int i = 0; i < streams.length(); i++) {
            JSONObject stream = streams.optJSONObject(i);
            if (stream != null && isPreview(stream.optString("url"))) {
                previews.put(stream);
            }
        }
        return previews;
    }

    public static boolean hasPreviewStream(JSONObject playInfoData) {
        return previewsIn(streamsOf(playInfoData)).length() > 0;
    }

    public static JSONArray streamsOf(JSONObject playInfoData) {
        JSONArray streams = (playInfoData != null) ? playInfoData.optJSONArray("streams") : null;
        return (streams != null) ? streams : new JSONArray();
    }

    public static int longestSeconds(JSONArray streams) {
        int longest = 0;
        for (int i = 0; i < streams.length(); i++) {
            JSONObject stream = streams.optJSONObject(i);
            longest = Math.max(longest, (stream != null) ? stream.optInt("duration") : 0);
        }
        return longest;
    }

    public static int tallestHeight(JSONArray streams) {
        int tallest = 0;
        for (int i = 0; i < streams.length(); i++) {
            JSONObject stream = streams.optJSONObject(i);
            tallest = Math.max(tallest, (stream != null) ? tallestIn(stream.optString("resolutions")) : 0);
        }
        return tallest;
    }

    public static int tallestIn(String resolutions) {
        int tallest = 0;
        for (int height : heightsIn(resolutions)) {
            tallest = Math.max(tallest, height);
        }
        return tallest;
    }

    public static List<Integer> heightsIn(String resolutions) {
        List<Integer> heights = new ArrayList<>();
        Matcher height = HEIGHT.matcher(resolutions);
        while (height.find()) {
            heights.add(Integer.parseInt(height.group()));
        }
        return heights;
    }

    private static Pattern endpointPattern(String endpoint) {
        return Pattern.compile("\\A(/(?:[^/?#]+/)*wefeed-mobile-bff/subject-api/" + endpoint + ")(/v[0-9]+)?/?\\z");
    }

    private static boolean matches(Pattern pattern, String path) {
        return path != null && pattern.matcher(path).matches();
    }

}
