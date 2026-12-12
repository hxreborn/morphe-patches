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
package app.hxreborn.extension.localsend;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import app.hxreborn.extension.localsend.settings.AppliedPatches;

public final class PatchSettings {

    public static final String LOG_TAG = "hxLocalSend";

    public static final String PREFERENCES_NAME = "hx_localsend_patches";

    public static final String RECEIVE_IN_BACKGROUND = "receive_in_background";

    public static final String SESSION_MINUTES = "session_minutes";

    public static final String RECEIVED_NOTIFICATION = "received_notification";

    public static final String SEND_SELECTION_ENTRY = "send_selection_entry";

    public static final String SEND_CLIPBOARD_SHORTCUT = "send_clipboard_shortcut";

    public static final String KEEP_OPEN_FILE_PROMPT = "keep_open_file_prompt";

    public static final int DEFAULT_SESSION_MINUTES = 10;

    private static final String OPEN_FILE_AUTO_CLOSE_FILE = "hx_localsend_open_file_auto_close";

    private static final List<Integer> SESSION_MINUTES_CHOICES = Collections
        .unmodifiableList(Arrays.asList(5, DEFAULT_SESSION_MINUTES, 30, 60));

    private PatchSettings() {
    }

    public static List<Integer> sessionMinutesChoices() {
        return SESSION_MINUTES_CHOICES;
    }

    public static boolean receiveInBackground(Context context) {
        return AppliedPatches.receiveInBackground() && isEnabled(context, RECEIVE_IN_BACKGROUND);
    }

    public static int sessionMinutes(Context context) {
        int minutes = preferences(context).getInt(SESSION_MINUTES, DEFAULT_SESSION_MINUTES);
        return SESSION_MINUTES_CHOICES.contains(minutes) ? minutes : DEFAULT_SESSION_MINUTES;
    }

    public static boolean receivedNotification(Context context) {
        return AppliedPatches.receivedFilesNotification() && isEnabled(context, RECEIVED_NOTIFICATION);
    }

    public static boolean sendSelectionEntry(Context context) {
        return AppliedPatches.sendTextAndClipboard() && isEnabled(context, SEND_SELECTION_ENTRY);
    }

    public static boolean sendClipboardShortcut(Context context) {
        return AppliedPatches.sendTextAndClipboard() && isEnabled(context, SEND_CLIPBOARD_SHORTCUT);
    }

    public static boolean keepOpenFilePrompt(Context context) {
        return AppliedPatches.keepOpenFilePrompt() && !openFileAutoCloseFile(context).exists();
    }

    public static void setKeepOpenFilePrompt(Context context, boolean enabled) {
        File autoClose = openFileAutoCloseFile(context);
        try {
            if (enabled ? (!autoClose.exists() || autoClose.delete())
                    : (autoClose.exists() || autoClose.createNewFile())) {
                return;
            }
            Log.e(LOG_TAG, "Open file prompt setting could not be saved");
        } catch (IOException ex) {
            Log.e(LOG_TAG, "Open file prompt setting could not be saved", ex);
        }
    }

    public static boolean isEnabled(Context context, String key) {
        return preferences(context).getBoolean(key, true);
    }

    public static void setEnabled(Context context, String key, boolean enabled) {
        save(preferences(context).edit().putBoolean(key, enabled), key);
    }

    public static void setSessionMinutes(Context context, int minutes) {
        save(preferences(context).edit().putInt(SESSION_MINUTES, minutes), SESSION_MINUTES);
    }

    @SuppressLint("ApplySharedPref")
    public static boolean resetToDefaults(Context context) {
        setKeepOpenFilePrompt(context, true);
        boolean saved = preferences(context).edit().clear().commit();
        if (!saved) {
            Log.e(LOG_TAG, "Patch settings reset could not be saved");
        }
        return saved;
    }

    @SuppressLint("ApplySharedPref")
    private static void save(SharedPreferences.Editor editor, String key) {
        if (!editor.commit()) {
            Log.e(LOG_TAG, "Patch setting could not be saved: " + key);
        }
    }

    private static File openFileAutoCloseFile(Context context) {
        return new File(context.getFilesDir(), OPEN_FILE_AUTO_CLOSE_FILE);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

}
