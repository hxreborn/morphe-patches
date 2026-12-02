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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.loading.LoadingIndicatorView;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.update.ChangeEntry;
import app.hxreborn.extension.shared.patchesmenu.update.ChangeType;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogListener;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogLoader;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogRelease;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogResult;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogStatus;

final class ChangelogPage extends LinearLayout implements ChangelogListener {

    static final String TITLE = "Changelog";

    static final String LOADING_DESCRIPTION = "Loading the changelog";

    static final String FAILED = "Couldn't load the changelog. Tap to try again.";

    static final String FOOTER = "See all releases on GitHub";

    static final String INSTALLED = "Installed";

    static final String OPEN_COMMIT = "Open commit on GitHub";

    private static final List<ChangeType> DISPLAY_ORDER = Arrays.asList(ChangeType.FIX, ChangeType.NEW,
            ChangeType.BUMP);

    private static final float MESSAGE_SP = 16f;

    private static final int ROW_MIN_HEIGHT_DP = 48;

    private static final int ROW_HORIZONTAL_PADDING_DP = 16;

    private static final int ROW_VERTICAL_PADDING_DP = 12;

    private static final int TAG_START_MARGIN_DP = 8;

    private static final int FOOTER_TOP_MARGIN_DP = 24;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final int LOADING_SIZE_DP = 48;

    private static final int LOADING_VERTICAL_PADDING_DP = 64;

    private static final int MESSAGE_PADDING_DP = 24;

    private static final int MESSAGE_RADIUS_DP = 16;

    private final AboutContent content;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final ChangelogLoader loader;

    private final Runnable showDelayedResult = this::showDelayedResult;

    private boolean contentShown;

    private ChangelogResult shown;

    private long retryStartMs = -1;

    private ChangelogResult delayedResult;

