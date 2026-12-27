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
package app.hxreborn.extension.netanalyzer.patchesmenu;

import java.util.AbstractMap;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.widget.TextView;

import app.hxreborn.extension.netanalyzer.ui.HostPalette;
import app.hxreborn.extension.netanalyzer.ui.HostScreenActivity;
import app.hxreborn.extension.netanalyzer.ui.MaterialIcons;
import app.hxreborn.extension.netanalyzer.ui.VectorIcon;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@TargetApi(29)
final class PatchesMenuStyle extends SettingsStyle {

    private static final float TITLE_SIZE_SP = 16f;

    private static final float HEADLINE_MIN_SIZE_SP = 22f;

    private static final List<Map.Entry<String, String>> MENU_ICONS = Collections
        .unmodifiableList(Arrays.asList(icon("Bonjour Browser", MaterialIcons.LAN),
                icon("Channel Usage", MaterialIcons.WIFI_CHANNEL), icon("LAN Scan History", MaterialIcons.HISTORY),
                icon("UPnP Browser", MaterialIcons.ROUTER), icon("Ping Statistics", MaterialIcons.NETWORK_PING),
                icon("Speed Test", MaterialIcons.SPEED), icon("Tools History", MaterialIcons.MANAGE_HISTORY),
                icon("Visual Traceroute", MaterialIcons.ROUTE), icon("Common Ports", MaterialIcons.SETTINGS_ETHERNET),
                icon("Settings", MaterialIcons.SETTINGS_OUTLINED), icon("Tool Options", MaterialIcons.TUNE)));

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
        if (sizeSp >= HEADLINE_MIN_SIZE_SP) {
            return super.text(value, sizeSp, color, typeface);
        }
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

}
