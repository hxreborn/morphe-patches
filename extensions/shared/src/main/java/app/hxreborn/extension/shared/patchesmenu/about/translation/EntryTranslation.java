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
package app.hxreborn.extension.shared.patchesmenu.about.translation;

import java.util.Collections;
import java.util.List;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;

import app.hxreborn.extension.shared.patchesmenu.MenuLanguage;
import app.hxreborn.extension.shared.patchesmenu.about.AboutContent;
import app.hxreborn.extension.shared.patchesmenu.translation.ChangelogTranslation;
import app.hxreborn.extension.shared.patchesmenu.translation.TranslatedChangelog;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogRelease;
import app.hxreborn.extension.shared.patchesmenu.update.CheckListener;

public final class EntryTranslation {

    public static final long INDICATOR_DELAY_MS = 300L;

    public final TranslateControl control;

    private final Activity activity;

    private final ChangelogLanguagePicker languagePicker;

    private final ChangelogTranslation translation;

    private final CheckListener<List<ChangelogRelease>> textsListener;

    private final Handler mainThread = new Handler(Looper.getMainLooper());

    private final Runnable showWaiting = () -> setState(TranslationState.WAITING);

    private List<ChangelogRelease> original = Collections.emptyList();

    private TranslationState state = TranslationState.UNAVAILABLE;

    private int latestRequest;

    private boolean fetching;

    private boolean reportsFailure;

    public EntryTranslation(AboutContent content, ChangelogTranslation translation,
            CheckListener<List<ChangelogRelease>> textsListener) {
        this.activity = content.host.activity();
        this.languagePicker = new ChangelogLanguagePicker(content);
        this.translation = translation;
        this.textsListener = textsListener;
        this.control = new TranslateControl(content, this::toggle);
    }

    public void show(List<ChangelogRelease> releases) {
        cancelIndicator();
        this.reportsFailure = false;
        this.fetching = false;
        this.latestRequest++;
        this.original = releases;
        if (!this.translation.isOffered(releases)) {
            setState(TranslationState.UNAVAILABLE);
            return;
        }
        setState(TranslationState.OFF);
        if (!MenuLanguage.translatesChangelog(this.activity) || !this.translation.hasLanguage()) {
            this.textsListener.onCheckResult(releases);
        } else if (!showTranslated().complete) {
            fetchMissing();
        }
    }

    public void closePage() {
        cancelIndicator();
        this.reportsFailure = false;
    }

    private void cancelIndicator() {
        this.mainThread.removeCallbacks(this.showWaiting);
    }

    private void toggle() {
        if (this.fetching || this.state == TranslationState.UNAVAILABLE) {
            return;
        }
        boolean translates = this.state != TranslationState.ON;
        if (translates && !this.translation.hasLanguage()) {
            this.languagePicker.choose(this::toggle);
            return;
        }
        MenuLanguage.setTranslatesChangelog(this.activity, translates);
        if (!translates) {
            this.textsListener.onCheckResult(this.original);
            setState(TranslationState.OFF);
        } else if (!showTranslated().complete) {
            this.reportsFailure = true;
            fetchMissing();
        }
    }

    private void fetchMissing() {
        int request = ++this.latestRequest;
        this.fetching = true;
        this.mainThread.postDelayed(this.showWaiting, INDICATOR_DELAY_MS);
        this.translation.fetchMissing(this.original, (succeeded) -> {
            if (request != this.latestRequest) {
                return;
            }
            cancelIndicator();
            this.fetching = false;
            TranslatedChangelog translated = showTranslated();
            if (!translated.complete) {
                setState(translated.releases.equals(this.original) ? TranslationState.OFF : TranslationState.ON);
                if (this.reportsFailure) {
                    this.control.showFailure();
                }
            }
        });
    }

    private TranslatedChangelog showTranslated() {
        TranslatedChangelog translated = this.translation.translated(this.original);
        this.textsListener.onCheckResult(translated.releases);
        if (translated.complete) {
            setState(TranslationState.ON);
        }
        return translated;
    }

    private void setState(TranslationState state) {
        this.state = state;
        this.control.show(state);
    }

}
