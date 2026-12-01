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
package app.hxreborn.extension.redreader.settings;

import android.app.AlertDialog;
import android.content.Intent;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;

import app.hxreborn.extension.redreader.BuildConfig;
import app.hxreborn.extension.redreader.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    private static final int EDITOR_MIN_LINES = 4;

    private static final int EDITOR_MAX_LINES = 12;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final String TITLE_ICON = "hx_redreader_ic_title";

    private static final String SUBREDDIT_ICON = "hx_redreader_ic_forum";

    private static final String FLAIR_ICON = "hx_redreader_ic_label";

    private static final String APP_VERSION_ICON = "hx_redreader_ic_info";

    private static final String PATCH_BUNDLE_ICON = "hx_redreader_ic_patches";

    private static final String FILTER_POSTS_ICON = "hx_redreader_ic_filter";

    private SettingsStyle style;

    private SettingsRows rows;

    private void editRules(String title, String key, RestartSetting change) {
        EditText input = new EditText(this);
        input.setText(PatchSettings.value(key));
        input.setTextColor(this.style.primaryText);
        input.setMinLines(EDITOR_MIN_LINES);
        input.setMaxLines(EDITOR_MAX_LINES);
        input.setGravity(Gravity.TOP);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setHint("One rule per line. Use /expression/ for regex.");
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        content.setPadding(inset, 0, inset, 0);
        content.addView(
                this.style.text("Matches ignore case. Subreddit names match exactly. Refresh the feed after saving.",
                        SettingsStyle.BODY_SP, this.style.secondaryText, null));
        content.addView(input);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(title)
            .setView(content)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null)
            .create();
        dialog.setOnShowListener((shown) -> {
            MaterialDialogStyle.apply(dialog, this.style);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener((view) -> {
                String value = input.getText().toString();
                try {
                    PatchSettings.save(ruleText(key, PatchSettings.TITLES_KEY, value),
                            ruleText(key, PatchSettings.SUBREDDITS_KEY, value),
                            ruleText(key, PatchSettings.FLAIRS_KEY, value));
                    dialog.dismiss();
                    change.changed();
                } catch (IllegalArgumentException ex) {
                    input.setError(ex.getMessage());
                }
            });
        });
        dialog.show();
    }

    private static String ruleText(String editedKey, String key, String editedText) {
        return key.equals(editedKey) ? editedText : PatchSettings.value(key);
    }

    @Override
    protected int settingsTheme() {
        return 0;
    }

    @Override
    protected void initializeSettings() {
        PatchSettings.initialize(this);
    }

    @Override
    protected app.hxreborn.extension.shared.patchesmenu.SettingsStyle createStyle() {
        this.style = new SettingsStyle(this);
        return this.style;
    }

    @Override
    protected app.hxreborn.extension.shared.patchesmenu.SettingsRows createRows(
            app.hxreborn.extension.shared.patchesmenu.SettingsStyle style) {
        this.rows = new SettingsRows(this, this.style);
        return this.rows;
    }

    @Override
    protected boolean resetToDefaults() {
        PatchSettings.resetToDefaults();
        return true;
    }

    @Override
    protected String logTag() {
        return PatchSettings.LOG_TAG;
    }

    @Override
    protected String restartMessage() {
        return "RedReader must restart to apply the change.";
    }

    @Override
    protected View createContent() {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        column.setPadding(inset, 0, inset, this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        LinearLayout filters = this.rows.card();
        addFilterRow(filters, TITLE_ICON, "Title keywords", "Filters posts with matching title words.",
                PatchSettings.TITLES_KEY);
        addFilterRow(filters, SUBREDDIT_ICON, "Subreddit filters", "Filters posts from matching subreddits.",
                PatchSettings.SUBREDDITS_KEY);
        addFilterRow(filters, FLAIR_ICON, "Post flair filters", "Filters posts with matching flair text.",
                PatchSettings.FLAIRS_KEY);
        column.addView(this.rows.sectionHeader("Feed"));
        column.addView(filters);
        column.addView(this.rows.resetButton(this::confirmReset));
        LinearLayout about = this.rows.card();
        this.rows.versionRows(about, APP_VERSION_ICON, PATCH_BUNDLE_ICON, BuildConfig.BUNDLE_VERSION);
        column.addView(this.rows.sectionHeader("About"));
        column.addView(about);
        LinearLayout applied = this.rows.card();
        this.rows.patchRow(applied, FILTER_POSTS_ICON, "Filter posts", "Filters posts by title, subreddit or flair.");
        column.addView(this.rows.sectionHeader("Applied patches"));
        column.addView(applied);
        return column;
    }

    private void addFilterRow(LinearLayout card, String iconName, String title, String description, String key) {
        RestartSetting setting = setting(key, RestartPolicy.LIVE, () -> PatchSettings.value(key));
        this.rows.pageRow(card, iconName, title, description, () -> editRules(title, key, setting));
    }

    @Override
    protected void styleSystemBars(Window window) {
    }

    @Override
    public int dialogTheme() {
        return 0;
    }

    @Override
    protected boolean refreshAfterReset() {
        return false;
    }

    @Override
    protected void restartApp() {
        Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
        if (launch != null) {
            startActivity(Intent.makeRestartActivityTask(launch.getComponent()));
        }
        finish();
    }

}
