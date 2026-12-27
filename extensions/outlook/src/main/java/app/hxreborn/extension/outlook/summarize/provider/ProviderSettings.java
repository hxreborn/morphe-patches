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
package app.hxreborn.extension.outlook.summarize.provider;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.UnrecoverableKeyException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyPermanentlyInvalidatedException;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.outlook.settings.PatchSettings;
import app.hxreborn.extension.outlook.summarize.message.PlainText;

public final class ProviderSettings {

    public static final int MAX_CUSTOM_INSTRUCTIONS_CHARS = 1000;

    public static final int MAX_SYSTEM_PROMPT_CHARS = 4000;

    public static final int MAX_QUICK_PROMPTS = 10;

    static final String PREFERENCES_NAME = "hx_outlook_ai_provider";

    private static final String BASE_URL_KEY = "base_url";

    private static final String MODEL_KEY = "model";

    private static final String LEGACY_API_KEY_KEY = "api_key_encrypted";

    private static final String API_KEY_SLOT_PREFIX = "api_key_origin_";

    private static final String MODEL_SLOT_PREFIX = "model_origin_";

    private static final String KEY_TAIL_SLOT_PREFIX = "api_key_tail_origin_";

    private static final int KEY_TAIL_CHARS = 4;

    private static final int MIN_KEY_CHARS_FOR_TAIL = 12;

    private static final String SLOT_DIGEST = "SHA-256";

    private static final String HEX_DIGITS = "0123456789abcdef";

    private static final int NIBBLE_BITS = 4;

    private static final int NIBBLE_MASK = 0xF;

    private static final String CUSTOM_INSTRUCTIONS_KEY = "custom_instructions";

    private static final String SYSTEM_PROMPT_KEY = "system_prompt";

    private static final String QUICK_PROMPTS_KEY = "quick_prompts";

    private static final Set<String> USER_WRITTEN_KEYS = Set.of(CUSTOM_INSTRUCTIONS_KEY, SYSTEM_PROMPT_KEY,
            QUICK_PROMPTS_KEY);

    private static final String LABEL_FIELD = "label";

    private static final String TEXT_FIELD = "text";

    private static final String BEARER_PREFIX = "bearer ";

    private static final char FIRST_PRINTABLE = 0x20;

    private static final char LAST_PRINTABLE = 0x7E;

    private static final int MAX_CACHED_ORIGINS = 16;

    private static final Object STORE_LOCK = new Object();

    private static final Map<String, String> SLOT_SUFFIXES = new HashMap<>();

    private final SharedPreferences preferences;

    private final KeyCipher cipher;