    ChangelogPage(AboutContent content, ChangelogLoader loader) {
        super(content.host.activity());
        this.content = content;
        this.style = content.host.style();
        this.rows = content.host.rows();
        this.loader = loader;
        setOrientation(VERTICAL);
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        setPadding(inset, 0, inset, this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        ChangelogResult cached = loader.cached();
        show((cached != null) ? cached : ChangelogResult.loading());
    }

    static void open(AboutContent content) {
        ChangelogLoader loader = ChangelogLoader.of(content.host.activity(), content.checkScope);
        if (!loader.available()) {
            AboutLinks.openUrl(content.host.activity(), AboutLinks.CHANGELOG_URL);
            return;
        }
        content.host.menu().openPage(create(content, loader));
    }

    static View create(AboutContent content, ChangelogLoader loader) {
        return PageFrame.create(content.host, content.host.style().appBar(TITLE, content.host.menu()::closePage),
                new ChangelogPage(content, loader));
    }

    void show(ChangelogResult result) {
        if (result.equals(this.shown)) {
            return;
        }
        switch (result.status) {
            case LOADING:
                if (!this.contentShown) {
                    this.shown = result;
                    removeAllViews();
                    addView(loadingIndicator());
                }
                break;
            case LOADED:
                this.shown = result;
                removeAllViews();
                this.contentShown = true;
                showReleases(result);
                addView(footer(), footerParams());
                break;
            default:
                if (!this.contentShown) {
                    this.shown = result;
                    removeAllViews();
                    addView(failedMessage());
                    addView(footer(), footerParams());
                }
                break;
        }
    }

    @Override
    public void onChangelogResult(ChangelogResult result) {
        if (this.retryStartMs < 0 || result.status == ChangelogStatus.LOADING) {
            show(result);
            return;
        }
        this.delayedResult = result;
        removeCallbacks(this.showDelayedResult);
        long waitMs = this.retryStartMs + SummaryCard.MIN_CHECKING_MS - SystemClock.uptimeMillis();
        postDelayed(this.showDelayedResult, Math.max(0, waitMs));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.loader.setListener(this);
        this.loader.request();
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(this.showDelayedResult);
        this.retryStartMs = -1;
        this.delayedResult = null;
        this.loader.clearListener(this);
        super.onDetachedFromWindow();
    }

    private void showReleases(ChangelogResult result) {
        if (result.releases.isEmpty()) {
            addView(emptyMessage());
            return;
        }
        for (ChangelogRelease release : result.releases) {
            addView(releaseHeader(release));
            LinearLayout group = this.rows.card();
            for (ChangeEntry change : inDisplayOrder(release.changes)) {
                this.rows.addRow(group, changeRow(change));
            }
            addView(group);
        }
    }

    private static List<ChangeEntry> inDisplayOrder(List<ChangeEntry> changes) {
        List<ChangeEntry> ordered = new ArrayList<>();
        for (ChangeType type : DISPLAY_ORDER) {
            for (ChangeEntry change : changes) {
                if (change.type == type) {
                    ordered.add(change);
                }
            }
        }
        return ordered;
    }

    private View releaseHeader(ChangelogRelease release) {
        LinearLayout header = new LinearLayout(getContext());
        String title = (release.date != null) ? release.baseVersion + " (" + release.date + ")" : release.baseVersion;
        header.addView(this.rows.sectionHeader(title), new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (release.installed) {
            LayoutParams tagParams = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            tagParams.setMarginStart(this.style.dp(TAG_START_MARGIN_DP));
            header.addView(OutlineTag.create(this.style, INSTALLED), tagParams);
        }
        return header;
    }

    private View changeRow(ChangeEntry change) {
        LinearLayout row = ChangeChip.item(getContext(), this.style, change);
        row.setMinimumHeight(this.style.dp(ROW_MIN_HEIGHT_DP));
        row.setPadding(this.style.dp(ROW_HORIZONTAL_PADDING_DP), this.style.dp(ROW_VERTICAL_PADDING_DP),
                this.style.dp(ROW_HORIZONTAL_PADDING_DP), this.style.dp(ROW_VERTICAL_PADDING_DP));
        String url = AboutLinks.commitUrl(change.sha);
        if (url != null) {
            makeCommitLink(row, url);
        }
        return row;
    }

    private void makeCommitLink(View row, String url) {
        row.setOnLongClickListener((view) -> {
            AboutLinks.openUrl(this.content.host.activity(), url);
            return true;
        });
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.addAction(new AccessibilityNodeInfo.AccessibilityAction(AccessibilityNodeInfo.ACTION_LONG_CLICK,
                        OPEN_COMMIT));
            }
        });
    }

    private View loadingIndicator() {
        LinearLayout holder = new LinearLayout(getContext());
        holder.setGravity(Gravity.CENTER);
        holder.setPadding(0, this.style.dp(LOADING_VERTICAL_PADDING_DP), 0, this.style.dp(LOADING_VERTICAL_PADDING_DP));
        LoadingIndicatorView indicator = new LoadingIndicatorView(getContext());
        indicator.setIndicatorColor(this.style.accent);
        indicator.setIndeterminate(true);
        indicator.setContentDescription(LOADING_DESCRIPTION);
        holder.addView(indicator, new LayoutParams(this.style.dp(LOADING_SIZE_DP), this.style.dp(LOADING_SIZE_DP)));
        holder.setLayoutParams(
                new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return holder;
    }

    private View emptyMessage() {
        TextView message = this.style.text("No changes for " + this.content.appName + " in the last releases read.",
                MESSAGE_SP, this.style.secondaryText, null);
        message.setGravity(Gravity.CENTER);
        int padding = this.style.dp(MESSAGE_PADDING_DP);
        message.setPadding(padding, padding, padding, padding);
        return message;
    }

    private View failedMessage() {
        TextView message = this.style.text(FAILED, MESSAGE_SP, this.style.primaryText, null);
        message.setGravity(Gravity.CENTER);
        int padding = this.style.dp(MESSAGE_PADDING_DP);
        message.setPadding(padding, padding, padding, padding);
        message.setBackground(this.style.ripple(MESSAGE_RADIUS_DP));
        message.setOnClickListener((view) -> retry());
        return message;
    }

    private void retry() {
        removeCallbacks(this.showDelayedResult);
        this.delayedResult = null;
        this.retryStartMs = SystemClock.uptimeMillis();
        show(ChangelogResult.loading());
        this.loader.requestManual();
    }

    private void showDelayedResult() {
        ChangelogResult result = this.delayedResult;
        this.delayedResult = null;
        this.retryStartMs = -1;
        if (result != null) {
            show(result);
        }
    }

    private View footer() {
        return ActionButton.create(this.style, getContext(), FOOTER,
                AboutIcons.github(SettingsStyle.contentColorOn(this.style.accent)),
                () -> AboutLinks.openUrl(this.content.host.activity(), AboutLinks.CHANGELOG_URL));
    }

    private LayoutParams footerParams() {
        LayoutParams params = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = this.style.dp(FOOTER_TOP_MARGIN_DP);
        params.gravity = Gravity.CENTER_HORIZONTAL;
        return params;
    }

}
