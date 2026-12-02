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
package app.hxreborn.extension.bereal.settings;

import java.util.Arrays;
import java.util.Collection;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.bereal.PatchSettings;
import app.hxreborn.extension.bereal.backup.MemoriesBackup;
import app.hxreborn.extension.bereal.download.DownloadFolder;
import app.hxreborn.extension.shared.patchesmenu.MenuConfirmation;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsPanelBase;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings({ "unused", "deprecation" })
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase implements PageHost {

    private static final String TAG = "PatchesSettingsActivity";

    private static final long UNDO_WINDOW_MS = 5000;

    private static final String UNDO_DEADLINE_KEY = "undo_deadline_ms";

    private static final int DOWNLOAD_FOLDER_REQUEST = 1;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable undoTimeout = this::expireUndo;

    private SettingsStyle style;

    private RestartSetting folderChange;

    private SettingsPages pages;

    private PatchCatalog catalog;

    private LinearLayout content;

    private View undoBar;

    private SettingsSnapshot undoSnapshot;

    private long undoDeadline;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Hosted on mount installs by an activity that uses BeReal's theme.
        setTheme(android.R.style.Theme_DeviceDefault_NoActionBar);
        super.onCreate(savedInstanceState);
        this.pages = new SettingsPages(this, this.style, (SettingsRows) rows(), this.catalog, this);

        setContentView(new SettingsPanel().createContent());
        showPage();
        restoreUndo(savedInstanceState);
    }

    @Override
    @SuppressWarnings("NullableProblems")
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (this.undoSnapshot != null) {
            this.undoSnapshot.writeTo(outState);
            outState.putLong(UNDO_DEADLINE_KEY, this.undoDeadline);
        }
    }

    @Override
    protected void onDestroy() {
        this.handler.removeCallbacks(this.undoTimeout);
        if (isFinishing()) {
            expireUndo();
        }
        super.onDestroy();
    }

    @Override
    protected boolean resetToDefaults() {
        if (this.undoSnapshot == null) {
            this.undoSnapshot = SettingsSnapshot.capture();
        }
        SettingsSnapshot.resetToDefaults();
        showPage();
        this.undoBar.setVisibility(View.VISIBLE);
        this.undoDeadline = SystemClock.elapsedRealtime() + UNDO_WINDOW_MS;
        this.handler.removeCallbacks(this.undoTimeout);
        this.handler.postDelayed(this.undoTimeout, UNDO_WINDOW_MS);
        return true;
    }

    @Override
    public void requestReset() {
        confirmReset(this::resetToDefaults);
    }

    @Override
    protected void initializeSettings() {
        this.catalog = PatchCatalog.collect();
    }

    @Override
    protected SettingsStyle createStyle() {
        this.style = new SettingsStyle(this);
        return this.style;
    }

    @Override
    protected SettingsRows createRows(app.hxreborn.extension.shared.patchesmenu.SettingsStyle style) {
        return new SettingsRows(this, this.style);
    }

    @Override
    protected boolean showScreenOnCreate() {
        return false;
    }

    @Override
    protected View createContent() {
        return new SettingsPanel().createContent();
    }

    @Override
    protected void styleSystemBars(Window window) {
        window.setStatusBarColor(SettingsStyle.SCREEN_BACKGROUND);
        window.setNavigationBarColor(SettingsStyle.SCREEN_BACKGROUND);
    }

    @Override
    protected SharedPreferences preferencesForRestart() {
        return app.morphe.extension.shared.settings.Setting.preferences.preferences;
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return Arrays.asList(MemoriesBackup.patchName(), DownloadFolder.patchName());
    }

    @Override
    protected String logTag() {
        return TAG;
    }

    @Override
    protected String restartMessage() {
        return "BeReal must restart to apply the change.";
    }

    @Override
    protected void showConfirmation(MenuConfirmation confirmation) {
        ConfirmDialog.show(this, this.style, confirmation);
    }

    @Override
    public void chooseDownloadFolder(RestartSetting change) {
        this.folderChange = change;
        try {
            startActivityForResult(DownloadFolder.pickerIntent(), DOWNLOAD_FOLDER_REQUEST);
        } catch (ActivityNotFoundException ex) {
            Log.e(TAG, "Folder picker not found", ex);
        }
    }

    @Override
    public void useDownloadPreset(String folder, RestartSetting change) {
        final String replacedFolder = PatchSettings.DOWNLOAD_FOLDER.get();
        DownloadFolder.usePreset(folder);
        change.changed();
        releaseReplacedFolderGrant(replacedFolder);
        showPage();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != DOWNLOAD_FOLDER_REQUEST || resultCode != RESULT_OK || data == null
                || data.getData() == null) {
            return;
        }
        final String replacedFolder = PatchSettings.DOWNLOAD_FOLDER.get();
        try {
            DownloadFolder.choose(getContentResolver(), data.getData());
            if (this.folderChange != null) {
                this.folderChange.changed();
                this.folderChange = null;
            }
        } catch (RuntimeException ex) {
            Log.e(TAG, "Download folder not saved", ex);
        }
        releaseReplacedFolderGrant(replacedFolder);
        showPage();
    }

    private void releaseReplacedFolderGrant(String folder) {
        if (this.undoSnapshot == null || !this.undoSnapshot.holdsFolder(folder)) {
            DownloadFolder.releaseGrantIfUnused(getContentResolver(), folder);
        }
    }

    private void restoreUndo(Bundle state) {
        if (state == null) {
            return;
        }
        final long deadline = state.getLong(UNDO_DEADLINE_KEY);
        final long remaining = Math.min(deadline - SystemClock.elapsedRealtime(), UNDO_WINDOW_MS);
        final SettingsSnapshot snapshot = SettingsSnapshot.readFrom(state);
        if (snapshot == null) {
            return;
        }
        if (remaining <= 0) {
            snapshot.releaseUnusedGrants(getContentResolver());
            return;
        }
        this.undoSnapshot = snapshot;
        this.undoDeadline = deadline;
        this.undoBar.setVisibility(View.VISIBLE);
        this.handler.postDelayed(this.undoTimeout, remaining);
    }

    private void showPage() {
        this.content.removeAllViews();
        this.pages.page(this.content);
        rows().addAboutSection(this.content, aboutRows());
    }

    private void expireUndo() {
        this.undoBar.setVisibility(View.GONE);
        if (this.undoSnapshot != null) {
            this.undoSnapshot.releaseUnusedGrants(getContentResolver());
            this.undoSnapshot = null;
        }
    }

    private void undoReset() {
        this.handler.removeCallbacks(this.undoTimeout);
        this.undoBar.setVisibility(View.GONE);
        if (this.undoSnapshot != null) {
            this.undoSnapshot.restore(getContentResolver());
            this.undoSnapshot = null;
            showPage();
        }
    }

    private View undoBar() {
        final LinearLayout bar = new ColumnLayout(this,
                this.style.dp(SettingsStyle.CONTENT_MAX_DP - 2 * SettingsStyle.SCREEN_INSET_DP));
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackground(this.style.rounded(SettingsStyle.FIELD_SURFACE, SettingsStyle.FIELD_RADIUS_DP));
        bar.setPadding(this.style.dp(16), 0, 0, 0);
        bar.setVisibility(View.GONE);
        bar.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        bar.addView(
                this.style.text("Defaults restored", SettingsStyle.ROW_TITLE_SP, SettingsStyle.PRIMARY_TEXT,
                        this.style.fonts.regular),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView undo = this.style.text("Undo", SettingsStyle.ROW_TITLE_SP, SettingsStyle.ACCENT,
                this.style.fonts.semibold);
        undo.setGravity(Gravity.CENTER);
        undo.setMinWidth(this.style.dp(64));
        undo.setMinHeight(this.style.dp(48));
        undo.setPadding(this.style.dp(16), 0, this.style.dp(16), 0);
        undo.setBackground(this.style.ripple(Color.TRANSPARENT, SettingsStyle.FIELD_RADIUS_DP));
        undo.setClickable(true);
        undo.setOnClickListener((view) -> undoReset());
        bar.addView(undo);
        this.undoBar = bar;
        return bar;
    }

    private FrameLayout.LayoutParams undoBarParams() {
        final FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        final int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        params.setMargins(inset, 0, inset, this.style.dp(16));
        return params;
    }

    private final class SettingsPanel extends PatchesSettingsPanelBase {

        SettingsPanel() {
            super(PatchesSettingsActivity.this);
        }

        @Override
        public View createContent() {
            final SettingsStyle style = PatchesSettingsActivity.this.style;
            final int inset = style.dp(SettingsStyle.SCREEN_INSET_DP);
            PatchesSettingsActivity.this.content = new ColumnLayout(PatchesSettingsActivity.this,
                    style.dp(SettingsStyle.CONTENT_MAX_DP));
            PatchesSettingsActivity.this.content.setPadding(inset, 0, inset, style.dp(88));
            final ScrollView scroll = new ScrollView(PatchesSettingsActivity.this);
            final LinearLayout page = createColumn();
            final LinearLayout titledContent = addLargeTopAppBar(page, scroll)
                .wrapWithLargeTitle(PatchesSettingsActivity.this.content);
            titledContent.setGravity(Gravity.CENTER_HORIZONTAL);
            scroll.addView(titledContent, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            addWeightedContent(page, scroll);
            final FrameLayout root = new FrameLayout(PatchesSettingsActivity.this);
            root.setBackgroundColor(SettingsStyle.SCREEN_BACKGROUND);
            root.setFitsSystemWindows(true);
            root.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            root.addView(undoBar(), undoBarParams());
            return root;
        }

    }

}
