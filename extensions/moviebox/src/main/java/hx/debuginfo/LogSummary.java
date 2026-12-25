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
package hx.debuginfo;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class LogSummary {

    private static final int MAX_TITLES = 12;

    private static final int MAX_ENTRIES_PER_LIST = 8;

    private static final String HOST_NAME = "[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}";

    private static final String HOST = "(" + HOST_NAME + ")";

    private static final String HOSTS = "(" + HOST_NAME + "(?:, " + HOST_NAME + ")*)";

    private static final String PROFILE = "(?:address withheld|viewer address in [A-Z]{2})";

    private static final String TITLE = "(\\d+/\\d+/\\d+)";

    private static final String MP4_FILE = "(?:web|tv)(\\d+)(?:-(?:id)?[A-Za-z0-9]+)?\\.mp4";

    private static final Pattern RESOURCE_LIST = Pattern.compile("resource list (\\d+) links: (.+)");

    private static final Pattern LINK = Pattern
        .compile("(\\d+)/(\\d+) (\\d+)p (app|resource-position|legacy list|user upload|website|none)(, added)?");

    private static final Pattern RESOURCE_LIST_ROUTING = Pattern
        .compile("resource list (\\d+): (routed|sized) (\\d+) of (\\d+) items");

    private static final Pattern DASH_PLAY_INFO = Pattern
        .compile("play-info " + TITLE + ": DASH on " + HOST + "(?:, app API host " + HOST + ")?");

    private static final Pattern API_HOST = Pattern.compile("play-info " + TITLE + ": app API host " + HOST);

    private static final Pattern FILES_AT = Pattern
        .compile("play-info " + TITLE + ": (direct|website|TV) files at ([\\d,]+)p(?: on " + HOSTS + ")?");

    private static final Pattern PLAY_INFO_NOTE = Pattern.compile("play-info " + TITLE
            + ": (only a \\d+p stream, looking for taller direct files|no direct file(?: above \\d+p)?"
            + "|no signed DASH resource|direct files not resolved|no website answer in \\d+ ms"
            + "|\\d+ s preview, looking for a longer direct file|no usable TV file longer than the preview"
            + "|TV files? not (?:resolved|read)|website files not resolved|no direct answer in \\d+ ms"
            + "|no stream, looking for a longer direct file|TV file size not read in \\d+ ms|no TV answer in \\d+ ms"
            + "|(?:episode length|manifest heights) not read(?: in \\d+ ms)?|no full length, app answer \\d+ s"
            + "(?:, (?:direct|website|TV) (?:none|failed|no answer)){0,3})" + "(?:, response not parsed)?");

    private static final Pattern MP4_CDN = Pattern
        .compile("(website|TV) CDN " + TITLE + " " + MP4_FILE + " on " + HOST);

    private static final Pattern WEBSITE_FILES = Pattern
        .compile("website files " + TITLE + ": (\\d+) on " + HOST + "(?:, files on " + HOSTS + ")?");

    private static final Pattern WEBSITE_PLAY = Pattern.compile(
            "website play " + TITLE + ": (?:HTTP (\\d{3})(?: ([A-Z0-9_]{1,64}))?(?:, code (-?\\d+), (\\d+) streams)?"
                    + "|no answer \\(([A-Za-z]+)\\)), referer host " + HOST);

    private static final String NOT_READ = " not read(, response not parsed)?";

    private static final Pattern SOURCE_UNREAD = Pattern
        .compile("(legacy resource list|user uploads|website page) of (\\d+)" + NOT_READ);

    private static final Pattern DIRECT_SIZE_UNREAD = Pattern
        .compile("resource list (\\d+): direct file size" + NOT_READ);

    private static final Pattern LISTING_UNREAD = Pattern
        .compile("resource list (\\d+)/(\\d+/\\d+ at \\d+p)" + NOT_READ);

    private static final Set<String> SOURCES_EXPLAINED_BY_WEBSITE = new HashSet<>(Arrays.asList("website", "none"));

    private static final Pattern DASH_FILE = Pattern.compile("DASH file " + TITLE + "@(\\d+): (\\d+) bytes from " + HOST
            + ", ready in (\\d+) ms, (\\d+) x (\\d+) KiB reads");

    private static final Pattern CDN_FILE = Pattern.compile("CDN file " + MP4_FILE + ": (\\d+) bytes in (\\d+) ms");

    private static final Pattern API_ANSWER = Pattern
        .compile("play-info from " + HOST + "(?: not used|: (unpaced CDN) instead of Edge-Cache), (\\d+) ms");

    private static final Pattern EDGE_CACHE = Pattern
        .compile("play-info: (?:no unpaced CDN from \\[[a-zA-Z0-9., -]*\\] within (\\d+) ms"
                + "|(every API host is cooling down|no time left for an unpaced CDN)), staying on Edge-Cache");

    private static final Pattern ALTERNATIVE_PLAY_INFO = Pattern
        .compile("alternative play-info (?:is on " + HOST + "|(has no signed DASH resource|is a preview))");

    private static final Pattern ANSWER_WITHOUT_FULL_LENGTH = Pattern
        .compile("/[a-zA-Z0-9/_-]+ answered without a full-length stream, ((?:full length|no answer) with " + PROFILE
                + " on " + HOST_NAME + "|no full length (?:with any profile|within \\d+ ms))");

    private static final Pattern ROWS_FILLED = Pattern.compile(
            "(legacy resource list|user upload) (\\d+): (?:filled (\\d+) of|none for) (\\d+) items without a link");

    private static final Pattern ROWS_DROPPED = Pattern
        .compile("resource list (\\d+): dropped (\\d+) items without a link or resource id");

    private static final Pattern ROWS_WITHHELD = Pattern
        .compile("(/[a-zA-Z0-9/_-]+): (\\d+) of (\\d+) rows have no link" + " with every profile \\[(" + PROFILE
                + "(?:, " + PROFILE + ")*)\\]");

    private static final Pattern FAILURE = Pattern.compile("(CDN read attempt \\d+ of \\d+ failed)|DASH request failed"
            + "|loopback port \\d+ is taken, using a free port");

    private static final Pattern HOOK = Pattern.compile("DASH interceptor installed|build tag interceptor installed"
            + "|shared request headers found|save downloads activity callbacks registered"
            + "|debug info activity callbacks registered");

    private final Map<String, JSONObject> titles = new LinkedHashMap<>();

    private final JSONObject resourceLists = new JSONObject();

    private final JSONObject websiteFileReads = new JSONObject();

    private final JSONObject failures = new JSONObject();

    private final JSONObject apiHosts = new JSONObject();

    private final JSONObject cdn = new JSONObject();

    private final Set<String> alternativeHosts = new LinkedHashSet<>();

    private final JSONObject withheldLinks = new JSONObject();

    private final Set<String> hooks = new LinkedHashSet<>();

    private boolean matched;

    void add(String line) throws JSONException {
        if (addResourceList(line) || addRowFill(line) || addPlayInfo(line) || addApiChoice(line) || addMp4Source(line)
                || addDashFile(line) || addCdnFile(line) || addFailure(line) || addHook(line)) {
            this.matched = true;
        }
    }

    boolean isEmpty() {
        return !this.matched;
    }

    void writeTo(JSONObject report) throws JSONException {
        JSONObject byTitle = new JSONObject();
        for (Map.Entry<String, JSONObject> title : this.titles.entrySet()) {
            byTitle.put(title.getKey(), withWebsiteAnswerOnRows(title.getValue()));
        }
        report.put("titles", byTitle);
        report.put("resourceLists", this.resourceLists);
        report.put("playInfo",
                new JSONObject().put("cdn", this.cdn)
                    .put("apiHosts", this.apiHosts)
                    .put("alternativeHosts", new JSONArray(this.alternativeHosts)));
        report.put("linksWithheldEverywhere", this.withheldLinks);
        report.put("websiteFileReads", this.websiteFileReads);
        report.put("failures", this.failures);
        report.put("hooks", new JSONArray(this.hooks));
    }

    private static JSONObject withWebsiteAnswerOnRows(JSONObject title) throws JSONException {
        JSONArray links = title.optJSONArray("links");
        JSONObject answer = title.optJSONObject("websitePlay");
        if (links == null || answer == null) {
            return title;
        }
        boolean attached = false;
        for (int i = 0; i < links.length(); i++) {
            JSONObject link = links.getJSONObject(i);
            if (SOURCES_EXPLAINED_BY_WEBSITE.contains(link.optString("source"))) {
                link.put("websitePlay", answer);
                attached = true;
            }
        }
        if (attached) {
            title.remove("websitePlay");
        }
        return title;
    }

    private boolean addApiChoice(String line) throws JSONException {
        Matcher answer = API_ANSWER.matcher(line);
        if (answer.matches()) {
            boolean unpaced = answer.group(2) != null;
            this.apiHosts.put(answer.group(1),
                    new JSONObject().put("usedForCdn", unpaced).put("ms", Long.parseLong(answer.group(3))));
            if (unpaced) {
                this.cdn.put("choice", "unpaced CDN").put("from", answer.group(1)).remove("reason");
            }
            return true;
        }
        Matcher edge = EDGE_CACHE.matcher(line);
        if (edge.matches()) {
            this.cdn.put("choice", "Edge-Cache")
                .put("reason", (edge.group(2) != null) ? edge.group(2) : "no unpaced CDN in " + edge.group(1) + " ms")
                .remove("from");
            return true;
        }
        Matcher alternative = ALTERNATIVE_PLAY_INFO.matcher(line);
        if (alternative.matches()) {
            this.alternativeHosts.add((alternative.group(1) != null) ? alternative.group(1) : alternative.group(2));
            return true;
        }
        Matcher withoutFullLength = ANSWER_WITHOUT_FULL_LENGTH.matcher(line);
        if (withoutFullLength.matches()) {
            this.cdn.put("answerWithoutFullLength", withoutFullLength.group(1));
            return true;
        }
        return false;
    }

    private boolean addRowFill(String line) throws JSONException {
        Matcher filled = ROWS_FILLED.matcher(line);
        if (filled.matches()) {
            String source = filled.group(1).equals("user upload") ? "userUploadFilled" : "legacyListFilled";
            String count = (filled.group(3) != null) ? filled.group(3) : "0";
            resourceList(filled.group(2)).put(source, count + " of " + filled.group(4));
            return true;
        }
        Matcher dropped = ROWS_DROPPED.matcher(line);
        if (dropped.matches()) {
            resourceList(dropped.group(1)).put("dropped", Integer.parseInt(dropped.group(2)));
            return true;
        }
        Matcher source = SOURCE_UNREAD.matcher(line);
        if (source.matches()) {
            resourceList(source.group(2)).put(unreadSourceKey(source.group(1)), unreadState(source.group(3)));
            return true;
        }
        Matcher size = DIRECT_SIZE_UNREAD.matcher(line);
        if (size.matches()) {
            resourceList(size.group(1)).put("directFileSize", unreadState(size.group(2)));
            return true;
        }
        Matcher listing = LISTING_UNREAD.matcher(line);
        if (listing.matches()) {
            appendOnce(resourceList(listing.group(1)), "listingsNotRead", listing.group(2));
            return true;
        }
        Matcher withheld = ROWS_WITHHELD.matcher(line);
        if (withheld.matches()) {
            this.withheldLinks.put(withheld.group(1),
                    new JSONObject().put("rowsWithoutLink", Integer.parseInt(withheld.group(2)))
                        .put("rows", Integer.parseInt(withheld.group(3)))
                        .put("profiles", strings(withheld.group(4))));
            return true;
        }
        return false;
    }

    private static String unreadSourceKey(String source) {
        switch (source) {
            case "legacy resource list":
                return "legacyList";
            case "user uploads":
                return "userUploads";
            default:
                return "websitePage";
        }
    }

    private static String unreadState(String notParsed) {
        return (notParsed != null) ? "not parsed" : "not read";
    }

    private JSONObject resourceList(String subjectId) throws JSONException {
        return child(this.resourceLists, subjectId);
    }

    private static JSONObject child(JSONObject parent, String key) throws JSONException {
        JSONObject child = parent.optJSONObject(key);
        if (child == null) {
            child = new JSONObject();
            parent.put(key, child);
        }
        return child;
    }

    private boolean addFailure(String line) throws JSONException {
        Matcher failure = FAILURE.matcher(line);
        if (!failure.matches()) {
            return false;
        }
        String kind = (failure.group(1) != null) ? "CDN read attempt failed" : line;
        this.failures.put(kind, this.failures.optInt(kind) + 1);
        return true;
    }

    private boolean addHook(String line) {
        return HOOK.matcher(line).matches() && this.hooks.add(line);
    }

    private boolean addResourceList(String line) throws JSONException {
        Matcher list = RESOURCE_LIST.matcher(line);
        if (list.matches()) {
            Map<String, JSONArray> linksByTitle = new LinkedHashMap<>();
            Matcher link = LINK.matcher(list.group(2));
            while (link.find()) {
                String key = list.group(1) + "/" + link.group(1) + "/" + link.group(2);
                JSONArray links = linksByTitle.get(key);
                if (links == null) {
                    links = new JSONArray();
                    linksByTitle.put(key, links);
                }
                links.put(new JSONObject().put("height", Integer.parseInt(link.group(3)))
                    .put("source", link.group(4))
                    .put("addedByPatch", link.group(5) != null));
            }
            for (Map.Entry<String, JSONArray> links : linksByTitle.entrySet()) {
                entryFor(links.getKey()).put("links", links.getValue());
            }
            return !linksByTitle.isEmpty();
        }
        Matcher routing = RESOURCE_LIST_ROUTING.matcher(line);
        if (routing.matches()) {
            resourceList(routing.group(1)).put(routing.group(2), Integer.parseInt(routing.group(3)))
                .put("items", Integer.parseInt(routing.group(4)));
            return true;
        }
        return false;
    }

    private boolean addPlayInfo(String line) throws JSONException {
        Matcher dash = DASH_PLAY_INFO.matcher(line);
        if (dash.matches()) {
            JSONObject title = entryFor(dash.group(1)).put("dashHost", dash.group(2));
            if (dash.group(3) != null) {
                title.put("apiHost", dash.group(3));
            }
            return true;
        }
        Matcher api = API_HOST.matcher(line);
        if (api.matches()) {
            entryFor(api.group(1)).put("apiHost", api.group(2));
            return true;
        }
        Matcher files = FILES_AT.matcher(line);
        if (files.matches()) {
            JSONObject entry = new JSONObject().put("heights", numbers(files.group(3)));
            if (files.group(4) != null) {
                entry.put("hosts", strings(files.group(4)));
            }
            entryFor(files.group(1)).put(files.group(2) + "Files", entry);
            return true;
        }
        Matcher note = PLAY_INFO_NOTE.matcher(line);
        if (note.matches()) {
            appendOnce(entryFor(note.group(1)), "notes", note.group(2));
            return true;
        }
        return false;
    }

    private boolean addMp4Source(String line) throws JSONException {
        Matcher cdn = MP4_CDN.matcher(line);
        if (cdn.matches()) {
            appendOnce(entryFor(cdn.group(2)), cdn.group(1) + "Cdn",
                    new JSONObject().put("height", Integer.parseInt(cdn.group(3))).put("host", cdn.group(4)));
            return true;
        }
        Matcher play = WEBSITE_PLAY.matcher(line);
        if (play.matches()) {
            entryFor(play.group(1)).put("websitePlay", websitePlay(play));
            return true;
        }
        Matcher files = WEBSITE_FILES.matcher(line);
        if (files.matches()) {
            JSONObject page = new JSONObject().put("streams", Integer.parseInt(files.group(2)))
                .put("pageHost", files.group(3));
            if (files.group(4) != null) {
                page.put("fileHosts", strings(files.group(4)));
            }
            entryFor(files.group(1)).put("website", page);
            return true;
        }
        return false;
    }

    private static JSONObject websitePlay(Matcher play) throws JSONException {
        JSONObject answer = new JSONObject();
        if (play.group(2) != null) {
            answer.put("status", Integer.parseInt(play.group(2)));
        }
        if (play.group(3) != null) {
            answer.put("reason", play.group(3));
        }
        if (play.group(4) != null) {
            answer.put("code", Integer.parseInt(play.group(4))).put("streams", Integer.parseInt(play.group(5)));
        }
        if (play.group(6) != null) {
            answer.put("failure", play.group(6));
        }
        return answer.put("refererHost", play.group(7));
    }

    private boolean addDashFile(String line) throws JSONException {
        Matcher dash = DASH_FILE.matcher(line);
        if (!dash.matches()) {
            return false;
        }
        appendOnce(entryFor(dash.group(1)), "dashFiles",
                new JSONObject().put("height", Integer.parseInt(dash.group(2)))
                    .put("bytes", Long.parseLong(dash.group(3)))
                    .put("host", dash.group(4))
                    .put("readyMs", Long.parseLong(dash.group(5)))
                    .put("parallelReads", Integer.parseInt(dash.group(6)))
                    .put("readKiB", Integer.parseInt(dash.group(7))));
        return true;
    }

    private boolean addCdnFile(String line) throws JSONException {
        Matcher read = CDN_FILE.matcher(line);
        if (!read.matches()) {
            return false;
        }
        String height = read.group(1);
        JSONObject reads = child(this.websiteFileReads, height);
        reads.put("count", reads.optInt("count") + 1)
            .put("bytes", reads.optLong("bytes") + Long.parseLong(read.group(2)))
            .put("ms", reads.optLong("ms") + Long.parseLong(read.group(3)));
        return true;
    }

    private JSONObject entryFor(String key) {
        JSONObject title = this.titles.remove(key);
        if (title == null) {
            title = new JSONObject();
        }
        this.titles.put(key, title);
        if (this.titles.size() > MAX_TITLES) {
            Iterator<String> oldest = this.titles.keySet().iterator();
            oldest.next();
            oldest.remove();
        }
        return title;
    }

    private static void appendOnce(JSONObject title, String name, Object value) throws JSONException {
        JSONArray list = title.optJSONArray(name);
        if (list == null) {
            list = new JSONArray();
            title.put(name, list);
        }
        if (contains(list, value)) {
            return;
        }
        if (list.length() == MAX_ENTRIES_PER_LIST) {
            list.remove(0);
        }
        list.put(value);
    }

    private static boolean contains(JSONArray list, Object value) {
        for (int i = 0; i < list.length(); i++) {
            if (String.valueOf(list.opt(i)).equals(String.valueOf(value))) {
                return true;
            }
        }
        return false;
    }

    private static JSONArray numbers(String joined) {
        JSONArray values = new JSONArray();
        for (String value : joined.split(",")) {
            values.put(Integer.parseInt(value));
        }
        return values;
    }

    private static JSONArray strings(String joined) {
        JSONArray values = new JSONArray();
        for (String value : joined.split(", ")) {
            values.put(value);
        }
        return values;
    }

}
