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
package app.hxreborn.extension.shared.patchesmenu.translation;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import android.content.Context;

import app.hxreborn.extension.shared.patchesmenu.PatchNameLookup;
import app.hxreborn.extension.shared.patchesmenu.update.RepositoryCache;

public final class ScriptedTranslation {

    public final ChangelogTranslation translation;

    public final List<List<String>> requests = new ArrayList<>();

    public boolean offline;

    public boolean holdsAnswers;

    private final Deque<Runnable> heldAnswers = new ArrayDeque<>();

    public ScriptedTranslation(Context context, String language, PatchNameLookup patchNames) {
        this(context, () -> language, patchNames);
    }

    private ScriptedTranslation(Context context, TargetLanguage target, PatchNameLookup patchNames) {
        SavedTranslations saved = new SavedTranslations(
                context.getSharedPreferences(RepositoryCache.FILE_NAME, Context.MODE_PRIVATE));
        this.translation = new ChangelogTranslation(target, patchNames, saved, this::translate, Runnable::run,
                this::deliver);
    }

    public static ScriptedTranslation ofReader(Context context) {
        return new ScriptedTranslation(context, () -> ChangelogTranslation.languageCode(context), (name) -> null);
    }

    public void deliverNextAnswer() {
        this.heldAnswers.remove().run();
    }

    private void deliver(Runnable answer) {
        if (this.holdsAnswers) {
            this.heldAnswers.add(answer);
        } else {
            answer.run();
        }
    }

    private List<String> translate(List<String> texts, String language) throws IOException {
        this.requests.add(new ArrayList<>(texts));
        if (this.offline) {
            throw new IOException("offline");
        }
        List<String> translated = new ArrayList<>();
        for (String text : texts) {
            translated.add(language + " " + text);
        }
        return translated;
    }

}
