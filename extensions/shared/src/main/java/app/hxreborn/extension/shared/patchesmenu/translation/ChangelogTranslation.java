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
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import android.content.Context;
import android.util.Log;

import app.hxreborn.extension.shared.patchesmenu.MenuLanguage;
import app.hxreborn.extension.shared.patchesmenu.PatchNameLookup;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.update.ChangeEntry;
import app.hxreborn.extension.shared.patchesmenu.update.ChangeType;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogRelease;
import app.hxreborn.extension.shared.patchesmenu.update.CheckListener;
import app.hxreborn.extension.shared.patchesmenu.update.MainThreadExecutor;
import app.hxreborn.extension.shared.patchesmenu.update.RepositoryCache;
import app.hxreborn.extension.shared.patchesmenu.update.RepositoryFiles;

public final class ChangelogTranslation {

    static final int MAX_SAVED_TEXTS = 300;

    private static final TextTranslator GOOGLE = new GoogleTranslator(RepositoryFiles.TRANSPORT, RepositoryFiles.CLOCK);

    private static final TextTranslator YANDEX = new YandexTranslator(RepositoryFiles.TRANSPORT, RepositoryFiles.CLOCK);

    private static final TextTranslator GOOGLE_THEN_YANDEX = new FallbackTranslator(GOOGLE, YANDEX,
            RepositoryFiles.CLOCK);

    private static final Executor WORKER = RepositoryFiles.worker("hxPatchesTranslate");

    private static final int REQUEST_CHARS = 4000;

    private static final String NAME_OR_VERSION = "(?:\\p{Lu}\\S*|\\S*\\d\\S*|and)";

    private static final Pattern APP_VERSIONS = Pattern
        .compile("(?=.*\\d)" + NAME_OR_VERSION + "(?: " + NAME_OR_VERSION + ")*");

    private static final Pattern NEW_PATCH = Pattern.compile("Add `?(.+?)`? patch");

    private static final String NEW_PATCH_SOURCE = "Add patch";

    private static final String NEW_PATCH_SEPARATOR = ": ";

    private final TargetLanguage target;

    private final PatchNameLookup patchNames;

    private final SavedTranslations saved;

    private final TextTranslator translator;

    private final Executor background;

    private final Executor delivery;

    ChangelogTranslation(TargetLanguage target, PatchNameLookup patchNames, SavedTranslations saved,
            TextTranslator translator, Executor background, Executor delivery) {
        this.target = target;
        this.patchNames = patchNames;
        this.saved = saved;
        this.translator = translator;
        this.background = background;
        this.delivery = delivery;
    }

    public static ChangelogTranslation of(Context context, PatchNameLookup patchNames) {
        SavedTranslations saved = new SavedTranslations(RepositoryCache.preferences(context.getApplicationContext()));
        return new ChangelogTranslation(() -> languageCode(context), patchNames, saved,
                (texts, language) -> translator(MenuLanguage.translationService(context)).translate(texts, language),
                WORKER, new MainThreadExecutor());
    }

    public static void changeService(Context context, TranslationService service) {
        MenuLanguage.setTranslationService(context, service);
        SavedTranslations.clear(RepositoryCache.preferences(context));
    }

    static TextTranslator translator(TranslationService service) {
        switch (service) {
            case GOOGLE:
                return GOOGLE;
            case YANDEX:
                return YANDEX;
            default:
                return GOOGLE_THEN_YANDEX;
        }
    }

    public static String languageCode(Context context) {
        return TranslationLanguage.code(MenuLanguage.readerLanguages(context));
    }

    public boolean isOffered(List<ChangelogRelease> releases) {
        return !sources(releases).isEmpty();
    }

    public boolean hasLanguage() {
        return this.target.code() != null;
    }

    public TranslatedChangelog translated(List<ChangelogRelease> releases) {
        Map<String, String> texts = this.saved.read(this.target.code());
        List<ChangelogRelease> translated = new ArrayList<>();
        for (ChangelogRelease release : releases) {
            List<ChangeEntry> changes = new ArrayList<>();
            for (ChangeEntry change : release.changes) {
                String source = source(change);
                String text = (source != null) ? texts.get(source) : change.text;
                if (text == null) {
                    changes.add(change);
                    continue;
                }
                String newPatch = newPatchName(change);
                if (newPatch != null) {
                    text += NEW_PATCH_SEPARATOR + newPatch;
                }
                String scope = (change.scope != null) ? this.patchNames.name(change.scope) : null;
                changes.add(new ChangeEntry(change.type, (scope != null) ? scope : change.scope, text, change.sha));
            }
            translated.add(new ChangelogRelease(release.baseVersion, release.date, release.installed, changes,
                    release.headingVersions));
        }
        return new TranslatedChangelog(translated, texts.keySet().containsAll(sources(releases)));
    }

    public void fetchMissing(List<ChangelogRelease> releases, CheckListener<Boolean> listener) {
        Set<String> sources = sources(releases);
        String language = this.target.code();
        this.background.execute(() -> {
            boolean fetched = false;
            try {
                fetched = translateMissing(sources, language);
            } catch (RuntimeException ex) {
                Log.e(SettingsRows.LOG_TAG, "Unexpected changelog translation failure", ex);
            }
            boolean succeeded = fetched;
            this.delivery.execute(() -> listener.onCheckResult(succeeded));
        });
    }

    private boolean translateMissing(Set<String> sources, String language) {
        int clearingsBefore = SavedTranslations.clearings();
        Map<String, String> texts = this.saved.read(language);
        List<String> missing = new ArrayList<>();
        List<String> requests = new ArrayList<>();
        for (String source : sources) {
            if (!texts.containsKey(source)) {
                missing.add(source);
                requests.add(TranslatableText.request(source));
            }
        }
        if (missing.isEmpty()) {
            return true;
        }
        List<String> accepted = new ArrayList<>();
        try {
            for (List<String> chunk : TranslatableText.chunks(requests, REQUEST_CHARS)) {
                List<String> translated = this.translator.translate(chunk, language);
                if (translated.size() != chunk.size()) {
                    throw new IOException("Translation count differs from the request count");
                }
                for (String answer : translated) {
                    accepted.add(TranslatableText.accept(missing.get(accepted.size()), answer));
                }
            }
            if (accepted.equals(missing)) {
                throw new IOException("Every answer was rejected or equals its source");
            }
        } catch (IOException ex) {
            Log.w(SettingsRows.LOG_TAG, "Changelog translation failed", ex);
            return false;
        }
        for (int index = 0; index < missing.size(); index++) {
            texts.put(missing.get(index), accepted.get(index));
        }
        if (texts.size() > MAX_SAVED_TEXTS) {
            texts.keySet().retainAll(sources);
        }
        return this.saved.writeUnlessCleared(clearingsBefore, language, texts);
    }

    private Set<String> sources(List<ChangelogRelease> releases) {
        Set<String> sources = new LinkedHashSet<>();
        for (ChangelogRelease release : releases) {
            for (ChangeEntry change : release.changes) {
                String source = source(change);
                if (source != null) {
                    sources.add(source);
                }
            }
        }
        return sources;
    }

    private String source(ChangeEntry change) {
        if (newPatchName(change) != null) {
            return NEW_PATCH_SOURCE;
        }
        boolean appVersions = change.type == ChangeType.BUMP && APP_VERSIONS.matcher(change.text).matches();
        return appVersions ? null : change.text;
    }

    private String newPatchName(ChangeEntry change) {
        Matcher newPatch = NEW_PATCH.matcher(change.text);
        return newPatch.matches() ? this.patchNames.name(newPatch.group(1)) : null;
    }

}
