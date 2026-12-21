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
package app.hxreborn.extension.pepper.settings;

import java.util.Collection;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import app.hxreborn.extension.pepper.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.AppliedPatchNames;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuConfirmation;
import app.hxreborn.extension.shared.patchesmenu.MenuRestart;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SettingValue;

final class PatchesSettingsDialog extends PatchesSettingsDialogBase {

    private static final String SECTION_TITLE = "Appearance";

    private static final String FEED_SECTION_TITLE = "Feed";

    private static final String ALERTS_SECTION_TITLE = "Alerts";

    private static final String MARK_ALERTS_READ_ICON = "hx_pepper_ic_done_all";

    private static final String ACCENT_ICON = "hx_pepper_ic_accent";

    private static final String ACCENT_TITLE = "Accent colour";

    private static final String ACCENT_DESCRIPTION = "Uses your system palette for the app accent";

    private static final String ACCENT_UNSUPPORTED = "Requires Android 12 or later";

    private static final int SCREEN_INSET_DP = 16;

    private static final float DISABLED_ALPHA = 0.5f;

    private final Activity activity;

    private final PatchesSettingsStyle style;

    private final PatchesSettingsRows rows;

    private final ScrollView scroll;

    PatchesSettingsDialog(Activity activity) {
        super(activity, createMenuDialog(activity, menuTheme(activity)));
        this.activity = activity;
        this.style = new PatchesSettingsStyle(activity);
        this.rows = new PatchesSettingsRows(activity, this.style);
        this.scroll = new ScrollView(activity);
        this.scroll.setClipToPadding(false);
        configureRestart(null, PatchSettings.LOG_TAG,
                () -> MenuRestart.restart(activity, PatchSettings.preferences(activity), PatchSettings.LOG_TAG));
    }

    private static int menuTheme(Activity activity) {
        return isNight(activity) ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar;
    }

