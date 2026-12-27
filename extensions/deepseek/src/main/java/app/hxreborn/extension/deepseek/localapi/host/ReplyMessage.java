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
package app.hxreborn.extension.deepseek.localapi.host;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import app.hxreborn.extension.deepseek.localapi.chat.ChatSink;
import app.hxreborn.extension.deepseek.localapi.chat.ChatUsage;

final class ReplyMessage {

    private static final String ROOT = "response";

    private static final String FRAGMENTS = "fragments";

    private static final String CONTENT = "content";

    private static final String FILTERED = "CONTENT_FILTER";

    private static final String[] SNAPSHOT_FIELDS = { "status", "quasi_status", "usage_breakdown", FRAGMENTS };

    private final ChatSink sink;

    private final PatchScope scope = new PatchScope();

    private List<ReplyFragment> fragments = new ArrayList<>();

    private String status = "";

    private String quasiStatus = "";

    private JSONObject usageBreakdown = new JSONObject();

    private boolean started;

    private boolean answered;

    private boolean templateSeen;

    private boolean sentTextReplaced;

    ReplyMessage(ChatSink sink) {
        this.sink = sink;
    }

    void accept(JSONObject event) {
        if (this.started) {
            apply("", this.scope, event);
            return;
        }
        JSONObject root = event.optJSONObject("v");
        JSONObject snapshot = (root != null) ? root.optJSONObject(ROOT) : null;
        if (snapshot != null) {
            this.started = true;
            for (String field : SNAPSHOT_FIELDS) {
                set(field, snapshot.opt(field));
            }
        }
    }

    boolean isAnswered() {
        return this.answered;
    }

    boolean isFiltered() {
        return FILTERED.equals(this.status) || FILTERED.equals(this.quasiStatus) || this.templateSeen
                || this.sentTextReplaced;
    }

    boolean hasFinalStatus() {
        switch (this.status) {
            case "FINISHED":
            case "INCOMPLETE":
            case "INTERRUPTED":
            case FILTERED:
                return true;
            default:
                return false;
        }
    }

    String status() {
        return this.status;
    }

    ChatUsage usage() {
        return TokenUsage.of(this.usageBreakdown);
    }

    private void apply(String basePath, PatchScope patchScope, JSONObject patch) {
        if (!patch.has("v")) {
            return;
        }
        patchScope.inherit(patch);
        String path = basePath + "/" + patchScope.path();
        Object value = patch.opt("v");
        switch (patchScope.operation()) {
            case "SET":
                change(segments(path), value, false);
                break;
            case "APPEND":
                change(segments(path), value, true);
                break;
            case "BATCH":
                if (value instanceof JSONArray) {
                    applyBatch(path, (JSONArray) value);
                }
                break;
            default:
                break;
        }
    }

    private void applyBatch(String path, JSONArray patches) {
        PatchScope batchScope = new PatchScope();
        for (int index = 0; index < patches.length(); index++) {
            JSONObject patch = patches.optJSONObject(index);
            if (patch != null) {
                apply(path, batchScope, patch);
            }
        }
    }

    private void change(List<String> path, Object value, boolean append) {
        if (path.size() < 2 || !ROOT.equals(path.get(0))) {
            return;
        }
        String field = path.get(1);
        if (path.size() == 2) {
            if (!append) {
                set(field, value);
            } else if (FRAGMENTS.equals(field) && value instanceof JSONArray) {
                addFragments((JSONArray) value);
            }
        } else if (path.size() == 4 && FRAGMENTS.equals(field) && CONTENT.equals(path.get(3))
                && value instanceof String) {
            ReplyFragment fragment = fragmentAt(path.get(2));
            if (fragment != null && append) {
                send(fragment, fragment.append((String) value));
            } else if (fragment != null) {
                setContent(fragment, (String) value);
            }
        }
    }

    private void set(String field, Object value) {
        switch (field) {
            case "status":
                if (value instanceof String) {
                    this.status = (String) value;
                }
                break;
            case "quasi_status":
                if (value instanceof String) {
                    this.quasiStatus = (String) value;
                }
                break;
            case "usage_breakdown":
                if (value instanceof JSONObject) {
                    this.usageBreakdown = (JSONObject) value;
                }
                break;
            case FRAGMENTS:
                if (value instanceof JSONArray) {
                    replaceFragments((JSONArray) value);
                }
                break;
            default:
                break;
        }
    }

    private void addFragments(JSONArray values) {
        for (int index = 0; index < values.length(); index++) {
            JSONObject value = fragmentObject(values, index);
            ReplyFragment fragment = new ReplyFragment(idOf(value, this.fragments.size() + 1), typeOf(value));
            this.fragments.add(fragment);
            fill(fragment, value);
        }
    }

    private void replaceFragments(JSONArray values) {
        List<ReplyFragment> previous = this.fragments;
        this.fragments = new ArrayList<>();
        for (int index = 0; index < values.length(); index++) {
            JSONObject value = fragmentObject(values, index);
            this.fragments.add(sameOrNew(previous, idOf(value, index + 1), typeOf(value)));
        }
        if (dropsSentText(previous)) {
            this.sentTextReplaced = true;
            for (ReplyFragment fragment : this.fragments) {
                fragment.silence();
            }
        }
        for (int index = 0; index < values.length(); index++) {
            fill(this.fragments.get(index), fragmentObject(values, index));
        }
    }

    private boolean dropsSentText(List<ReplyFragment> previous) {
        for (ReplyFragment fragment : previous) {
            if (fragment.hasSentText() && !this.fragments.contains(fragment)) {
                return true;
            }
        }
        return false;
    }

    private void fill(ReplyFragment fragment, JSONObject value) {
        this.templateSeen |= fragment.isTemplate();
        setContent(fragment, JsonText.stringOrEmpty(value, CONTENT));
    }

    private void setContent(ReplyFragment fragment, String content) {
        if (fragment.canBecome(content)) {
            send(fragment, fragment.extendTo(content));
        } else {
            fragment.silence();
            this.sentTextReplaced = true;
        }
    }

    private void send(ReplyFragment fragment, String delta) {
        if (delta.isEmpty()) {
            return;
        }
        if (fragment.isAnswer()) {
            this.answered = true;
            this.sink.text(delta);
        } else {
            this.sink.reasoning(delta);
        }
    }

    private ReplyFragment fragmentAt(String segment) {
        int index;
        try {
            index = Integer.parseInt(segment);
        } catch (NumberFormatException ex) {
            return null;
        }
        int position = (index < 0) ? this.fragments.size() + index : index;
        return (position >= 0 && position < this.fragments.size()) ? this.fragments.get(position) : null;
    }

    private static ReplyFragment sameOrNew(List<ReplyFragment> fragments, int id, String type) {
        for (ReplyFragment fragment : fragments) {
            if (fragment.isSameAs(id, type)) {
                return fragment;
            }
        }
        return new ReplyFragment(id, type);
    }

    private static int idOf(JSONObject fragment, int fallback) {
        return fragment.optInt("id", fallback);
    }

    private static String typeOf(JSONObject fragment) {
        return JsonText.stringOrEmpty(fragment, "type");
    }

    private static JSONObject fragmentObject(JSONArray values, int index) {
        JSONObject value = values.optJSONObject(index);
        return (value != null) ? value : new JSONObject();
    }

    private static List<String> segments(String path) {
        List<String> segments = new ArrayList<>();
        for (String segment : path.split("/")) {
            if (!segment.isEmpty()) {
                segments.add(segment);
            }
        }
        return segments;
    }

}
