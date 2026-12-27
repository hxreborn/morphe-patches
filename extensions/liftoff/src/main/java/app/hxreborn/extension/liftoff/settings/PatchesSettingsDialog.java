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
package app.hxreborn.extension.liftoff.settings;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.liftoff.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.MenuConfirmation;
import app.hxreborn.extension.shared.patchesmenu.MenuRestart;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;

@SuppressWarnings({ "deprecation", "NullableProblems" })
final class PatchesSettingsDialog extends PatchesSettingsDialogBase implements View.OnAttachStateChangeListener {

    private static final int CONFIRMATION_WIDTH_DP = 320;

    private static final int CONFIRMATION_PADDING_DP = 24;

    private static final int CONFIRMATION_GAP_DP = 16;

    private static final int CONFIRMATION_RADIUS_DP = 28;

    private static final int CONFIRMATION_BOTTOM_PADDING_DP = 12;

    private final Activity activity;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final Dialog dialog;

    private final ScrollView scroll;

    private Dialog confirmationDialog;

    PatchesSettingsDialog(Activity activity, TextView template) {
        super(activity, createMenuDialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar));
        this.activity = activity;
        configureRestart("Liftoff must restart to apply the change", PatchSettings.LOG_TAG, this::restartApp);
        this.style = new SettingsStyle(activity, template);
        this.rows = new SettingsRows(activity, this.style);
        this.dialog = dialog();
        this.scroll = new ScrollView(activity);
        this.dialog.setOwnerActivity(activity);
        this.dialog.setOnDismissListener((dismissed) -> {
            this.activity.getWindow().getDecorView().removeOnAttachStateChangeListener(this);
            if (this.confirmationDialog != null) {
                this.confirmationDialog.dismiss();
            }
        });
    }

    @SuppressWarnings("DataFlowIssue")
    void show() {
        View root = createLargeTitleScreen(PatchesMenu.SETTINGS_ROW_TITLE, this.scroll);
        refreshContent(this.scroll);
        root.setBackgroundColor(this.style.screenBackground);
        root.setOnApplyWindowInsetsListener(PatchesSettingsDialog::applySystemBarInsets);
        this.dialog.setContentView(root);
        styleWindow(this.dialog.getWindow());
        this.activity.getWindow().getDecorView().addOnAttachStateChangeListener(this);
        this.dialog.show();
        this.dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    @Override
    protected View createContent() {
        SectionCards<LiftoffSection> cards = new SectionCards<>(this, LiftoffSection.class);
        for (LiftoffSwitch patchSwitch : LiftoffSwitch.values()) {
            cards.addSwitch(LiftoffSection.FEATURES, patchSwitch);
        }
        return createSectionedContent(cards.sections(), () -> confirmReset(PatchSettings::resetToDefaults));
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
        confirmation.setOwnerActivity(this.activity);
        confirmation.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout panel = new LinearLayout(this.activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        int padding = this.style.dp(CONFIRMATION_PADDING_DP);
        panel.setPadding(padding, padding, padding, this.style.dp(CONFIRMATION_BOTTOM_PADDING_DP));
        panel.setBackground(this.style.rounded(this.style.cardSurface, CONFIRMATION_RADIUS_DP));
        panel.addView(this.style.text(prompt.title, SettingsStyle.TITLE_SP, this.style.primaryText, this.style.medium));
        TextView body = this.style.text(prompt.message, SettingsStyle.MESSAGE_SP, this.style.secondaryText, null);
        body.setPadding(0, this.style.dp(CONFIRMATION_GAP_DP), 0, padding);
        panel.addView(body);
        LinearLayout buttons = new LinearLayout(this.activity);
        buttons.setGravity(Gravity.END);
        buttons.addView(this.style.textButton(prompt.cancelLabel, (view) -> {
            confirmation.dismiss();
            prompt.cancel();
        }));
        buttons.addView(this.style.textButton(prompt.confirmLabel, (view) -> {
            confirmation.dismiss();
            prompt.confirm();
        }));
        panel.addView(buttons, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        confirmation.setContentView(panel);
        confirmation.show();
        Window window = confirmation.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int availableWidth = this.activity.getWindow().getDecorView().getWidth();
            if (availableWidth <= 0) {
                availableWidth = this.activity.getResources().getDisplayMetrics().widthPixels;
            }
            window.setLayout(Math.min(this.style.dp(CONFIRMATION_WIDTH_DP), availableWidth),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        observeConfirmation(confirmation, prompt);
    }

    private void observeConfirmation(Dialog confirmation, MenuConfirmation prompt) {
        this.confirmationDialog = confirmation;
        confirmation.setOnDismissListener((dismissed) -> {
            prompt.dismissed();
            if (this.confirmationDialog == confirmation) {
                this.confirmationDialog = null;
            }
        });
    }

    private void restartApp() {
        MenuRestart.restart(this.activity, this.activity.getSharedPreferences(PatchSettings.PREFERENCES_NAME,
                android.content.Context.MODE_PRIVATE), PatchSettings.LOG_TAG);
    }

    private void styleWindow(Window window) {
        if (window == null) {
            return;
        }
        window.setBackgroundDrawable(new ColorDrawable(this.style.screenBackground));
        window.setStatusBarColor(this.style.screenBackground);
        window.setNavigationBarColor(this.style.screenBackground);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            int lightBars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            window.getInsetsController().setSystemBarsAppearance(this.style.dark ? 0 : lightBars, lightBars);
            return;
        }
        int lightBars = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            lightBars |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        View decor = window.getDecorView();
        int otherFlags = decor.getSystemUiVisibility() & ~lightBars;
        decor.setSystemUiVisibility(this.style.dark ? otherFlags : otherFlags | lightBars);
    }

    @Override
    public void onViewAttachedToWindow(View view) {
    }

    @Override
    public void onViewDetachedFromWindow(View view) {
        this.dialog.dismiss();
    }

    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

}
