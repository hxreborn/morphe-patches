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
package app.hxreborn.extension.outlook.summarize.chat;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.outlook.settings.PatchSettings;
import app.hxreborn.extension.outlook.summarize.message.EmailText;
import app.hxreborn.extension.outlook.summarize.message.ThreadRead;

public final class SavedSummaries {

    static final int MAX_ENTRIES = 50;

    static final String PREFERENCES_NAME = "hx_outlook_ai_saved_summaries";

    private static final String ENTRIES_KEY = "entries";

    private static final String KEY_FIELD = "key";

    private static final String TIME_FIELD = "time";

    private static final String TURNS_FIELD = "turns";

    private static final String MESSAGE_SCOPE = "message:";

    private static final String TEXT_SCOPE = "text:";

    private static final String THREAD_SCOPE = "thread:";

    private static final String DIGEST = "SHA-256";

    private static final Object STORE_LOCK = new Object();

    private final SharedPreferences preferences;

    SavedSummaries(SharedPreferences preferences) {
        this.preferences = preferences;
    }

    public static SavedSummaries forContext(Context context) {
        return new SavedSummaries(
                context.getApplicationContext().getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE));
    }

    public static String keyFor(EmailText email) {
        if (!email.messageId().isEmpty()) {
            return MESSAGE_SCOPE + digest(email.messageId());
        }
        return TEXT_SCOPE + digest(email.sender() + "\n" + email.subject() + "\n" + email.body());
    }

    public static String keyFor(ThreadRead thread) {
        StringBuilder identity = new StringBuilder(thread.threadId());
        for (EmailText email : thread.emails()) {
            identity.append('\n').append(keyFor(email));
        }
        return THREAD_SCOPE + digest(identity.toString());
    }

    static String digest(String text) {
        try {
            byte[] hash = MessageDigest.getInstance(DIGEST).digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte value : hash) {
                hex.append(String.format(Locale.ROOT, "%02x", value & 0xff));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            Log.w(PatchSettings.LOG_TAG, "Saved summary key could not be hashed");
            return Integer.toHexString(text.hashCode());
        }
    }

    public List<SavedTurn> find(String key) {
        JSONArray stored;
        synchronized (STORE_LOCK) {
            stored = readArray();
        }
        for (int index = 0; index < stored.length(); index++) {
            JSONObject entry = stored.optJSONObject(index);
            if (entry != null && key.equals(entry.optString(KEY_FIELD))) {
                return turnsOf(entry);
            }
        }
        return Collections.emptyList();
    }

    public void save(String key, List<SavedTurn> turns) {
        if (turns.isEmpty()) {
            return;
        }
        synchronized (STORE_LOCK) {
            try {
                JSONArray savedTurns = new JSONArray();
                for (SavedTurn turn : turns) {
                    savedTurns.put(turn.toJson());
                }
                JSONObject entry = new JSONObject().put(KEY_FIELD, key)
                    .put(TIME_FIELD, System.currentTimeMillis())
                    .put(TURNS_FIELD, savedTurns);
                JSONArray stored = readArray();
                JSONArray updated = new JSONArray().put(entry);
                for (int index = 0; index < stored.length() && updated.length() < MAX_ENTRIES; index++) {
                    JSONObject older = stored.optJSONObject(index);
                    if (older != null && !key.equals(older.optString(KEY_FIELD))) {
                        updated.put(older);
                    }
                }
                this.preferences.edit().putString(ENTRIES_KEY, updated.toString()).apply();
            } catch (JSONException ex) {
                Log.w(PatchSettings.LOG_TAG, "Saved summary could not be written");
            }
        }
    }

    public int size() {
        synchronized (STORE_LOCK) {
            return readArray().length();
        }
    }

    public boolean clear() {
        synchronized (STORE_LOCK) {
            if (!this.preferences.edit().remove(ENTRIES_KEY).commit()) {
                Log.w(PatchSettings.LOG_TAG, "Saved summaries could not be cleared");
                return false;
            }
            return true;
        }
    }

    private static List<SavedTurn> turnsOf(JSONObject entry) {
        JSONArray stored = entry.optJSONArray(TURNS_FIELD);
        if (stored == null) {
            return Collections.emptyList();
        }
        List<SavedTurn> turns = new ArrayList<>();
        for (int index = 0; index < stored.length(); index++) {
            JSONObject json = stored.optJSONObject(index);
            SavedTurn turn = (json != null) ? SavedTurn.fromJson(json) : null;
            if (turn == null || (index == 0) != (turn.question() == null)) {
                return Collections.emptyList();
            }
            turns.add(turn);
        }
        return Collections.unmodifiableList(turns);
    }

    private JSONArray readArray() {
        String stored;
        try {
            stored = this.preferences.getString(ENTRIES_KEY, "");
        } catch (ClassCastException ex) {
            Log.w(PatchSettings.LOG_TAG, "Saved summaries have an unexpected type");
            return new JSONArray();
        }
        if (stored == null || stored.isEmpty()) {
            return new JSONArray();
        }
        try {
            return new JSONArray(stored);
        } catch (JSONException ex) {
            Log.w(PatchSettings.LOG_TAG, "Saved summaries are not valid JSON");
            return new JSONArray();
        }
    }

}
