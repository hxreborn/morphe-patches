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
package app.hxreborn.extension.duolingo.settings;

import java.util.Collection;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.duolingo.PatchSettings;
import app.hxreborn.extension.duolingo.navigation.NavigationTab;
import app.hxreborn.extension.shared.patchesmenu.AppliedPatchNames;
import app.hxreborn.extension.shared.patchesmenu.MenuConfirmation;
import app.hxreborn.extension.shared.patchesmenu.MenuRestart;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;

final class PatchesSettingsDialog extends PatchesSettingsDialogBase {

    private static final int DIALOG_WIDTH_DP = 320;

    private static final int DIALOG_PADDING_DP = 24;

    private static final int DIALOG_GAP_DP = 8;

    private final Activity activity;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final Dialog dialog;

    private final ScrollView scroll;

    PatchesSettingsDialog(Activity activity) {
        super(activity, createMenuDialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar));
        this.activity = activity;
        configureRestart(null, PatchSettings.LOG_TAG, this::restartApp);
        this.style = new SettingsStyle(activity);
        this.rows = new SettingsRows(this.style);
        this.dialog = dialog();
        this.scroll = new ScrollView(activity);
    }

    void show() {
        View root = createLargeTitleScreen(PatchesMenu.SETTINGS_ROW_TITLE, this.scroll);
        refreshContent(this.scroll);
        root.setBackgroundColor(this.style.snow);
        root.setOnApplyWindowInsetsListener(PatchesSettingsDialog::applySystemBarInsets);
        this.dialog.setContentView(root);
        styleWindow(this.dialog.getWindow());
        this.dialog.show();
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return AppliedPatchNames.of(AppliedPatches.keys(), AppliedPatches::name);
    }

    @Override
    protected View createContent() {
        SectionCards<SettingSection> cards = new SectionCards<>(this, SettingSection.class);
        for (PatchSetting patchSetting : PatchSetting.values()) {
            cards.addSwitch(patchSetting.section, patchSetting);
        }
        for (NavigationTab navigationTab : NavigationTab.values()) {
            cards.addSwitch(SettingSection.NAVIGATION, navigationTab);
        }
        addAlwaysOnRow(cards.card(SettingSection.APP), "amoledDarkTheme", "hx_duolingo_ic_theme");
        addAlwaysOnRow(cards.card(SettingSection.APP), "disableTracking", "hx_duolingo_ic_tracking");
        return createSectionedContent(cards.sections(), () -> confirmReset(PatchSettings::resetToDefaults));
    }

    private void addAlwaysOnRow(LinearLayout card, String patch, String iconName) {
        if (AppliedPatches.isApplied(patch)) {
            this.rows.alwaysOnRow(card, iconName, AppliedPatches.name(patch), AppliedPatches.description(patch));
        }
    }

    @Override
    public SettingsStyle style() {
        return this.style;
    }

    @Override
    public SettingsRows rows() {
        return this.rows;
    }

    @Override
    protected void showConfirmation(MenuConfirmation prompt) {
        Dialog confirmation = new Dialog(this.activity);
        LinearLayout panel = dialogPanel(prompt.title, prompt.message);
        panel.addView(this.style.solidButton(prompt.confirmLabel, (view) -> {
            confirmation.dismiss();
            prompt.confirm();
        }), fullWidth(0));
        panel.addView(this.style.textButton(prompt.cancelLabel, (view) -> {
            confirmation.dismiss();
            prompt.cancel();
        }), fullWidth(this.style.dp(DIALOG_GAP_DP)));
        confirmation.setOnDismissListener((shown) -> prompt.dismissed());
        showDialog(confirmation, panel);
    }

    private LinearLayout dialogPanel(String title, String message) {
        LinearLayout panel = new LinearLayout(this.activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        int padding = this.style.dp(DIALOG_PADDING_DP);
        panel.setPadding(padding, padding, padding, this.style.dp(DIALOG_GAP_DP));
        panel.setBackground(this.style.outlined(this.style.snow, this.style.swan, SettingsStyle.CARD_RADIUS_DP));

        panel.addView(this.style.boldText(title, SettingsStyle.TITLE_SP, this.style.eel));
        TextView body = this.style.regularText(message, SettingsStyle.MESSAGE_SP, this.style.wolf);
        body.setPadding(0, this.style.dp(DIALOG_GAP_DP), 0, padding);
        panel.addView(body);
        return panel;
    }

    private void showDialog(Dialog dialog, LinearLayout panel) {
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(panel);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(this.style.dp(DIALOG_WIDTH_DP), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static LinearLayout.LayoutParams fullWidth(int topMargin) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = topMargin;
        return params;
    }

    private void restartApp() {
        MenuRestart.restart(this.activity, this.activity.getSharedPreferences(PatchSettings.PREFERENCES_NAME,
                android.content.Context.MODE_PRIVATE), PatchSettings.LOG_TAG);
    }

    @SuppressWarnings("deprecation")
    private void styleWindow(Window window) {
        if (window == null) {
            return;
        }
        window.setBackgroundDrawable(new ColorDrawable(this.style.snow));
        window.setStatusBarColor(this.style.snow);
        window.setNavigationBarColor(this.style.snow);
        if (!this.style.night) {
            int lightBars = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                lightBars |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            window.getDecorView().setSystemUiVisibility(lightBars);
        }
    }

    @SuppressWarnings("deprecation")
    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

}