    public ProviderSettings(Context context) {
        this(context.getApplicationContext().getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE),
                new KeystoreKeyCipher());
    }

    ProviderSettings(SharedPreferences preferences, KeyCipher cipher) {
        this.preferences = preferences;
        this.cipher = cipher;
    }

    public String baseUrl() {
        return read(BASE_URL_KEY);
    }

    public String model() {
        synchronized (STORE_LOCK) {
            return modelFor(baseUrl());
        }
    }

    public boolean hasApiKey() {
        return !storedKey(baseUrl()).isEmpty();
    }

    public String keyTail() {
        String slot = slot(KEY_TAIL_SLOT_PREFIX, baseUrl());
        return (slot != null && hasApiKey()) ? read(slot) : "";
    }

    public KeyState checkSavedKey() {
        String baseUrl;
        String stored;
        synchronized (STORE_LOCK) {
            baseUrl = baseUrl();
            stored = storedKey(baseUrl);
        }
        if (stored.isEmpty()) {
            return KeyState.NONE;
        }
        String key = decrypt(stored);
        if (key == null) {
            return KeyState.UNREADABLE;
        }
        String tail = tailOf(key);
        synchronized (STORE_LOCK) {
            String slot = slot(KEY_TAIL_SLOT_PREFIX, baseUrl);
            if (slot != null && !tail.isEmpty() && stored.equals(storedKey(baseUrl)) && read(slot).isEmpty()
                    && !this.preferences.edit().putString(slot, tail).commit()) {
                Log.w(PatchSettings.LOG_TAG, "API key ending could not be stored");
            }
        }
        return KeyState.SAVED;
    }

    public String customInstructions() {
        return read(CUSTOM_INSTRUCTIONS_KEY);
    }

    public String systemPrompt() {
        return read(SYSTEM_PROMPT_KEY);
    }

    public ProviderConfig readConfig() {
        String baseUrl;
        String model;
        String stored;
        synchronized (STORE_LOCK) {
            baseUrl = baseUrl();
            model = modelFor(baseUrl);
            stored = storedKey(baseUrl);
        }
        if (stored.isEmpty()) {
            return new ProviderConfig(baseUrl, model, "", KeyState.NONE, customInstructions());
        }
        String key = decrypt(stored);
        return new ProviderConfig(baseUrl, model, key, (key != null) ? KeyState.SAVED : KeyState.UNREADABLE,
                customInstructions());
    }

    public BaseUrlSaveResult setBaseUrl(String baseUrl) {
        String previousOrigin;
        String normalized = ProviderEndpoint.normalize(baseUrl);
        synchronized (STORE_LOCK) {
            migrateLegacyKey();
            migrateLegacyModel();
            previousOrigin = ProviderEndpoint.origin(baseUrl());
            if (!commitOrRestore(this.preferences.edit().putString(BASE_URL_KEY, normalized), BASE_URL_KEY)) {
                Log.w(PatchSettings.LOG_TAG, "Provider base URL could not be saved");
                return BaseUrlSaveResult.STORAGE_FAILED;
            }
        }
        String origin = ProviderEndpoint.origin(normalized);
        if (origin == null) {
            return BaseUrlSaveResult.SAVED_WITHOUT_ADDRESS;
        }
        if (origin.equals(previousOrigin)) {
            return BaseUrlSaveResult.SAVED_SAME_ADDRESS;
        }
        KeyState state = keyState(normalized);
        if (state == KeyState.SAVED) {
            return BaseUrlSaveResult.SAVED_WITH_KEY;
        }
        return (state == KeyState.UNREADABLE) ? BaseUrlSaveResult.SAVED_KEY_UNREADABLE
                : BaseUrlSaveResult.SAVED_WITHOUT_KEY;
    }

    public boolean setCustomInstructions(String instructions) {
        String trimmed = (instructions != null) ? instructions.trim() : "";
        if (trimmed.length() > MAX_CUSTOM_INSTRUCTIONS_CHARS) {
            trimmed = PlainText.prefix(trimmed, MAX_CUSTOM_INSTRUCTIONS_CHARS).trim();
        }
        if (!commitOrRestore(this.preferences.edit().putString(CUSTOM_INSTRUCTIONS_KEY, trimmed),
                CUSTOM_INSTRUCTIONS_KEY)) {
            Log.w(PatchSettings.LOG_TAG, "Custom instructions could not be saved");
            return false;
        }
        return true;
    }

    public boolean setSystemPrompt(String prompt) {
        String trimmed = (prompt != null) ? prompt.trim() : "";
        if (trimmed.length() > MAX_SYSTEM_PROMPT_CHARS) {
            trimmed = PlainText.prefix(trimmed, MAX_SYSTEM_PROMPT_CHARS).trim();
        }
        SharedPreferences.Editor editor = this.preferences.edit();
        if (trimmed.isEmpty()) {
            editor.remove(SYSTEM_PROMPT_KEY);
        } else {
            editor.putString(SYSTEM_PROMPT_KEY, trimmed);
        }
        if (!commitOrRestore(editor, SYSTEM_PROMPT_KEY)) {
            Log.w(PatchSettings.LOG_TAG, "System prompt could not be saved");
            return false;
        }
        return true;
    }

    public List<QuickPrompt> quickPrompts() {
        String stored;
        try {
            stored = read(QUICK_PROMPTS_KEY);
        } catch (ClassCastException ex) {
            Log.w(PatchSettings.LOG_TAG, "Quick prompts have an unexpected type");
            return Collections.emptyList();
        }
        if (stored.isEmpty()) {
            return Collections.emptyList();
        }
        JSONArray array;
        try {
            array = new JSONArray(stored);
        } catch (JSONException ex) {
            Log.w(PatchSettings.LOG_TAG, "Quick prompts are not valid JSON");
            return Collections.emptyList();
        }
        List<QuickPrompt> prompts = new ArrayList<>();
        for (int index = 0; index < array.length() && prompts.size() < MAX_QUICK_PROMPTS; index++) {
            JSONObject json = array.optJSONObject(index);
            QuickPrompt prompt = (json != null)
                    ? QuickPrompt.of(json.optString(LABEL_FIELD), json.optString(TEXT_FIELD)) : null;
            if (prompt != null) {
                prompts.add(prompt);
            }
        }
        return Collections.unmodifiableList(prompts);
    }

    public boolean setQuickPrompts(List<QuickPrompt> prompts) {
        JSONArray array = new JSONArray();
        try {
            for (QuickPrompt prompt : prompts) {
                if (array.length() >= MAX_QUICK_PROMPTS) {
                    break;
                }
                array.put(new JSONObject().put(LABEL_FIELD, prompt.label()).put(TEXT_FIELD, prompt.text()));
            }
        } catch (JSONException ex) {
            Log.w(PatchSettings.LOG_TAG, "Quick prompts could not be written");
            return false;
        }
        SharedPreferences.Editor editor = this.preferences.edit();
        if (array.length() == 0) {
            editor.remove(QUICK_PROMPTS_KEY);
        } else {
            editor.putString(QUICK_PROMPTS_KEY, array.toString());
        }
        if (!commitOrRestore(editor, QUICK_PROMPTS_KEY)) {
            Log.w(PatchSettings.LOG_TAG, "Quick prompts could not be saved");
            return false;
        }
        return true;
    }

    public boolean setModel(String model) {
        synchronized (STORE_LOCK) {
            migrateLegacyModel();
            String slot = slot(MODEL_SLOT_PREFIX, baseUrl());
            String key = (slot != null) ? slot : MODEL_KEY;
            if (!commitOrRestore(this.preferences.edit().putString(key, (model != null) ? model.trim() : ""), key)) {
                Log.w(PatchSettings.LOG_TAG, "Model could not be saved");
                return false;
            }
            return true;
        }
    }

    public ApiKeySaveResult setApiKey(String apiKey, String editedBaseUrl) {
        synchronized (STORE_LOCK) {
            migrateLegacyKey();
            if (!sameOrigin(editedBaseUrl, baseUrl())) {
                Log.w(PatchSettings.LOG_TAG, "API key was not saved because the base URL changed while editing");
                return ApiKeySaveResult.STORAGE_FAILED;
            }
            return storeKey(cleanKey(apiKey), keySlot(baseUrl()), slot(KEY_TAIL_SLOT_PREFIX, baseUrl()));
        }
    }

    private ApiKeySaveResult storeKey(String cleaned, String slot, String tailSlot) {
        if (cleaned.isEmpty()) {
            if (slot != null
                    && !commitOrRestore(this.preferences.edit().remove(slot).remove(tailSlot), slot, tailSlot)) {
                Log.w(PatchSettings.LOG_TAG, "API key could not be removed");
                return ApiKeySaveResult.STORAGE_FAILED;
            }
            return ApiKeySaveResult.CLEARED;
        }
        if (slot == null) {
            return ApiKeySaveResult.NO_BASE_URL;
        }
        if (!isPrintableAscii(cleaned)) {
            return ApiKeySaveResult.INVALID_CHARACTERS;
        }
        String encrypted = encryptOrRecover(cleaned);
        if (encrypted == null || !commitOrRestore(
                this.preferences.edit().putString(slot, encrypted).putString(tailSlot, tailOf(cleaned)), slot,
                tailSlot)) {
            Log.w(PatchSettings.LOG_TAG, "API key could not be stored");
            return ApiKeySaveResult.STORAGE_FAILED;
        }
        return ApiKeySaveResult.SAVED;
    }

    public void resetToDefaults() {
        synchronized (STORE_LOCK) {
            migrateLegacyKey();
            SharedPreferences.Editor editor = this.preferences.edit();
            for (String key : this.preferences.getAll().keySet()) {
                if (!isKeptOnReset(key)) {
                    editor.remove(key);
                }
            }
            if (!editor.commit()) {
                Log.w(PatchSettings.LOG_TAG, "Provider settings could not be reset");
            }
        }
    }

    private static boolean isKeptOnReset(String key) {
        return USER_WRITTEN_KEYS.contains(key) || key.startsWith(API_KEY_SLOT_PREFIX)
                || key.startsWith(KEY_TAIL_SLOT_PREFIX);
    }

    static String keySlot(String baseUrl) {
        return slot(API_KEY_SLOT_PREFIX, baseUrl);
    }

    private static String slot(String prefix, String baseUrl) {
        String origin = ProviderEndpoint.origin(baseUrl);
        if (origin == null) {
            return null;
        }
        String suffix = slotSuffix(origin);
        return (suffix != null) ? prefix + suffix : null;
    }

    private static String slotSuffix(String origin) {
        synchronized (SLOT_SUFFIXES) {
            String cached = SLOT_SUFFIXES.get(origin);
            if (cached != null) {
                return cached;
            }
            try {
                byte[] digest = MessageDigest.getInstance(SLOT_DIGEST).digest(origin.getBytes(StandardCharsets.UTF_8));
                StringBuilder name = new StringBuilder();
                for (byte value : digest) {
                    name.append(HEX_DIGITS.charAt((value >> NIBBLE_BITS) & NIBBLE_MASK))
                        .append(HEX_DIGITS.charAt(value & NIBBLE_MASK));
                }
                if (SLOT_SUFFIXES.size() >= MAX_CACHED_ORIGINS) {
                    SLOT_SUFFIXES.clear();
                }
                String suffix = name.toString();
                SLOT_SUFFIXES.put(origin, suffix);
                return suffix;
            } catch (NoSuchAlgorithmException ex) {
                Log.w(PatchSettings.LOG_TAG, "Provider address slot name could not be derived");
                return null;
            }
        }
    }

    private KeyState keyState(String baseUrl) {
        String stored = storedKey(baseUrl);
        if (stored.isEmpty()) {
            return KeyState.NONE;
        }
        return (decrypt(stored) != null) ? KeyState.SAVED : KeyState.UNREADABLE;
    }

    private static String tailOf(String key) {
        return (key.length() >= MIN_KEY_CHARS_FOR_TAIL) ? key.substring(key.length() - KEY_TAIL_CHARS) : "";
    }

    private String storedKey(String baseUrl) {
        migrateLegacyKey();
        String slot = keySlot(baseUrl);
        return (slot != null) ? read(slot) : "";
    }

    private void migrateLegacyKey() {
        synchronized (STORE_LOCK) {
            if (!this.preferences.contains(LEGACY_API_KEY_KEY)) {
                return;
            }
            String legacy = read(LEGACY_API_KEY_KEY);
            SharedPreferences.Editor editor = this.preferences.edit().remove(LEGACY_API_KEY_KEY);
            String slot = keySlot(baseUrl());
            if (slot != null && !legacy.isEmpty() && read(slot).isEmpty()) {
                editor.putString(slot, legacy);
            }
            if (!editor.commit()) {
                Log.w(PatchSettings.LOG_TAG, "Stored API key could not be moved to its address");
            }
        }
    }

    private String modelFor(String baseUrl) {
        migrateLegacyModel();
        String slot = slot(MODEL_SLOT_PREFIX, baseUrl);
        return read((slot != null) ? slot : MODEL_KEY);
    }

    private void migrateLegacyModel() {
        synchronized (STORE_LOCK) {
            String slot = slot(MODEL_SLOT_PREFIX, baseUrl());
            if (slot == null || !this.preferences.contains(MODEL_KEY)) {
                return;
            }
            String legacy = read(MODEL_KEY);
            SharedPreferences.Editor editor = this.preferences.edit().remove(MODEL_KEY);
            if (!legacy.isEmpty() && read(slot).isEmpty()) {
                editor.putString(slot, legacy);
            }
            if (!editor.commit()) {
                Log.w(PatchSettings.LOG_TAG, "Stored model could not be moved to its address");
            }
        }
    }

    private static boolean sameOrigin(String first, String second) {
        return Objects.equals(ProviderEndpoint.origin(first), ProviderEndpoint.origin(second));
    }

    private boolean hasReadableKey() {
        for (Map.Entry<String, ?> entry : this.preferences.getAll().entrySet()) {
            Object value = entry.getValue();
            if (entry.getKey().startsWith(API_KEY_SLOT_PREFIX) && value instanceof String
                    && decrypt((String) value) != null) {
                return true;
            }
        }
        return false;
    }

    private String decrypt(String stored) {
        try {
            return this.cipher.decrypt(stored);
        } catch (GeneralSecurityException ex) {
            Log.w(PatchSettings.LOG_TAG, "Stored API key could not be decrypted");
            return null;
        }
    }

    private String encryptOrRecover(String plainText) {
        try {
            return this.cipher.encrypt(plainText);
        } catch (KeyPermanentlyInvalidatedException | UnrecoverableKeyException ex) {
            Log.w(PatchSettings.LOG_TAG, "API key alias is permanently unusable");
            if (hasReadableKey() || !resetCipher()) {
                return null;
            }
            return encrypt(plainText);
        } catch (GeneralSecurityException ex) {
            Log.w(PatchSettings.LOG_TAG, "API key could not be encrypted");
            return null;
        }
    }

    private String encrypt(String plainText) {
        try {
            return this.cipher.encrypt(plainText);
        } catch (GeneralSecurityException ex) {
            Log.w(PatchSettings.LOG_TAG, "API key could not be encrypted");
            return null;
        }
    }

    private boolean resetCipher() {
        try {
            this.cipher.reset();
            return true;
        } catch (GeneralSecurityException ex) {
            Log.w(PatchSettings.LOG_TAG, "Unusable API key alias could not be deleted");
            return false;
        }
    }

    private boolean commitOrRestore(SharedPreferences.Editor editor, String... keys) {
        Map<String, ?> before = this.preferences.getAll();
        if (editor.commit()) {
            return true;
        }
        SharedPreferences.Editor restore = this.preferences.edit();
        for (String key : keys) {
            Object value = before.get(key);
            if (value instanceof String) {
                restore.putString(key, (String) value);
            } else {
                restore.remove(key);
            }
        }
        restore.apply();
        return false;
    }

    private String read(String key) {
        String value = this.preferences.getString(key, "");
        return (value != null) ? value.trim() : "";
    }

    private static String cleanKey(String apiKey) {
        String trimmed = (apiKey != null) ? apiKey.trim() : "";
        if (trimmed.toLowerCase(Locale.ROOT).startsWith(BEARER_PREFIX)) {
            return trimmed.substring(BEARER_PREFIX.length()).trim();
        }
        return trimmed;
    }

    public static boolean isPrintableAscii(String text) {
        for (int index = 0; index < text.length(); index++) {
            char current = text.charAt(index);
            if (current < FIRST_PRINTABLE || current > LAST_PRINTABLE) {
                return false;
            }
        }
        return true;
    }

}
