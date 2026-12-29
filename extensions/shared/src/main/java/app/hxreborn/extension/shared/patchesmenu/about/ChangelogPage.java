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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.shared.loading.LoadingIndicatorView;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PageRoutes;
import app.hxreborn.extension.shared.patchesmenu.PatchNameLookup;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.update.ChangeEntry;
import app.hxreborn.extension.shared.patchesmenu.update.ChangeType;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogRelease;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogResult;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogStatus;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogTranslation;
import app.hxreborn.extension.shared.patchesmenu.update.CheckListener;
import app.hxreborn.extension.shared.patchesmenu.update.CheckTrigger;
import app.hxreborn.extension.shared.patchesmenu.update.UpdateCheck;

final class ChangelogPage extends LinearLayout implements CheckListener<ChangelogResult> {

    static final String TITLE = "Changelog";

    static final String ROUTE = "changelog";

    static final String LOADING_DESCRIPTION = "Loading the changelog";

    static final String FAILED = "Couldn't load the changelog. Tap to try again";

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

    final EntryTranslation entryTranslation;

    private final AboutContent content;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final UpdateCheck check;

    private final ManualResultDelay<ChangelogResult> manualRetry = new ManualResultDelay<>(this, this::show);

    private final List<LinearLayout> entryRows = new ArrayList<>();

    private boolean contentShown;

    private ChangelogResult shown;

