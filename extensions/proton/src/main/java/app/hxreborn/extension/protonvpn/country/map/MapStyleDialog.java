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
package app.hxreborn.extension.protonvpn.country.map;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;

import app.hxreborn.extension.proton.accent.AccentColor;
import app.hxreborn.extension.proton.settings.PatchesDialog;
import app.hxreborn.extension.proton.theme.PatchesTheme;
import app.hxreborn.extension.protonvpn.country.VpnCountry;
import app.hxreborn.extension.protonvpn.country.map.world.MapColors;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

public final class MapStyleDialog {

    public static final String TITLE = "Map while disconnected";

    private static final String CONNECTED_NOTE = "You also see it while connected, because the VPN country is hidden.";

    private static final int PREVIEW_HEIGHT_DP = 200;

    private static final int PREVIEW_RADIUS_DP = 16;

    private static final int GAP_DP = 12;

    private static final int ROW_MIN_HEIGHT_DP = 48;

    private static final int LABEL_SP = 16;

    private static final int BUTTON_SP = 14;

    private static final int NOTE_SP = 14;

    private static final int BORDER_ALPHA = 0x80;

    private final Activity activity;

    private final Runnable onChanged;

    private final int surfaceColor;

    private final int textColor;

    private final int weakTextColor;

    private final int accentColor;

    private final MapPreview preview;

    private MapStyle selected = MapStyle.current();

    private MapStyleDialog(Activity activity, Runnable onChanged) {
        this.activity = activity;
        this.onChanged = onChanged;
        this.surfaceColor = PatchesTheme.backgroundSecondary(activity);
        this.textColor = PatchesTheme.textNorm(activity);
        this.weakTextColor = PatchesTheme.textWeak(activity);
        this.accentColor = AccentColor.getAccentColor(PatchesTheme.isDark(this.surfaceColor));
        this.preview = new MapPreview(activity, previewColors(), this.selected, dp(PREVIEW_RADIUS_DP));
    }

    public static void show(Activity activity, Runnable onChanged) {
        if (!activity.isFinishing() && !activity.isDestroyed()) {
            new MapStyleDialog(activity, onChanged).open();
        }
    }

    private MapColors previewColors() {
        final int border = PatchesTheme.compositeOver(SettingsStyle.colorWithAlpha(this.weakTextColor, BORDER_ALPHA),
                this.surfaceColor);
        return new MapColors(PatchesTheme.backgroundNorm(this.activity), this.surfaceColor, border, border);
    }

    private void open() {
        final LinearLayout surface = PatchesDialog.createContentLayout(this.activity);
        surface.addView(PatchesDialog.createTitle(this.activity, TITLE));
        if (VpnCountry.isHidden()) {
            surface.addView(PatchesDialog.createTextView(this.activity, CONNECTED_NOTE, NOTE_SP, this.weakTextColor),
                    belowGap(ViewGroup.LayoutParams.WRAP_CONTENT, 0f));
        }

        final LinearLayout content = new LinearLayout(this.activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.addView(this.preview,
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(PREVIEW_HEIGHT_DP)));
        final RadioGroup options = new RadioGroup(this.activity);
        for (MapStyle style : MapStyle.values()) {
            options.addView(option(style));
        }
        options.check(this.selected.ordinal());
        options.setOnCheckedChangeListener((ignored, id) -> {
            this.selected = MapStyle.values()[id];
            this.preview.show(this.selected);
        });
        content.addView(options);
        final ScrollView scroll = new ScrollView(this.activity);
        scroll.addView(content);
        surface.addView(scroll, belowGap(0, 1f));

        final Dialog dialog = PatchesDialog.createDialog(this.activity, surface);
        final LinearLayout actions = PatchesDialog.createButtonRow(this.activity);
        actions.addView(PatchesDialog.configureActionButton(this.activity,
                PatchesDialog.createTextView(this.activity, "Cancel", BUTTON_SP, this.weakTextColor), dialog::dismiss));
        actions.addView(PatchesDialog.configureActionButton(this.activity,
                PatchesDialog.createTextView(this.activity, "Apply", BUTTON_SP, this.accentColor), () -> {
                    dialog.dismiss();
                    if (this.selected != MapStyle.current()) {
                        MapStyle.select(this.selected);
                        this.onChanged.run();
                    }
                }));
        surface.addView(actions, belowGap(ViewGroup.LayoutParams.WRAP_CONTENT, 0f));
        dialog.show();
    }

    private RadioButton option(MapStyle style) {
        final RadioButton option = new RadioButton(this.activity);
        option.setId(style.ordinal());
        option.setText(style.getLabel());
        option.setTextColor(this.textColor);
        option.setTextSize(LABEL_SP);
        option.setGravity(Gravity.CENTER_VERTICAL);
        option.setMinimumHeight(dp(ROW_MIN_HEIGHT_DP));
        option.setPaddingRelative(dp(GAP_DP), 0, 0, 0);
        option.setButtonTintList(ColorStateList.valueOf(this.accentColor));
        option.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return option;
    }

    private LinearLayout.LayoutParams belowGap(int height, float weight) {
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                height, weight);
        params.topMargin = dp(GAP_DP);
        return params;
    }

    private int dp(int value) {
        return PatchesTheme.dpToPx(this.activity, value);
    }

}
