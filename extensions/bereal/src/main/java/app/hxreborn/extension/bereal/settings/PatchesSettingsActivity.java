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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import android.animation.LayoutTransition;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.morphe.extension.shared.settings.BooleanSetting;

import app.hxreborn.extension.bereal.PatchSettings;
import app.hxreborn.extension.bereal.backup.MemoriesBackup;
import app.hxreborn.extension.bereal.camera.NotificationCamera;
import app.hxreborn.extension.bereal.camera.RetakeCount;
import app.hxreborn.extension.bereal.clone.CloneApp;
import app.hxreborn.extension.bereal.download.DownloadFolder;
import app.hxreborn.extension.bereal.download.FolderMenu;
import app.hxreborn.extension.bereal.feed.SponsoredPosts;
import app.hxreborn.extension.bereal.location.CustomLocation;
import app.hxreborn.extension.bereal.location.LocationRows;
import app.hxreborn.extension.bereal.privacy.ContactsPermission;
import app.hxreborn.extension.bereal.privacy.DataCollection;
import app.hxreborn.extension.bereal.promos.YearlyRecap;
import app.hxreborn.extension.bereal.update.UpdatePrompts;
import app.hxreborn.extension.shared.patchesmenu.MenuConfirmation;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.RowLabels;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;

@SuppressWarnings({ "unused", "deprecation" })
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase implements PageHost {

    private static final String TAG = "PatchesSettingsActivity";

    private static final long UNDO_WINDOW_MS = 5000;

    private static final String UNDO_DEADLINE_KEY = "undo_deadline_ms";

    private static final int DOWNLOAD_FOLDER_REQUEST = 1;

    private static final int STATUS_PADDING_DP = 4;

    private static final int UNDO_BAR_SPACE_DP = 64;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable undoTimeout = this::expireUndo;

    private final List<BooleanSetting> shownSwitches = new ArrayList<>();

    private SettingsStyle style;

    private SettingsRows rows;

    private RestartSetting folderChange;

    private int rowsWithoutSwitch;

    private TextView status;

    private LinearLayout backupRow;

    private View undoBar;

    private SettingsSnapshot undoSnapshot;

    private long undoDeadline;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Hosted on mount installs by an activity that uses BeReal's theme.
        setTheme(android.R.style.Theme_DeviceDefault_NoActionBar);
        super.onCreate(savedInstanceState);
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
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && this.backupRow != null) {
            showBackupSummary();
        }
    }

    private void confirmUndoableReset() {
        final SettingsSnapshot current = SettingsSnapshot.capture();
        confirmReset(() -> resetToDefaults(current));
    }

    @Override
    protected boolean resetToDefaults() {
        resetToDefaults(SettingsSnapshot.capture());
        return true;
    }

    private void resetToDefaults(SettingsSnapshot previous) {
        if (this.undoSnapshot == null) {
            this.undoSnapshot = previous;
        }
        SettingsSnapshot.resetToDefaults();
        refreshContent();
        this.undoBar.setVisibility(View.VISIBLE);
        this.undoDeadline = SystemClock.elapsedRealtime() + UNDO_WINDOW_MS;
        this.handler.removeCallbacks(this.undoTimeout);
        this.handler.postDelayed(this.undoTimeout, UNDO_WINDOW_MS);
    }

    @Override
    protected void initializeSettings() {
    }

    @Override
    protected SettingsStyle createStyle() {
        this.style = new SettingsStyle(this);
        return this.style;
    }

    @Override
    protected SettingsRows createRows(app.hxreborn.extension.shared.patchesmenu.SettingsStyle style) {
        this.rows = new SettingsRows(this, this.style, this::refreshStatus);
        return this.rows;
    }

    @Override
    protected View createScreen() {
        final FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(SettingsStyle.SCREEN_BACKGROUND);
        root.setFitsSystemWindows(true);
        root.addView(super.createScreen(),
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(undoBar(), undoBarParams());
        return root;
    }

    @Override
    @TargetApi(Build.VERSION_CODES.S_V2)
    @SuppressLint("UseRequiresApi")
    protected View createContent() {
        this.shownSwitches.clear();
        this.rowsWithoutSwitch = 0;
        this.backupRow = null;
        final SectionCards<BeRealSection> cards = new SectionCards<>(this, BeRealSection.class);
        addPostingRows(cards);
        addFriendsRows(cards);
        addFeedRows(cards);
        addPrivacyRows(cards);
        if (UpdatePrompts.isPatchIncluded()) {
            addAlwaysOnRow(cards.card(BeRealSection.UPDATES), PatchSettings.UPDATE_PROMPTS, "ic_arrow_up_circle_fill",
                    UpdatePrompts.patchName(), UpdatePrompts.patchDescription());
        }

        final LinearLayout content = new ColumnLayout(this, this.style.dp(SettingsStyle.CONTENT_MAX_DP));
        content.setPadding(0, 0, 0, this.style.dp(UNDO_BAR_SPACE_DP));
        this.status = statusLine();
        refreshStatus();
        content.addView(this.status);
        content.addView(createSectionedContent(cards.sections(), this::confirmUndoableReset));
        final FrameLayout centered = new FrameLayout(this);
        centered.addView(content, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL));
        return centered;
    }

    private void addPostingRows(SectionCards<BeRealSection> cards) {
        addSwitch(cards, BeRealSection.POSTING, BeRealSwitch.GALLERY_PHOTOS);
        if (CustomLocation.isPatchIncluded()) {
            addLocationRows(cards.card(BeRealSection.POSTING));
        }
        if (RetakeCount.isPatchIncluded()) {
            addRetakeRow(cards.card(BeRealSection.POSTING));
        }
        addSwitch(cards, BeRealSection.POSTING, BeRealSwitch.LATE_FLAG);
        if (NotificationCamera.isPatchIncluded()) {
            addAlwaysOnRow(cards.card(BeRealSection.POSTING), PatchSettings.NOTIFICATION_CAMERA, "ic_camera",
                    NotificationCamera.patchName(), NotificationCamera.patchDescription());
        }
    }

    private void addFriendsRows(SectionCards<BeRealSection> cards) {
        addSwitch(cards, BeRealSection.FRIENDS, BeRealSwitch.FRIENDS_POSTS);
        addSwitch(cards, BeRealSection.FRIENDS, BeRealSwitch.FRIENDS_DOWNLOAD);
        addSwitch(cards, BeRealSection.FRIENDS, BeRealSwitch.DOWNLOAD_WATERMARK);
        if (DownloadFolder.isPatchIncluded()) {
            addFolderRows(cards.card(BeRealSection.FRIENDS));
        }
        if (MemoriesBackup.isPatchIncluded()) {
            addBackupRow(cards.card(BeRealSection.FRIENDS));
        }
    }

    private void addFeedRows(SectionCards<BeRealSection> cards) {
        if (SponsoredPosts.isPatchIncluded()) {
            addAlwaysOnRow(cards.card(BeRealSection.FEED), PatchSettings.SPONSORED_POSTS, "ic_grid_view",
                    SponsoredPosts.patchName(), SponsoredPosts.patchDescription());
        }
        addSwitch(cards, BeRealSection.FEED, BeRealSwitch.FRIEND_SUGGESTIONS);
        addSwitch(cards, BeRealSection.FEED, BeRealSwitch.STREAK_PROMPTS);
        addSwitch(cards, BeRealSection.FEED, BeRealSwitch.PROMOTIONS);
        if (YearlyRecap.isPatchIncluded()) {
            addAlwaysOnRow(cards.card(BeRealSection.FEED), PatchSettings.YEARLY_RECAP, "ic_calendar",
                    YearlyRecap.patchName(), YearlyRecap.patchDescription());
        }
        addSwitch(cards, BeRealSection.FEED, BeRealSwitch.FRIENDS_OF_FRIENDS_PROMPTS);
        addSwitch(cards, BeRealSection.FEED, BeRealSwitch.LATE_LABEL);
        addSwitch(cards, BeRealSection.FEED, BeRealSwitch.BEFAKE_HEADER);
        addSwitch(cards, BeRealSection.FEED, BeRealSwitch.FRIENDS_OF_FRIENDS_TAB);
    }

    private void addPrivacyRows(SectionCards<BeRealSection> cards) {
        addSwitch(cards, BeRealSection.PRIVACY, BeRealSwitch.VIEW_RECEIPTS);
        addSwitch(cards, BeRealSection.PRIVACY, BeRealSwitch.TYPING_INDICATOR);
        if (DataCollection.isPatchIncluded()) {
            addAlwaysOnRow(cards.card(BeRealSection.PRIVACY), PatchSettings.DATA_COLLECTION, "ic_lock_shield",
                    DataCollection.patchName(), DataCollection.patchDescription());
        }
        if (ContactsPermission.isPatchIncluded()) {
            addAlwaysOnRow(cards.card(BeRealSection.PRIVACY), PatchSettings.CONTACTS_PERMISSION,
                    "ic_person_crop_rectangle", ContactsPermission.patchName(), ContactsPermission.patchDescription());
        }
        if (CloneApp.isPatchIncluded()) {
            addAlwaysOnRow(cards.card(BeRealSection.PRIVACY), PatchSettings.CLONE_APP, "ic_document_on_document",
                    CloneApp.patchName(), CloneApp.patchDescription());
        }
    }

    private void addSwitch(SectionCards<BeRealSection> cards, BeRealSection section, BeRealSwitch patchSwitch) {
        if (cards.addSwitch(section, patchSwitch) != null) {
            this.shownSwitches.add(patchSwitch.setting);
        }
    }

    private void addAlwaysOnRow(LinearLayout card, String key, String iconName, String title, String description) {
        this.rows.alwaysOnRow(card, key, iconName, title, description);
        this.rowsWithoutSwitch++;
    }

    @TargetApi(Build.VERSION_CODES.S_V2)
    @SuppressLint("UseRequiresApi")
    private void addLocationRows(LinearLayout card) {
        final BooleanSetting enabled = PatchSettings.CUSTOM_LOCATION;
        final LocationRows location = new LocationRows(this, this.style,
                setting(PatchSettings.LOCATION_LATITUDE.key, RestartPolicy.LIVE,
                        () -> new ArrayList<>(Arrays.asList(PatchSettings.LOCATION_LATITUDE.get(),
                                PatchSettings.LOCATION_LONGITUDE.get(), PatchSettings.LOCATION_LABEL.get()))));
        final LinearLayout row = this.rows.patchSwitchRow(card, "ic_location_fill", CustomLocation.patchName(),
                CustomLocation.patchDescription(), enabled.get(),
                setting(enabled.key, RestartPolicy.LIVE, enabled::get), (checked) -> {
                    enabled.save(checked);
                    location.refresh();
                });
        final LinearLayout group = this.rows.addPanel(card, row, location.build(row));
        group.post(() -> group.setLayoutTransition(new LayoutTransition()));
        this.shownSwitches.add(enabled);
    }

    private void addRetakeRow(LinearLayout card) {
        final BooleanSetting enabled = PatchSettings.CUSTOM_RETAKE_COUNT;
        this.rows.patchSwitchRow(card, retakeIconId(), RetakeCount.patchName(), RetakeCount.patchDescription(),
                enabled.get(), setting(enabled.key, RestartPolicy.LIVE, enabled::get), enabled::save);
        this.shownSwitches.add(enabled);
    }

    private static int retakeIconId() {
        return 0;
    }

    private void addFolderRows(LinearLayout card) {
        final View row = this.rows.patchRow(card, PatchSettings.DOWNLOAD_FOLDER.key, "ic_folder", "Download folder",
                "Saves downloaded BeReals to this folder");
        final RestartSetting change = setting(PatchSettings.DOWNLOAD_FOLDER.key, RestartPolicy.LIVE,
                PatchSettings.DOWNLOAD_FOLDER::get);
        this.rows.addPanel(card, row, new FolderMenu(this, this.style, this).build(change));
        this.rowsWithoutSwitch++;
    }

    private void addBackupRow(LinearLayout card) {
        this.backupRow = this.rows.actionRow(card, PatchSettings.MEMORIES_BACKUP, "ic_tray_fill",
                MemoriesBackup.patchName(), "", () -> MemoriesBackup.start(this));
        this.rowsWithoutSwitch++;
        showBackupSummary();
    }

    private void showBackupSummary() {
        final String summary = MemoriesBackup.summary();
        RowLabels.of(this.backupRow).describe(summary, summary);
    }

    private TextView statusLine() {
        final TextView view = this.style.text("", SettingsStyle.SECTION_SP, SettingsStyle.SECONDARY_TEXT,
                this.style.fonts.regular);
        view.setGravity(Gravity.CENTER);
        view.setPadding(0, this.style.dp(STATUS_PADDING_DP), 0, this.style.dp(STATUS_PADDING_DP));
        return view;
    }

    private void refreshStatus() {
        final boolean[] states = new boolean[this.shownSwitches.size()];
        for (int index = 0; index < states.length; index++) {
            states[index] = this.shownSwitches.get(index).get();
        }
        final int applied = this.rowsWithoutSwitch + states.length;
        final int on = PatchSummary.countOn(this.rowsWithoutSwitch, states);
        final String text = PatchSummary.status(on, applied - on, applied);
        final SpannableString spanned = new SpannableString(text);
        for (int index = 0; index < text.length(); index++) {
            if (Character.isDigit(text.charAt(index))) {
                spanned.setSpan(new ForegroundColorSpan(SettingsStyle.PRIMARY_TEXT), index, index + 1,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        this.status.setText(spanned);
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
        return "BeReal must restart to apply the change";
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
        refreshContent();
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
        refreshContent();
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
            this.undoSnapshot.restore(this);
            this.undoSnapshot = null;
            refreshContent();
        }
    }

    private View undoBar() {
        final LinearLayout bar = new ColumnLayout(this,
                this.style.dp(SettingsStyle.CONTENT_MAX_DP - 2 * SettingsStyle.SCREEN_INSET_DP));
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackground(this.style.rounded(SettingsStyle.FIELD_SURFACE, SettingsStyle.FIELD_RADIUS_DP));
        bar.setPadding(this.style.dp(16), 0, 0, 0);
        bar.setVisibility((this.undoSnapshot != null) ? View.VISIBLE : View.GONE);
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

}