    ChangelogPage(AboutContent content, UpdateCheck check, ChangelogTranslation translation) {
        super(content.host.activity());
        this.content = content;
        this.style = content.host.style();
        this.rows = content.host.rows();
        this.check = check;
        this.entryTranslation = new EntryTranslation(content, translation, this::showTexts);
        setOrientation(VERTICAL);
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        setPadding(inset, 0, inset, this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        ChangelogResult cached = check.cachedChangelog();
        show((cached != null) ? cached : ChangelogResult.loading());
    }

    static void open(AboutContent content) {
        if (!content.check.isEnabled()) {
            AboutLinks.openUrl(content.host.activity(), AboutLinks.CHANGELOG_URL);
            return;
        }
        View page = create(content, content.check);
        PageRoutes.page(page, ROUTE);
        content.host.menu().openPage(page);
    }

    static View create(AboutContent content, UpdateCheck check) {
        ChangelogPage page = new ChangelogPage(content, check, translation(content));
        return PageFrame.create(content.host, content.text("hx_menu_changelog", TITLE),
                page.entryTranslation.control.action, page);
    }

    static ChangelogTranslation translation(AboutContent content) {
        return ChangelogTranslation.of(content.host.activity(), patchNames(content));
    }

    private static PatchNameLookup patchNames(AboutContent content) {
        Activity activity = content.host.activity();
        Set<String> known = new HashSet<>(content.checkScope.patchNames);
        for (CatalogEntry entry : content.catalog.applied()) {
            known.add(entry.name);
        }
        for (CatalogEntry entry : content.catalog.notApplied()) {
            known.add(entry.name);
        }
        return (name) -> known.contains(name) ? MenuStrings.patchName(activity, name) : null;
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
                this.contentShown = true;
                showReleases(result.releases);
                this.entryTranslation.show(result.releases);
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
    public void onCheckResult(ChangelogResult result) {
        if (!this.manualRetry.isWaiting() || result.status == ChangelogStatus.LOADING) {
            show(result);
            return;
        }
        this.manualRetry.hold(result);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.check.setChangelogListener(this);
        this.check.requestChangelog(CheckTrigger.AUTOMATIC);
    }

    @Override
    protected void onDetachedFromWindow() {
        this.manualRetry.cancel();
        this.entryTranslation.closePage();
        this.check.clearChangelogListener(this);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        ScrollView scroll = enclosingScroll();
        LinearLayout topRow = (scroll != null) ? firstRowBelow(scroll.getScrollY() - offsetTop(this, scroll)) : null;
        int topRowOffset = (topRow != null) ? offsetTop(topRow, this) : 0;
        super.onLayout(changed, left, top, right, bottom);
        if (topRow != null) {
            scroll.scrollBy(0, offsetTop(topRow, this) - topRowOffset);
        }
    }

    private ScrollView enclosingScroll() {
        ViewParent parent = getParent();
        while (parent != null && !(parent instanceof ScrollView)) {
            parent = parent.getParent();
        }
        return (ScrollView) parent;
    }

    private LinearLayout firstRowBelow(int hiddenHeight) {
        if (hiddenHeight <= 0) {
            return null;
        }
        for (LinearLayout row : this.entryRows) {
            if (offsetTop(row, this) + row.getHeight() > hiddenHeight) {
                return row;
            }
        }
        return null;
    }

    private static int offsetTop(View view, View ancestor) {
        int offset = 0;
        for (View current = view; current != ancestor; current = (View) current.getParent()) {
            offset += current.getTop();
        }
        return offset;
    }

    private void showReleases(List<ChangelogRelease> releases) {
        removeAllViews();
        this.entryRows.clear();
        if (releases.isEmpty()) {
            addView(emptyMessage());
        }
        for (ChangelogRelease release : releases) {
            addView(releaseHeader(release));
            LinearLayout group = this.rows.card();
            for (ChangeEntry change : inDisplayOrder(release.changes)) {
                LinearLayout row = changeRow(change);
                this.entryRows.add(row);
                this.rows.addRow(group, row);
            }
            addView(group);
        }
        addView(footer(), footerParams());
    }

    private void showTexts(List<ChangelogRelease> releases) {
        int index = 0;
        for (ChangelogRelease release : releases) {
            for (ChangeEntry change : inDisplayOrder(release.changes)) {
                ChangeChip.setTexts(this.entryRows.get(index), change, this.style.accent);
                index++;
            }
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
            header.addView(OutlineTag.create(this.style, this.content.text("hx_menu_installed", INSTALLED)), tagParams);
        }
        return header;
    }

    private LinearLayout changeRow(ChangeEntry change) {
        LinearLayout row = ChangeChip.row(getContext(), this.style, this.style.tonalContainer, change);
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
        String openCommit = this.content.text("hx_menu_open_commit", OPEN_COMMIT);
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.addAction(new AccessibilityNodeInfo.AccessibilityAction(AccessibilityNodeInfo.ACTION_LONG_CLICK,
                        openCommit));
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
        indicator.setContentDescription(this.content.text("hx_menu_loading_changelog", LOADING_DESCRIPTION));
        holder.addView(indicator, new LayoutParams(this.style.dp(LOADING_SIZE_DP), this.style.dp(LOADING_SIZE_DP)));
        holder.setLayoutParams(
                new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return holder;
    }

    private View emptyMessage() {
        TextView message = this.style.text(this.content.text("hx_menu_no_changes",
                "No changes for %1$s in the last releases read", this.content.appName), MESSAGE_SP,
                this.style.secondaryText, null);
        message.setGravity(Gravity.CENTER);
        int padding = this.style.dp(MESSAGE_PADDING_DP);
        message.setPadding(padding, padding, padding, padding);
        return message;
    }

    private View failedMessage() {
        TextView message = this.style.text(this.content.text("hx_menu_changelog_failed", FAILED), MESSAGE_SP,
                this.style.primaryText, null);
        message.setGravity(Gravity.CENTER);
        int padding = this.style.dp(MESSAGE_PADDING_DP);
        message.setPadding(padding, padding, padding, padding);
        message.setBackground(this.style.ripple(MESSAGE_RADIUS_DP));
        message.setOnClickListener((view) -> retry());
        return message;
    }

    private void retry() {
        this.manualRetry.start();
        show(ChangelogResult.loading());
        this.check.requestChangelog(CheckTrigger.MANUAL);
    }

    private View footer() {
        return ActionButton.create(this.style, getContext(), this.content.text("hx_menu_all_releases", FOOTER),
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
