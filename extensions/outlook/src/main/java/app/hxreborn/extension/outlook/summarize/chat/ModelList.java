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
package app.hxreborn.extension.outlook.summarize.chat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONObject;

public final class ModelList {

    public static final int MAX_MODELS = 500;

    private static final String ID_FIELD = "id";

    private static final String NAME_FIELD = "name";

    private static final String HAS_MORE_FIELD = "has_more";

    private static final String PRICING_FIELD = "pricing";

    private static final String PROMPT_PRICE_FIELD = "prompt";

    private static final String COMPLETION_PRICE_FIELD = "completion";

    private static final String SUPPORTED_PARAMETERS_FIELD = "supported_parameters";

    private static final String REASONING_PARAMETER = "reasoning";

    private static final String ARCHITECTURE_FIELD = "architecture";

    private static final String OUTPUT_MODALITIES_FIELD = "output_modalities";

    private static final String MODALITY_FIELD = "modality";

    private static final String MODALITY_ARROW = "->";

    private static final String MODALITY_SEPARATOR = "\\+";

    private static final String TEXT_MODALITY = "text";

    private static final String TYPE_FIELD = "type";

    private static final String ENDPOINT_TYPE_SEPARATOR = "/";

    private static final String CHAT_COMPLETIONS_TYPE = "openai/chat-completions";

    // AI API (aiapi.network) lists these beside its "text" models
    private static final Set<String> OTHER_MODEL_TYPES = new HashSet<>(
            Arrays.asList("image", "video", "audio", "embeddings"));

    final List<String> ids;

    final ChatReply failure;

    private final boolean complete;

    private final Map<String, String> names;

    private final Set<String> free;

    private final Set<String> thinking;

    private ModelList(List<String> ids, Map<String, String> names, Set<String> free, Set<String> thinking,
            ChatReply failure, boolean complete) {
        this.ids = ids;
        this.complete = complete;
        this.names = names;
        this.free = free;
        this.thinking = thinking;
        this.failure = failure;
    }

    static ModelList of(Collection<String> found) {
        List<String> kept = capped(found);
        return new ModelList(kept, Collections.<String, String>emptyMap(), Collections.<String>emptySet(),
                Collections.<String>emptySet(), null, fitsCap(found));
    }

    static ModelList failure(ChatReply failure) {
        return new ModelList(Collections.<String>emptyList(), Collections.<String, String>emptyMap(),
                Collections.<String>emptySet(), Collections.<String>emptySet(), failure, true);
    }

    static ModelList parse(Object root) {
        if (root instanceof JSONArray) {
            return fromEntries((JSONArray) root, ID_FIELD, false, true);
        }
        if (!(root instanceof JSONObject)) {
            return null;
        }
        JSONObject object = (JSONObject) root;
        JSONArray data = object.optJSONArray("data");
        boolean complete = !object.optBoolean(HAS_MORE_FIELD);
        if (data != null) {
            return fromEntries(data, ID_FIELD, true, complete);
        }
        JSONArray models = object.optJSONArray("models");
        return (models != null) ? fromEntries(models, NAME_FIELD, false, complete) : null;
    }

    public boolean isSuccess() {
        return this.failure == null;
    }

    public String displayName(String id) {
        String name = this.names.get(id);
        return (name != null) ? name : "";
    }

    public boolean isFree(String id) {
        return this.free.contains(id);
    }

    public boolean supportsThinking(String id) {
        return this.thinking.contains(id);
    }

