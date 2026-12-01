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
package app.hxreborn.extension.readera.settings;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.widget.Switch;

import app.hxreborn.extension.readera.theme.AccentColor;
import app.hxreborn.extension.readera.theme.AppTheme;

public final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    static final float BAR_TITLE_SP = 20f;

    static final float ROW_TITLE_SP = 16f;

    static final float BODY_SP = 13f;

    static final int SCREEN_INSET_DP = 12;

    static final int CARD_RADIUS_DP = 8;

    private static final String ICON_PREFIX = "hx_readera_ic_";

    private static final int SWITCH_WIDTH_DP = 52;

    private static final int TOUCH_TARGET_DP = 48;

    private static final int APP_BAR_BACKGROUND = 0xFF005C75;

    private static final int SCREEN_BACKGROUND = 0xFF051E25;

    private static final int CARD_SURFACE = 0xFF1C3239;

    private static final int MENU_SURFACE = 0xFF2A4149;

    private static final int DIVIDER = 0x1FFFFFFF;

    private static final int SECONDARY_TEXT = 0xFFB5BCBE;

    private static final int RIPPLE = 0x33FFFFFF;

    private static final int AMOLED_APP_BAR_BACKGROUND = 0xFF0B0B0B;

    private static final int AMOLED_SCREEN_BACKGROUND = Color.BLACK;

    private static final int AMOLED_CARD_SURFACE = 0xFF171717;

    private static final int AMOLED_MENU_SURFACE = 0xFF262626;

    private static final int AMOLED_SECONDARY_TEXT = 0xFFBDBDBD;

    final int appBarBackground;

    final int menuSurface;

    private final Context context;

    public SettingsStyle(Context context) {
        this(context, AppTheme.amoledApplied());
    }

    private SettingsStyle(Context context, boolean amoled) {
        super(context, true, amoled ? AMOLED_SCREEN_BACKGROUND : SCREEN_BACKGROUND,
                amoled ? AMOLED_CARD_SURFACE : CARD_SURFACE, DIVIDER, Color.WHITE,
                amoled ? AMOLED_SECONDARY_TEXT : SECONDARY_TEXT, AccentColor.menuAccent(), RIPPLE,
                Typeface.create("sans-serif-medium", Typeface.NORMAL));
        this.context = context;
        this.appBarBackground = amoled ? AMOLED_APP_BAR_BACKGROUND : APP_BAR_BACKGROUND;
        this.menuSurface = amoled ? AMOLED_MENU_SURFACE : MENU_SURFACE;
    }

    @Override
    @SuppressLint("DiscouragedApi")
    public int iconResource(String name) {
        return this.context.getResources().getIdentifier(ICON_PREFIX + name, "drawable", this.context.getPackageName());
    }

    Drawable icon(String name, int tint) {
        Drawable icon = ownedDrawable(name);
        icon.setTint(tint);
        return icon;
    }

    @Override
    public Drawable backIcon(int tint) {
        return icon("back", tint);
    }

    @Override
    protected int backIconResource() {
        return this.context.getResources().getIdentifier("hx_readera_back", "drawable", this.context.getPackageName());
    }

    void styleSwitch(Switch control) {
        control.setThumbDrawable(ownedDrawable("switch_thumb"));
        control.setTrackDrawable(ownedDrawable("switch_track"));
        control.setSwitchMinWidth(dp(SWITCH_WIDTH_DP));
        control.setMinimumHeight(dp(TOUCH_TARGET_DP));
        control.setThumbTintList(null);
        control.setTrackTintList(null);
        control.setSplitTrack(false);
        control.refreshDrawableState();
    }

    @SuppressLint("DiscouragedApi")
    @SuppressWarnings("DataFlowIssue")
    private Drawable ownedDrawable(String name) {
        int resource = this.context.getResources()
            .getIdentifier("hx_readera_" + name.toLowerCase(java.util.Locale.ROOT), "drawable",
                    this.context.getPackageName());
        return this.context.getDrawable(resource).mutate();
    }

}
