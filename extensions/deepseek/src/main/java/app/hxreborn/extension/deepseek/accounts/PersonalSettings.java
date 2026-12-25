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
package app.hxreborn.extension.deepseek.accounts;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;

final class PersonalSettings {

    private static final String ARCHIVE_PREFIX = "hx_deepseek_account_";

    private static final String PROMPT_HISTORY_PREFIX = "key_prompt_template_click_history_";

    private static final List<String> SETTINGS = Collections
        .unmodifiableList(Arrays.asList(PatchSettings.CUSTOM_INSTRUCTIONS, PatchSettings.CUSTOM_GREETING,
                PatchSettings.KEYWORD_RAIN, PatchSettings.CHAT_WALLPAPER_PICTURE,
                PatchSettings.CHAT_WALLPAPER_VISIBILITY, PatchSettings.CHAT_WALLPAPER_FIT,
                PatchSettings.ASSISTANT_AVATAR_MODE, PatchSettings.ASSISTANT_AVATAR_FILE));

    private static final List<String> PROMPT_HISTORY = Collections
        .unmodifiableList(Arrays.asList(PROMPT_HISTORY_PREFIX + "default:image", PROMPT_HISTORY_PREFIX + "default:file",
                PROMPT_HISTORY_PREFIX + "vision:image", PROMPT_HISTORY_PREFIX + "vision:file"));

    private final Context context;

    private final SharedPreferences hostStore;

    private final SharedPreferences live;

    PersonalSettings(Context context, SharedPreferences hostStore) {
        this.context = context;
        this.hostStore = hostStore;
        this.live = context.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    private boolean hasOwner() {
        return this.live.contains(PatchSettings.PERSONAL_SETTINGS_OWNER);
    }

    @SuppressLint("ApplySharedPref")
    boolean assignOwner(String accountId) {
        return hasOwner() || this.live.edit().putString(PatchSettings.PERSONAL_SETTINGS_OWNER, accountId).commit();
    }

    @SuppressLint("ApplySharedPref")
    boolean switchTo(String accountId) {
        String owner = this.live.getString(PatchSettings.PERSONAL_SETTINGS_OWNER, null);
        if (owner == null || owner.equals(accountId)) {
            return false;
        }
        Map<String, ?> archived = accountId.isEmpty() ? Collections.emptyMap() : archive(accountId).getAll();
        SharedPreferences.Editor editor = this.live.edit().putString(PatchSettings.PERSONAL_SETTINGS_OWNER, accountId);
        if (owner.isEmpty() && archived.isEmpty()) {
            save(editor);
            return false;
        }
        Map<String, Object> previous = liveValues();
        if (!owner.isEmpty()) {
            saveArchive(owner, previous);
        }
        for (String key : SETTINGS) {
            put(editor, key, archived.get(key));
        }
        Object folder = archived.isEmpty() ? UUID.randomUUID().toString()
                : archived.get(PatchSettings.PERSONAL_FILES_FOLDER);
        put(editor, PatchSettings.PERSONAL_FILES_FOLDER, folder);
        save(editor);
        restorePromptHistory(archived);
        for (String key : SETTINGS) {
            if (!Objects.equals(previous.get(key), archived.get(key))) {
                return true;
            }
        }
        return false;
    }

    boolean delete(String accountId) {
        if (accountId.equals(this.live.getString(PatchSettings.PERSONAL_SETTINGS_OWNER, null))) {
            return false;
        }
        SharedPreferences archive = archive(accountId);
        if (!archive.contains(PatchSettings.PERSONAL_SETTINGS_OWNER)) {
            return true;
        }
        if (!deleteFiles(archive.getString(PatchSettings.PERSONAL_FILES_FOLDER, ""))) {
            Log.w(PatchSettings.LOG_TAG, "The pictures of an account could not be deleted");
            return false;
        }
        return (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N)
                ? this.context.deleteSharedPreferences(ARCHIVE_PREFIX + accountId) : archive.edit().clear().commit();
    }

    private boolean deleteFiles(String folder) {
        File files = PatchSettings.personalFiles(this.context, folder);
        if (!folder.isEmpty()) {
            return deleteTree(files);
        }
        return deleteTree(new File(files, PatchSettings.WALLPAPER_FILE))
                && deleteTree(new File(files, PatchSettings.AVATAR_DIRECTORY));
    }

    private static boolean deleteTree(File file) {
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) {
                deleteTree(child);
            }
        }
        file.delete();
        return !file.exists();
    }

    private Map<String, Object> liveValues() {
        Map<String, Object> values = new HashMap<>();
        Map<String, ?> saved = this.live.getAll();
        for (String key : SETTINGS) {
            values.put(key, saved.get(key));
        }
        values.put(PatchSettings.PERSONAL_FILES_FOLDER, saved.get(PatchSettings.PERSONAL_FILES_FOLDER));
        for (String key : PROMPT_HISTORY) {
            values.put(key, this.hostStore.getString(key, null));
        }
        return values;
    }

    private void saveArchive(String accountId, Map<String, Object> values) {
        SharedPreferences.Editor editor = archive(accountId).edit()
            .putString(PatchSettings.PERSONAL_SETTINGS_OWNER, accountId);
        for (Map.Entry<String, Object> value : values.entrySet()) {
            put(editor, value.getKey(), value.getValue());
        }
        save(editor);
    }

    private SharedPreferences archive(String accountId) {
        return this.context.getSharedPreferences(ARCHIVE_PREFIX + accountId, Context.MODE_PRIVATE);
    }

    private void restorePromptHistory(Map<String, ?> archived) {
        SharedPreferences.Editor editor = this.hostStore.edit();
        for (String key : PROMPT_HISTORY) {
            put(editor, key, archived.get(key));
        }
        editor.commit();
    }

    private static void put(SharedPreferences.Editor editor, String key, Object value) {
        if (value instanceof Integer) {
            editor.putInt(key, (Integer) value);
        } else if (value instanceof String) {
            editor.putString(key, (String) value);
        } else {
            editor.remove(key);
        }
    }

    private static void save(SharedPreferences.Editor editor) {
        if (!editor.commit()) {
            Log.w(PatchSettings.LOG_TAG, "The personal settings of an account could not be saved");
        }
    }

}