    private static ModelList fromEntries(JSONArray array, String idField, boolean readsDetails, boolean complete) {
        List<String> ids = new ArrayList<>();
        Map<String, String> names = new HashMap<>();
        Set<String> free = new HashSet<>();
        Set<String> thinking = new HashSet<>();
        for (int index = 0; index < array.length(); index++) {
            Object item = array.opt(index);
            if (!(item instanceof JSONObject)) {
                addId(ids, ChatClient.stringValue(item).trim());
                continue;
            }
            JSONObject entry = (JSONObject) item;
            String id = ChatClient.stringValue(entry.opt(idField)).trim();
            if (id.isEmpty()) {
                id = ChatClient.stringValue(entry.opt(ID_FIELD)).trim();
            }
            if (id.isEmpty() || (readsDetails && (!outputsOnlyText(entry) || !servesChatCompletions(entry)))) {
                continue;
            }
            addId(ids, id);
            if (!readsDetails) {
                continue;
            }
            String name = ChatClient.stringValue(entry.opt(NAME_FIELD)).trim();
            if (!name.isEmpty() && !name.equals(id)) {
                names.put(id, name);
            }
            if (isFree(entry.optJSONObject(PRICING_FIELD))) {
                free.add(id);
            }
            if (lists(entry.optJSONArray(SUPPORTED_PARAMETERS_FIELD), REASONING_PARAMETER)) {
                thinking.add(id);
            }
        }
        List<String> kept = capped(ids);
        return new ModelList(kept, names, free, thinking, null, complete && fitsCap(ids));
    }

    // AI/ML API lists one entry per model and endpoint, for example openai/image-generations
    private static boolean servesChatCompletions(JSONObject entry) {
        String type = entry.optString(TYPE_FIELD, "");
        if (!type.contains(ENDPOINT_TYPE_SEPARATOR)) {
            return !OTHER_MODEL_TYPES.contains(type);
        }
        return CHAT_COMPLETIONS_TYPE.equals(type);
    }

    private static boolean outputsOnlyText(JSONObject entry) {
        JSONObject architecture = entry.optJSONObject(ARCHITECTURE_FIELD);
        JSONObject described = (architecture != null) ? architecture : entry;
        JSONArray outputs = described.optJSONArray(OUTPUT_MODALITIES_FIELD);
        if (outputs != null) {
            for (int index = 0; index < outputs.length(); index++) {
                if (!TEXT_MODALITY.equals(outputs.opt(index))) {
                    return false;
                }
            }
            return true;
        }
        String modality = described.optString(MODALITY_FIELD, "");
        int arrow = modality.indexOf(MODALITY_ARROW);
        if (arrow < 0) {
            return true;
        }
        for (String output : modality.substring(arrow + MODALITY_ARROW.length()).split(MODALITY_SEPARATOR)) {
            if (!TEXT_MODALITY.equals(output.trim())) {
                return false;
            }
        }
        return true;
    }

    private static void addId(List<String> ids, String id) {
        if (!id.isEmpty()) {
            ids.add(id);
        }
    }

    private static boolean isFree(JSONObject pricing) {
        return pricing != null && isZero(pricing.opt(PROMPT_PRICE_FIELD))
                && isZero(pricing.opt(COMPLETION_PRICE_FIELD));
    }

    private static boolean isZero(Object price) {
        if (price instanceof Number) {
            return ((Number) price).doubleValue() == 0d;
        }
        if (!(price instanceof String)) {
            return false;
        }
        try {
            return Double.parseDouble(((String) price).trim()) == 0d;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    private static boolean lists(JSONArray values, String wanted) {
        if (values == null) {
            return false;
        }
        for (int index = 0; index < values.length(); index++) {
            if (wanted.equals(values.opt(index))) {
                return true;
            }
        }
        return false;
    }

    private static boolean fitsCap(Collection<String> found) {
        return new HashSet<>(found).size() <= MAX_MODELS;
    }

    private static List<String> capped(Collection<String> found) {
        List<String> unique = new ArrayList<>(new LinkedHashSet<>(found));
        List<String> kept = (unique.size() > MAX_MODELS) ? new ArrayList<>(unique.subList(0, MAX_MODELS)) : unique;
        return Collections.unmodifiableList(kept);
    }

    public List<String> ids() {
        return this.ids;
    }

    public boolean isComplete() {
        return this.complete;
    }

    public ChatReply failure() {
        return this.failure;
    }

}
