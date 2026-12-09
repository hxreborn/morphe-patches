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
package app.hxreborn.extension.patreon.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.Log;
import android.view.Gravity;
import android.widget.Switch;

import app.hxreborn.extension.patreon.PatchSettings;

final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    private static final int DARK_SCREEN_BACKGROUND = 0xFF121212;

    private static final int DARK_CARD_SURFACE = 0xFF1E1E1E;

    private static final int LIGHT_CARD_SURFACE = 0xFFF3F3F3;

    private static final int DARK_DIVIDER = 0xFF2C2C2C;

    private static final int LIGHT_DIVIDER = 0xFFE2E2E2;

    private static final int LIGHT_PRIMARY_TEXT = 0xFF121212;

    private static final int DARK_SECONDARY_TEXT = 0xFFBFBFBF;

    private static final int LIGHT_SECONDARY_TEXT = 0xFF5C5C5C;

    private static final int DARK_SWITCH_ON_THUMB = 0xFF0D0D0D;

    private static final int DARK_SWITCH_OFF_TRACK = 0xFF2C2C2C;

    private static final int LIGHT_SWITCH_OFF_TRACK = 0xFFE2E2E2;

    private static final int DARK_SWITCH_OFF_THUMB = 0xFF9A9A9A;

    private static final int LIGHT_SWITCH_OFF_THUMB = 0xFF767676;

    private static final int DARK_RIPPLE = 0x33FFFFFF;

    private static final int LIGHT_RIPPLE = 0x1F000000;

    private static final String PATREON_PREFERENCES = "com.patreon.android.model.shared.PREFS";

    private static final String PATREON_THEME_KEY = PATREON_PREFERENCES + "+APP_THEME_SELECTION";

    private static final int PATREON_THEME_LIGHT = 1;

    private static final int PATREON_THEME_DARK = 2;

    private static final int SWITCH_ICON_DP = 16;

    private static final String SWITCH_THUMB = "hx_patreon_switch_thumb";

    private static final String SWITCH_TRACK = "hx_patreon_switch_track";

    private static final String SWITCH_TRACK_DECORATION = "hx_patreon_switch_track_decoration";

    private static final String SWITCH_CHECK = "hx_patreon_switch_check";

    private final int switchOnThumb;

    private final int switchOffTrack;

    private final int switchOffThumb;

    private final Context context;

    SettingsStyle(Context context) {
        this(context, isPatreonDark(context));
    }

    private SettingsStyle(Context context, boolean dark) {
        super(context, dark, dark ? DARK_SCREEN_BACKGROUND : Color.WHITE, dark ? DARK_CARD_SURFACE : LIGHT_CARD_SURFACE,
                dark ? DARK_DIVIDER : LIGHT_DIVIDER, dark ? Color.WHITE : LIGHT_PRIMARY_TEXT,
                dark ? DARK_SECONDARY_TEXT : LIGHT_SECONDARY_TEXT, dark ? Color.WHITE : LIGHT_PRIMARY_TEXT,
                dark ? DARK_RIPPLE : LIGHT_RIPPLE, Typeface.create("sans-serif-medium", Typeface.NORMAL));
        this.context = context;
        this.switchOnThumb = this.dark ? DARK_SWITCH_ON_THUMB : Color.WHITE;
        this.switchOffTrack = this.dark ? DARK_SWITCH_OFF_TRACK : LIGHT_SWITCH_OFF_TRACK;
        this.switchOffThumb = this.dark ? DARK_SWITCH_OFF_THUMB : LIGHT_SWITCH_OFF_THUMB;
    }

    @Override
    protected int backIconResource() {
        return backIconDrawable();
    }

    static int backIconDrawable() {
        return 0;
    }

    int switchResource(String name) {
        return iconResource(name);
    }

    @SuppressWarnings("DataFlowIssue")
    void styleSwitch(Switch control) {
        Drawable thumbShape = hostDrawable(switchResource(SWITCH_THUMB));
        Drawable trackShape = hostDrawable(switchResource(SWITCH_TRACK));
        Drawable trackOutline = hostDrawable(switchResource(SWITCH_TRACK_DECORATION));
        Drawable checkIcon = hostDrawable(switchResource(SWITCH_CHECK));
        thumbShape.setTintList(checkedTint(this.switchOnThumb, this.switchOffThumb));
        trackShape.setTintList(checkedTint(this.primaryText, this.switchOffTrack));
        trackOutline.setTintList(checkedTint(Color.TRANSPARENT, this.switchOffThumb));
        StateListDrawable icon = new StateListDrawable();
        icon.addState(new int[] { android.R.attr.state_checked }, checkIcon);
        icon.setTint(this.primaryText);

        int inset = thumbShape.getIntrinsicWidth() - trackShape.getIntrinsicWidth() / 2;
        LayerDrawable thumb = new LayerDrawable(new Drawable[] { thumbShape, icon });
        thumb.setLayerInset(0, -inset, 0, -inset, 0);
        thumb.setLayerInset(1, -inset, 0, -inset, 0);
        thumb.setLayerGravity(1, Gravity.CENTER);
        thumb.setLayerSize(1, dp(SWITCH_ICON_DP), dp(SWITCH_ICON_DP));
        LayerDrawable track = new LayerDrawable(new Drawable[] { trackShape, trackOutline });
        track.setPadding(inset, 0, inset, 0);

        control.setSplitTrack(false);
        control.setThumbDrawable(thumb);
        control.setTrackDrawable(track);
    }

    private Drawable hostDrawable(int identifier) {
        Drawable drawable = this.context.getDrawable(identifier);
        return (drawable != null) ? drawable.mutate() : null;
    }

    private static ColorStateList checkedTint(int checked, int unchecked) {
        return new ColorStateList(new int[][] { { android.R.attr.state_checked }, {} },
                new int[] { checked, unchecked });
    }

    private static boolean isPatreonDark(Context context) {
        int theme;
        try {
            SharedPreferences preferences = context.getSharedPreferences(PATREON_PREFERENCES, Context.MODE_PRIVATE);
            theme = preferences.getInt(PATREON_THEME_KEY, 0);
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Reading preference " + PATREON_THEME_KEY + " failed", ex);
            theme = 0;
        }
        if (theme == PATREON_THEME_DARK) {
            return true;
        }
        if (theme == PATREON_THEME_LIGHT) {
            return false;
        }
        int nightMode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return nightMode == Configuration.UI_MODE_NIGHT_YES;
    }

}