    private static boolean isNight(Activity activity) {
        return (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    void show() {
        Dialog dialog = dialog();
        View screen = createLargeTitleScreen(PatchesMenu.TITLE, this.scroll);
        refreshContent(this.scroll);
        int pageColor = this.style.screenBackground;
        screen.setBackgroundColor(pageColor);
        screen.setOnApplyWindowInsetsListener(this::applyInsets);
        dialog.setContentView(screen);
        Window window = dialog.getWindow();
        window.setStatusBarColor(pageColor);
        window.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.setNavigationBarContrastEnforced(false);
        }
        if (!this.style.dark) {
            int flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            window.getDecorView().setSystemUiVisibility(flags);
        }
        dialog.show();
    }

    private WindowInsets applyInsets(View screen, WindowInsets insets) {
        screen.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), 0);
        this.scroll.setPadding(0, 0, 0, insets.getSystemWindowInsetBottom());
        return insets;
    }

    @Override
    protected View createContent() {
        LinearLayout column = new LinearLayout(this.activity);
        column.setOrientation(LinearLayout.VERTICAL);
        int inset = this.style.dp(SCREEN_INSET_DP);
        column.setPaddingRelative(inset, 0, inset, inset);
        LinearLayout appearance = this.rows.card();
        if (AppliedPatches.name(AppliedPatches.MATERIAL_YOU_ACCENT) != null) {
            addAccentRow(appearance);
        }
        addCardDensityRow(appearance, this, () -> refreshContent(this.scroll));
        for (RuntimePatch patch : RuntimePatch.values()) {
            addRuntimePatchRow(appearance, patch);
        }
        addSection(column, SECTION_TITLE, appearance);
        LinearLayout feed = this.rows.card();
        addFilterDealsRow(feed, this, () -> refreshContent(this.scroll));
        addSection(column, FEED_SECTION_TITLE, feed);
        LinearLayout alerts = this.rows.card();
        addMarkAlertsReadRow(alerts);
        addSection(column, ALERTS_SECTION_TITLE, alerts);
        addNavigationSection(column, this);
        if (column.getChildCount() > 0) {
            addResetButton(column);
        }
        this.rows.addAboutSection(column, aboutRows());
        return column;
    }

    @Override
    public PatchesSettingsStyle style() {
        return this.style;
    }

    @Override
    public PatchesSettingsRows rows() {
        return this.rows;
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return AppliedPatchNames.of(AppliedPatches.keys(), AppliedPatches::name);
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() != 0) {
            column.addView(this.rows.sectionHeader(title));
            column.addView(card);
        }
    }

    private static void addCardDensityRow(LinearLayout card, PatchesSettingsDialogBase menu, Runnable refreshMenu) {
    }

    private static void addFilterDealsRow(LinearLayout card, PatchesSettingsDialogBase menu, Runnable refreshMenu) {
    }

    private static void addNavigationSection(LinearLayout column, PatchesSettingsDialogBase menu) {
    }

    private void addResetButton(LinearLayout column) {
        column.addView(
                this.rows.resetButton(() -> confirm(MenuConfirmation.reset(this.activity, this::resetToDefaults))));
    }

    @Override
    protected void styleConfirmation(AlertDialog confirmation) {
        MaterialDialogStyle.apply(confirmation, this.style);
    }

    private void resetToDefaults() {
        if (!PatchSettings.resetToDefaults(this.activity)) {
            Toast.makeText(this.activity, "Couldn't save settings. Try again", Toast.LENGTH_SHORT).show();
            return;
        }
        refreshContent(this.scroll);
        requestRestartIfPending();
    }

    private void addAccentRow(LinearLayout card) {
        boolean supported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
        RestartSetting accent = setting(PatchSettings.MATERIAL_YOU, RestartPolicy.REQUIRED,
                () -> PatchSettings.materialYou(this.activity));
        String patchName = AppliedPatches.name(AppliedPatches.MATERIAL_YOU_ACCENT);
        if (supported) {
            this.rows.patchStates().trackSwitch(patchName, accent);
        } else {
            this.rows.patchStates().report(patchName, false);
        }
        LinearLayout row = this.rows.switchRow(card, ACCENT_ICON, ACCENT_TITLE,
                supported ? ACCENT_DESCRIPTION : ACCENT_UNSUPPORTED,
                supported && PatchSettings.materialYou(this.activity), accent, (checked) -> {
                    boolean previous = PatchSettings.materialYou(this.activity);
                    if (!PatchSettings.setMaterialYou(this.activity, checked)) {
                        PatchSettings.setMaterialYou(this.activity, previous);
                        Toast.makeText(this.activity, "Couldn't save settings. Try again", Toast.LENGTH_SHORT).show();
                        card.removeAllViews();
                        addAccentRow(card);
                    }
                });
        if (!supported) {
            row.setEnabled(false);
            row.setAlpha(DISABLED_ALPHA);
            for (int index = 0; index < row.getChildCount(); index++) {
                row.getChildAt(index).setEnabled(false);
            }
        }
    }

    private void addMarkAlertsReadRow(LinearLayout card) {
        addPatchSwitchRow(card, AppliedPatches.MARK_ALERTS_READ_ON_OPEN, PatchSettings.MARK_ALERTS_READ_ON_OPEN,
                MARK_ALERTS_READ_ICON, RestartPolicy.LIVE, () -> PatchSettings.markAlertsReadOnOpen(this.activity));
    }

    private void addRuntimePatchRow(LinearLayout card, RuntimePatch patch) {
        addPatchSwitchRow(card, patch.appliedKey, patch.preferenceKey, patch.iconName, RestartPolicy.REQUIRED,
                () -> PatchSettings.isEnabled(this.activity, patch.preferenceKey));
    }

    private void addPatchSwitchRow(LinearLayout card, String appliedKey, String preferenceKey, String iconName,
            RestartPolicy policy, SettingValue value) {
        String patchName = AppliedPatches.name(appliedKey);
        if (patchName == null) {
            return;
        }
        RestartSetting setting = setting(preferenceKey, policy, value);
        this.rows.patchSwitchRow(card, iconName, patchName, AppliedPatches.description(appliedKey),
                Boolean.TRUE.equals(value.read()), setting, (checked) -> {
                    if (!PatchSettings.setEnabled(this.activity, preferenceKey, checked)) {
                        Toast.makeText(this.activity, "Couldn't save settings. Try again", Toast.LENGTH_SHORT).show();
                        refreshContent(this.scroll);
                    }
                });
    }

}
