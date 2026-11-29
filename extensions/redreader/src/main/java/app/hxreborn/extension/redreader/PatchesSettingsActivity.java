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
package app.hxreborn.extension.redreader;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import app.hxreborn.extension.shared.patchesmenu.PatchesMenuText;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsPanel;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    private static final int BACK_ICON_INSET_DP = 12;

    private static final int EDITOR_MIN_LINES = 4;

    private static final int EDITOR_MAX_LINES = 12;

    private SettingsStyle style;

    private SettingsRows rows;

    @SuppressWarnings("deprecation")
    @Override
    protected View createScreen() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setMinimumHeight(this.style.dp(SettingsStyle.APP_BAR_HEIGHT_DP));
        ImageView back = new ImageView(this);
        back.setImageDrawable(this.style.backIcon());
        int backInset = this.style.dp(BACK_ICON_INSET_DP);
        back.setPadding(backInset, backInset, backInset, backInset);
        back.setContentDescription("Back");
        back.setBackground(this.style.ripple());
        back.setFocusable(true);
        back.setOnClickListener((view) -> finish());
        bar.addView(back, new LinearLayout.LayoutParams(this.style.dp(SettingsStyle.TOUCH_TARGET_DP),
                this.style.dp(SettingsStyle.TOUCH_TARGET_DP)));
        bar.addView(this.style.text("hxreborn patches", SettingsStyle.TITLE_SP, this.style.text));
        ScrollView scroll = new ScrollView(this);
        scroll.addView(createContent());
        return new PatchesSettingsPanel(this, this.style.background, bar, scroll).createContent();
    }

    private void editRules(String title, String key, RestartSetting change) {
        EditText input = new EditText(this);
        input.setText(PatchSettings.value(key));
        input.setTextColor(this.style.text);
        input.setMinLines(EDITOR_MIN_LINES);
        input.setMaxLines(EDITOR_MAX_LINES);
        input.setGravity(Gravity.TOP);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setHint("One rule per line. Use /expression/ for regex.");
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int inset = this.style.dp(SettingsStyle.INSET_DP);
        content.setPadding(inset, 0, inset, 0);
        content.addView(
                this.style.text("Matches ignore case. Subreddit names match exactly. Refresh the feed after saving.",
                        SettingsStyle.SUMMARY_SP, this.style.secondary));
        content.addView(input);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(title)
            .setView(content)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null)
            .create();
        dialog.setOnShowListener((shown) -> {
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setAllCaps(false);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setAllCaps(false);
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
    protected AlertDialog showDialog(AlertDialog.Builder builder) {
        AlertDialog dialog = builder.create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setAllCaps(false);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setAllCaps(false);
        return dialog;
    }

    private String hostAppVersion() {
        try {
            String version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            return (version != null) ? version : "";
        } catch (PackageManager.NameNotFoundException ex) {
            Log.w(PatchSettings.LOG_TAG, "App version lookup failed");
            return "";
        }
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
        int inset = this.style.dp(SettingsStyle.INSET_DP);
        column.setPadding(inset, 0, inset, inset);
        this.rows.section(column, "Feed");
        LinearLayout filters = this.rows.card(column);
        this.rows.choiceRow(filters, "Title keywords", "Filters posts with matching title words.",
                setting(PatchSettings.TITLES_KEY, RestartPolicy.LIVE,
                        () -> PatchSettings.value(PatchSettings.TITLES_KEY)),
                (change) -> editRules("Title keywords", PatchSettings.TITLES_KEY, change));
        this.rows.choiceRow(filters, "Subreddit filters", "Filters posts from matching subreddits.",
                setting(PatchSettings.SUBREDDITS_KEY, RestartPolicy.LIVE,
                        () -> PatchSettings.value(PatchSettings.SUBREDDITS_KEY)),
                (change) -> editRules("Subreddit filters", PatchSettings.SUBREDDITS_KEY, change));
        this.rows.choiceRow(filters, "Post flair filters", "Filters posts with matching flair text.",
                setting(PatchSettings.FLAIRS_KEY, RestartPolicy.LIVE,
                        () -> PatchSettings.value(PatchSettings.FLAIRS_KEY)),
                (change) -> editRules("Post flair filters", PatchSettings.FLAIRS_KEY, change));
        this.rows.section(column, "About");
        LinearLayout about = this.rows.card(column);
        this.rows.row(about, "Reset to defaults", PatchesMenuText.RESET_DESCRIPTION, this::confirmReset);
        this.rows.row(about, "App version", hostAppVersion(), null);
        this.rows.row(about, "Patch bundle", BuildConfig.BUNDLE_VERSION, null);
        this.rows.section(column, "Applied patches");
        LinearLayout applied = this.rows.card(column);
        this.rows.row(applied, "Filter posts", "Filters posts by title, subreddit or flair.", null);
        return column;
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
