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
package app.hxreborn.extension.kick.settings;

import java.util.Collection;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.ScrollView;

import app.hxreborn.extension.kick.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.AppliedPatchNames;
import app.hxreborn.extension.shared.patchesmenu.MenuRestart;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuText;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

final class PatchesSettingsDialog extends PatchesSettingsDialogBase {

    private final Activity activity;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final ScrollView scroll;

    PatchesSettingsDialog(Activity activity) {
        super(activity, createMenuDialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar));
        this.activity = activity;
        this.style = new SettingsStyle(activity);
        this.rows = new SettingsRows(activity, this.style);
        this.scroll = new ScrollView(activity);
        configureRestart(activity.getApplicationInfo().loadLabel(activity.getPackageManager())
                + " must restart to apply the change", PatchSettings.LOG_TAG, this::restartApp);
    }

    void show() {
        Dialog dialog = dialog();
        View screen = createLargeTitleScreen(PatchesMenuText.MENU_TITLE, this.scroll);
        screen.setBackgroundColor(this.style.screenBackground);
        screen.setOnApplyWindowInsetsListener(PatchesSettingsDialog::applySystemBarInsets);
        refreshContent(this.scroll);
        dialog.setContentView(screen);
        Window window = dialog.getWindow();
        if (window != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setBackgroundDrawable(new ColorDrawable(this.style.screenBackground));
            this.style.styleSystemBars(window);
        }
        dialog.show();
    }

    @Override
    protected View createContent() {
        SectionCards<SettingSection> cards = new SectionCards<>(this, SettingSection.class);
        for (PatchToggle toggle : PatchToggle.values()) {
            cards.addSwitch(SettingSection.PLAYER, toggle);
        }
        return createSectionedContent(cards.sections(), () -> confirmReset(this::resetToDefaults));
    }

    private void resetToDefaults() {
        if (!PatchSettings.resetToDefaults(this.activity)) {
            Log.w(PatchSettings.LOG_TAG, "Patch settings could not be reset");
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
    protected Collection<String> extraAppliedPatchNames() {
        return AppliedPatchNames.of(AppliedPatches.keys(), AppliedPatches::name);
    }

    @Override
    protected void styleConfirmation(AlertDialog confirmation) {
        this.style.styleDialog(confirmation);
    }

    private void restartApp() {
        MenuRestart.restart(this.activity, PatchSettings.preferences(this.activity), PatchSettings.LOG_TAG);
    }

    @SuppressWarnings("deprecation")
    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

}
