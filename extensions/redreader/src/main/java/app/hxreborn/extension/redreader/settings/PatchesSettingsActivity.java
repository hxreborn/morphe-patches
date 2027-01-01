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
package app.hxreborn.extension.redreader.settings;

import java.util.Arrays;
import java.util.Collection;

import android.app.AlertDialog;
import android.content.Intent;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;

import app.hxreborn.extension.redreader.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    private static final int EDITOR_MIN_LINES = 4;

    private static final int EDITOR_MAX_LINES = 12;

    private static final String RESET_ALSO_DELETES = "Also deletes your filter rules";

    private SettingsStyle style;

    private void editRules(FilterRow row, RestartSetting change) {
        EditText input = new EditText(this);
        input.setText(PatchSettings.value(row.field));
        input.setTextColor(this.style.primaryText);
        input.setMinLines(EDITOR_MIN_LINES);
        input.setMaxLines(EDITOR_MAX_LINES);
        input.setGravity(Gravity.TOP);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setHint("One rule per line. Use /expression/ for regex");
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        content.setPadding(inset, 0, inset, 0);
        content.addView(this.style.text(row.note + " Refresh the feed after saving", SettingsStyle.BODY_SP,
                this.style.secondaryText, null));
        content.addView(input);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(row.title)
            .setView(content)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null)
            .create();
        dialog.setOnShowListener((shown) -> {
            MaterialDialogStyle.apply(dialog, this.style);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener((view) -> {
                String value = input.getText().toString();
                try {
                    PatchSettings.save(row.field, value);
                    dialog.dismiss();
                    change.changed();
                } catch (IllegalArgumentException ex) {
                    input.setError(ex.getMessage());
                }
            });
        });
        dialog.show();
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
    protected boolean resetToDefaults() {
        PatchSettings.resetToDefaults();
        return true;
    }

    @Override
    protected String resetAlsoDeletes() {
        return RESET_ALSO_DELETES;
    }

    @Override
    protected String logTag() {
        return PatchSettings.LOG_TAG;
    }

    @Override
    protected String restartMessage() {
        return "RedReader must restart to apply the change";
    }

    @Override
    protected View createContent() {
        SectionCards<RedreaderSection> cards = new SectionCards<>(this, RedreaderSection.class);
        for (FilterRow row : FilterRow.values()) {
            addFilterRow(cards.card(RedreaderSection.FEED), row);
        }
        return createSectionedContent(cards.sections(), this::confirmReset);
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return Arrays.asList(filterPostsName(), fixLoginName());
    }

    private static String filterPostsName() {
        return null;
    }

    private static String fixLoginName() {
        return null;
    }

    private void addFilterRow(LinearLayout card, FilterRow row) {
        RestartSetting setting = setting(row.field.key(), RestartPolicy.LIVE, () -> PatchSettings.value(row.field));
        rows().pageRow(card, setting.key(), row.iconName, row.title, row.description, () -> editRules(row, setting));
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
