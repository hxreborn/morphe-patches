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
package app.hxreborn.extension.protonvpn.wifi;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;

import app.hxreborn.extension.proton.accent.AccentColor;
import app.hxreborn.extension.proton.settings.PatchesDialog;
import app.hxreborn.extension.proton.theme.PatchesTheme;

final class WifiConnectDialog {

    private static final int LABEL_SP = 16;

    private static final int BODY_SP = 14;

    private static final int BUTTON_SP = 14;

    private static final int ROW_MIN_HEIGHT_DP = 48;

    private static final int GAP_DP = 12;

    private final Activity activity;

    private final Runnable onChanged;

    private final WifiConnectStrings strings;

    private final int textNormColor;

    private final int textWeakColor;

    private final int accentColor;

    private Dialog dialog;

    private WifiConnectDialog(Activity activity, Runnable onChanged) {
        this.activity = activity;
        this.onChanged = onChanged;
        this.strings = new WifiConnectStrings(activity);
        this.textNormColor = PatchesTheme.textNorm(activity);
        this.textWeakColor = PatchesTheme.textWeak(activity);
        this.accentColor = AccentColor.getAccentColor(PatchesTheme.isDark(PatchesTheme.backgroundSecondary(activity)));
    }

    static void show(Activity activity, Runnable onChanged) {
        if (!activity.isFinishing() && !activity.isDestroyed()) {
            new WifiConnectDialog(activity, onChanged).open();
        }
    }

    private void open() {
        final LinearLayout surface = PatchesDialog.createContentLayout(this.activity);
        surface.addView(PatchesDialog.createTitle(this.activity, this.strings.title()));
        surface.addView(PatchesDialog.createTextView(this.activity, this.strings.hint(), BODY_SP, this.textWeakColor),
                belowGap());

        final LinearLayout options = new LinearLayout(this.activity);
        options.setOrientation(LinearLayout.VERTICAL);
        for (WifiConnectMode mode : WifiConnectMode.values()) {
            if (mode.isAvailable()) {
                options.addView(option(mode));
            }
        }
        final ScrollView scroll = new ScrollView(this.activity);
        scroll.addView(options);
        final LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scrollParams.topMargin = PatchesTheme.dpToPx(this.activity, GAP_DP);
        surface.addView(scroll, scrollParams);

        this.dialog = PatchesDialog.createDialog(this.activity, surface);
        final LinearLayout actions = PatchesDialog.createButtonRow(this.activity);
        actions.addView(PatchesDialog.configureActionButton(this.activity,
                PatchesDialog.createTextView(this.activity, this.strings.cancel(), BUTTON_SP, this.textWeakColor),
                this.dialog::dismiss));
        surface.addView(actions, belowGap());
        this.dialog.show();
    }

    private View option(WifiConnectMode mode) {
        final RadioButton option = new RadioButton(this.activity);
        option.setText(this.strings.mode(mode));
        option.setTextColor(this.textNormColor);
        option.setTextSize(LABEL_SP);
        option.setGravity(Gravity.CENTER_VERTICAL);
        option.setMinimumHeight(PatchesTheme.dpToPx(this.activity, ROW_MIN_HEIGHT_DP));
        option.setPaddingRelative(PatchesTheme.dpToPx(this.activity, GAP_DP), 0, 0, 0);
        option.setButtonTintList(ColorStateList.valueOf(this.accentColor));
        option.setChecked(mode == WifiConnect.mode());
        option.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        option.setOnClickListener((ignored) -> choose(mode));
        return option;
    }

    private void choose(WifiConnectMode mode) {
        this.dialog.dismiss();
        if (mode != WifiConnect.mode()) {
            WifiConnect.setMode(mode);
            this.onChanged.run();
        }
    }

    private LinearLayout.LayoutParams belowGap() {
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = PatchesTheme.dpToPx(this.activity, GAP_DP);
        return params;
    }

}
