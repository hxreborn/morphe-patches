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
package app.hxreborn.extension.netanalyzer.patchesmenu;

import java.util.AbstractMap;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.netanalyzer.ui.HostPalette;
import app.hxreborn.extension.netanalyzer.ui.HostScreenActivity;
import app.hxreborn.extension.netanalyzer.ui.MaterialIcons;
import app.hxreborn.extension.netanalyzer.ui.VectorIcon;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@TargetApi(29)
final class PatchesMenuStyle extends SettingsStyle {

    private static final int TOOLBAR_INSET_DP = 4;

    private static final float TITLE_SIZE_SP = 16f;

    private static final List<Map.Entry<String, String>> MENU_ICONS = Collections.unmodifiableList(Arrays.asList(
            icon("Bonjour Browser", MaterialIcons.LAN), icon("Channel Usage", MaterialIcons.WIFI_CHANNEL),
            icon("LAN Scan History", MaterialIcons.HISTORY), icon("UPnP Browser", MaterialIcons.ROUTER),
            icon("Ping Statistics", MaterialIcons.NETWORK_PING), icon("Speed Test", MaterialIcons.SPEED),
            icon("Tools History", MaterialIcons.MANAGE_HISTORY), icon("Visual Traceroute", MaterialIcons.ROUTE),
            icon("Common Ports", MaterialIcons.SETTINGS_ETHERNET), icon("Settings", MaterialIcons.SETTINGS_OUTLINED),
            icon("Tool Options", MaterialIcons.TUNE), icon("lan", MaterialIcons.LAN),
            icon("wifi_channel", MaterialIcons.WIFI_CHANNEL), icon("history", MaterialIcons.HISTORY),
            icon("router", MaterialIcons.ROUTER), icon("network_ping", MaterialIcons.NETWORK_PING),
            icon("speed", MaterialIcons.SPEED), icon("manage_history", MaterialIcons.MANAGE_HISTORY),
            icon("route", MaterialIcons.ROUTE), icon("settings_ethernet", MaterialIcons.SETTINGS_ETHERNET),
            icon("settings", MaterialIcons.SETTINGS_OUTLINED), icon("tune", MaterialIcons.TUNE),
            icon("share", MaterialIcons.SHARE), icon("dns", MaterialIcons.DNS), icon("public", MaterialIcons.PUBLIC),
            icon("info", MaterialIcons.INFO), icon("extension", MaterialIcons.EXTENSION),
            icon("label", MaterialIcons.LABEL), icon("graphic_eq", MaterialIcons.GRAPHIC_EQ)));

    final HostPalette palette;

    private final Context context;

    PatchesMenuStyle(Context context, HostPalette palette) {
        super(context, palette.dark, palette.bar, palette.background, palette.divider, palette.keyText,
                palette.onSurfaceVariant, palette.accent, HostScreenActivity.withAlpha(palette.keyText, 0.12f),
                Typeface.DEFAULT);
        this.context = context;
        this.palette = palette;
    }

    @Override
    public TextView text(String value, float sizeSp, int color, Typeface typeface) {
        HostScreenActivity.TextStyle textStyle = (sizeSp >= TITLE_SIZE_SP) ? HostScreenActivity.BODY_LARGE
                : (typeface != null) ? HostScreenActivity.TITLE_SMALL : HostScreenActivity.BODY_MEDIUM;
        return hostText(this.context, value, textStyle, color);
    }

    @Override
    public int iconResource(String title) {
        for (int index = 0; index < MENU_ICONS.size(); index++) {
            if (MENU_ICONS.get(index).getKey().equals(title)) {
                return index + 1;
            }
        }
        return 0;
    }

    @Override
    public Drawable hostIcon(int identifier, int tint) {
        return (identifier != 0) ? new VectorIcon(MENU_ICONS.get(identifier - 1).getValue(), tint) : null;
    }

    @Override
    public Drawable backIcon(int tint) {
        return new VectorIcon(MaterialIcons.BACK, tint);
    }

    @Override
    protected int backIconResource() {
        return android.R.drawable.ic_media_previous;
    }

    private static Map.Entry<String, String> icon(String title, String pathData) {
        return new AbstractMap.SimpleImmutableEntry<>(title, pathData);
    }

    TextView hostText(Context context, String label, HostScreenActivity.TextStyle textStyle, int color) {
        TextView view = new TextView(context);
        view.setText(label);
        view.setTextColor(color);
        textStyle.applyTo(view);
        return view;
    }

    LinearLayout toolbar(Activity activity) {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(this.palette.bar);
        bar.setPaddingRelative(0, 0, dp(TOOLBAR_INSET_DP), 0);
        ImageButton back = new ImageButton(activity);
        back.setImageDrawable(new InsetDrawable(new VectorIcon(MaterialIcons.BACK, this.palette.title),
                (dp(BACK_TOUCH_TARGET_DP) - dp(ICON_DP)) / 2));
        back.setScaleType(ImageView.ScaleType.FIT_XY);
        back.setPadding(0, 0, 0, 0);
        back.setBackground(new RippleDrawable(
                ColorStateList.valueOf(HostScreenActivity.withAlpha(this.palette.keyText, 0.12f)), null, null));
        back.setContentDescription("Back");
        back.setOnClickListener((view) -> activity.finish());
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(dp(BACK_TOUCH_TARGET_DP),
                dp(BACK_TOUCH_TARGET_DP));
        backParams.setMarginStart(dp(TOOLBAR_INSET_DP));
        bar.addView(back, backParams);
        TextView title = hostText(activity, "hxreborn patches", HostScreenActivity.TITLE_LARGE, this.palette.title);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT,
                1f);
        titleParams.setMarginStart(dp(TOOLBAR_INSET_DP));
        bar.addView(title, titleParams);
        return bar;
    }

}
