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
package app.hxreborn.extension.vpnsuper.settings;

import java.util.Collection;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.AppliedPatchNames;
import app.hxreborn.extension.shared.patchesmenu.MenuRestart;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;
import app.hxreborn.extension.vpnsuper.PatchSettings;

final class PatchesSettingsDialog extends PatchesSettingsDialogBase {

    private static final int CONFIRMATION_MAX_WIDTH_DP = 360;

    private static final int CONFIRMATION_SIDE_MARGIN_DP = 24;

    private final Activity activity;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final Dialog dialog;

    private final ScrollView scroll;

    PatchesSettingsDialog(Activity activity) {
        this(activity, new SettingsStyle(activity));
    }

    private PatchesSettingsDialog(Activity activity, SettingsStyle style) {
        this(activity, style, new SettingsRows(activity, style));
    }

    private PatchesSettingsDialog(Activity activity, SettingsStyle style, SettingsRows rows) {
        super(activity, createMenuDialog(activity, 0));
        this.activity = activity;
        configureRestart(activity.getApplicationInfo().loadLabel(activity.getPackageManager())
                + " must restart to apply the change", PatchSettings.LOG_TAG, this::restartApp);
        this.style = style;
        this.rows = rows;
        this.dialog = dialog();
        this.dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.scroll = new ScrollView(activity);
    }

    void show() {
        View screen = createLargeTitleScreen(PatchesMenu.SETTINGS_ROW_TITLE, this.scroll);
        screen.setBackgroundColor(this.style.screenBackground);
        screen.setOnApplyWindowInsetsListener(PatchesSettingsDialog::applySystemBarInsets);
        refreshContent(this.scroll);
        this.dialog.setContentView(screen);
        Window window = this.dialog.getWindow();
        if (window != null) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            styleWindow(window);
        }
        this.dialog.show();
    }

    @Override
    protected View createContent() {
        SectionCards<SettingSection> cards = new SectionCards<>(this, SettingSection.class);
        for (PatchToggle toggle : PatchToggle.values()) {
            cards.addSwitch(SettingSection.NOTIFICATION, toggle);
        }
        return createSectionedContent(cards.sections(),
                () -> confirmReset(() -> PatchSettings.resetToDefaults(this.activity)));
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
    protected Collection<String> extraAppliedPatchNames() {
        return AppliedPatchNames.of(AppliedPatches.keys(), AppliedPatches::name);
    }

    @Override
    protected void styleConfirmation(AlertDialog confirmation) {
        super.styleConfirmation(confirmation);
        Window window = confirmation.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(this.style.rounded(this.style.cardSurface, SettingsStyle.CARD_RADIUS_DP));
            int available = this.activity.getResources().getDisplayMetrics().widthPixels
                    - 2 * this.style.dp(CONFIRMATION_SIDE_MARGIN_DP);
            window.setLayout(Math.min(this.style.dp(CONFIRMATION_MAX_WIDTH_DP), available),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            styleConfirmationText(window.getDecorView());
        }
    }

    private void styleConfirmationText(View view) {
        if (view instanceof TextView) {
            ((TextView) view).setTextColor(this.style.primaryText);
            ((TextView) view).setTypeface(this.style.regular);
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                styleConfirmationText(group.getChildAt(index));
            }
        }
    }

    private void restartApp() {
        MenuRestart.restart(this.activity, this.activity.getSharedPreferences(PatchSettings.PREFERENCES_NAME,
                android.content.Context.MODE_PRIVATE), PatchSettings.LOG_TAG);
    }

    @SuppressWarnings("deprecation")
    private void styleWindow(Window window) {
        window.setBackgroundDrawable(new ColorDrawable(this.style.screenBackground));
        window.setStatusBarColor(this.style.screenBackground);
        window.setNavigationBarColor(this.style.screenBackground);
        window.getDecorView().setSystemUiVisibility(this.activity.getWindow().getDecorView().getSystemUiVisibility());
    }

    @SuppressWarnings("deprecation")
    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

}
