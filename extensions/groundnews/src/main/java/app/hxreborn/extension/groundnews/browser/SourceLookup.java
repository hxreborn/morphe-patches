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
package app.hxreborn.extension.groundnews.browser;

import java.util.Objects;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

@SuppressWarnings("unused")
public final class SourceLookup implements Runnable {

    static final long TIMEOUT_MS = 5000;

    private final Handler mainThread = new Handler(Looper.getMainLooper());

    private final Activity activity;

    private final Object navController;

    private final Object tappedScreen;

    private final SourceArticle article;

    private final Runnable showInApp;

    private final Object viewModelFactory;

    private final Object sourceFinder;

    SourceLookup(Activity activity, Object navController, SourceArticle article, Runnable showInApp) {
        this.activity = activity;
        this.navController = navController;
        this.tappedScreen = currentScreen();
        this.article = article;
        this.showInApp = showInApp;
        this.viewModelFactory = HostSources.createViewModelFactory(activity.getApplicationContext());
        this.sourceFinder = HostSources.createSourceFinder(this.viewModelFactory);
    }

    void start() {
        HostSources.observeSelectedSource(this.sourceFinder, this);
        this.mainThread.postDelayed(this, TIMEOUT_MS);
        HostSources.findSource(this.sourceFinder, this.article.storyId, this.article.sourceId, this.article.sortOrder,
                this.article.filters, this.article.coverage);
    }

    public void onChanged(Object source) {
        if (source == null) {
            return;
        }
        stop();
        if (!isOnScreen()) {
            return;
        }
        if (SourceOpener.openInBrowser(this.activity, HostSources.articleUrl(source))) {
            trackOpened(source);
        } else {
            this.showInApp.run();
        }
    }

    @Override
    public void run() {
        stop();
        if (isOnScreen()) {
            Log.w(SourceOpener.LOG_TAG, "No article link within " + TIMEOUT_MS + " ms, opening the built-in page");
            this.showInApp.run();
        }
    }

    private void stop() {
        this.mainThread.removeCallbacks(this);
        HostSources.stopObservingSelectedSource(this.sourceFinder, this);
        SourceOpener.acceptTaps();
    }

    private void trackOpened(Object source) {
        HostSources.trackArticleOpened(HostSources.createOpenTracker(this.viewModelFactory), source);
        if (this.article.countsAsStoryOpen) {
            HostSources.trackStoryOpened(this.sourceFinder, this.article.storyId);
        }
    }

    private boolean isOnScreen() {
        return !this.activity.isFinishing() && !this.activity.isDestroyed()
                && this.activity.getWindow().getDecorView().isShown()
                && Objects.equals(this.tappedScreen, currentScreen());
    }

    private Object currentScreen() {
        return (this.navController != null) ? HostSources.currentScreen(this.navController) : null;
    }

}
