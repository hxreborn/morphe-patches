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
package app.hxreborn.extension.bereal.settings;

import java.util.Locale;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Bundle;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.StringSetting;

import app.hxreborn.extension.bereal.PatchSettings;
import app.hxreborn.extension.bereal.download.DownloadFolder;
import app.hxreborn.extension.shared.patchesmenu.MenuLanguage;

final class SettingsSnapshot {

    private static final BooleanSetting[] FLAGS = { PatchSettings.GALLERY_PHOTOS, PatchSettings.CUSTOM_LOCATION,
            PatchSettings.CUSTOM_RETAKE_COUNT, PatchSettings.REMOVE_LATE_FLAG, PatchSettings.REMOVE_FRIEND_SUGGESTIONS,
            PatchSettings.REMOVE_FRIENDS_OF_FRIENDS_PROMPTS, PatchSettings.REMOVE_FRIENDS_OF_FRIENDS_TAB,
            PatchSettings.DISABLE_VIEW_RECEIPTS, PatchSettings.DISABLE_TYPING_INDICATOR,
            PatchSettings.REMOVE_LATE_LABEL, PatchSettings.REMOVE_STREAK_PROMPTS, PatchSettings.REMOVE_PROMOTIONS,
            PatchSettings.SHOW_FRIENDS_POSTS, PatchSettings.SAVE_FRIENDS_BEREALS, PatchSettings.REMOVE_WATERMARK,
            PatchSettings.CUSTOM_BEFAKE_HEADER };

    private static final StringSetting[] TEXTS = { PatchSettings.LOCATION_LATITUDE, PatchSettings.LOCATION_LONGITUDE,
            PatchSettings.LOCATION_LABEL, PatchSettings.DOWNLOAD_FOLDER };

    private static final String FLAGS_KEY = "undo_flags";

    private static final String TEXTS_KEY = "undo_texts";

    private static final String LANGUAGE_KEY = "undo_language";

    private final boolean[] flags = new boolean[FLAGS.length];

    private final String[] texts = new String[TEXTS.length];

    private String languageTag;

    static SettingsSnapshot capture() {
        final SettingsSnapshot snapshot = new SettingsSnapshot();
        for (int i = 0; i < FLAGS.length; i++) {
            snapshot.flags[i] = FLAGS[i].get();
        }
        for (int i = 0; i < TEXTS.length; i++) {
            snapshot.texts[i] = TEXTS[i].get();
        }
        snapshot.languageTag = MenuLanguage.selected().toLanguageTag();
        return snapshot;
    }

    static void resetToDefaults() {
        for (BooleanSetting flag : FLAGS) {
            flag.resetToDefault();
        }
        for (StringSetting text : TEXTS) {
            text.resetToDefault();
        }
    }

    static SettingsSnapshot readFrom(Bundle state) {
        final boolean[] flags = state.getBooleanArray(FLAGS_KEY);
        final String[] texts = state.getStringArray(TEXTS_KEY);
        final String languageTag = state.getString(LANGUAGE_KEY);
        if (flags == null || texts == null || languageTag == null || flags.length != FLAGS.length
                || texts.length != TEXTS.length) {
            return null;
        }
        final SettingsSnapshot snapshot = new SettingsSnapshot();
        System.arraycopy(flags, 0, snapshot.flags, 0, flags.length);
        System.arraycopy(texts, 0, snapshot.texts, 0, texts.length);
        snapshot.languageTag = languageTag;
        return snapshot;
    }

    void writeTo(Bundle state) {
        state.putBooleanArray(FLAGS_KEY, this.flags.clone());
        state.putStringArray(TEXTS_KEY, this.texts.clone());
        state.putString(LANGUAGE_KEY, this.languageTag);
    }

    boolean holdsFolder(String folder) {
        return folder.equals(capturedFolder());
    }

    void releaseUnusedGrants(ContentResolver resolver) {
        DownloadFolder.releaseGrantIfUnused(resolver, capturedFolder());
    }

    void restore(Context context) {
        final String replacedFolder = PatchSettings.DOWNLOAD_FOLDER.get();
        for (int i = 0; i < FLAGS.length; i++) {
            FLAGS[i].save(this.flags[i]);
        }
        for (int i = 0; i < TEXTS.length; i++) {
            TEXTS[i].save(this.texts[i]);
        }
        MenuLanguage.select(Locale.forLanguageTag(this.languageTag));
        MenuLanguage.apply(context);
        DownloadFolder.releaseGrantIfUnused(context.getContentResolver(), replacedFolder);
    }

    private String capturedFolder() {
        for (int i = 0; i < TEXTS.length; i++) {
            if (TEXTS[i] == PatchSettings.DOWNLOAD_FOLDER) {
                return this.texts[i];
            }
        }
        throw new IllegalStateException("No download folder in the snapshot");
    }

}
