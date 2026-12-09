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
package app.hxreborn.extension.localsend.settings;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.util.Log;

import app.hxreborn.extension.localsend.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class MenuPalette {

    private static final String FLUTTER_PREFERENCES = "FlutterSharedPreferences";

    private static final String COLOR_MODE_KEY = "flutter.ls_color";

    private static final String CUSTOM_COLOR_KEY = "flutter.ls_custom_color";

    private static final String THEME_KEY = "flutter.ls_theme";

    private static final String LIGHT_THEME = "light";

    private static final String DARK_THEME = "dark";

    private static final int HEX_RADIX = 16;

    private static final int OPAQUE = 0xFF000000;

    private static final int DARK_SCREEN_BACKGROUND = 0xFF121212;

    private static final int LIGHT_SCREEN_BACKGROUND = 0xFFF6F6F6;

    private static final int DARK_CARD_SURFACE = 0xFF1E1E1E;

    private static final int LIGHT_CARD_SURFACE = 0xFFEBEBEE;

    private static final int DARK_DIVIDER = 0xFF2C2C2C;

    private static final int LIGHT_DIVIDER = 0xFFE2E2E2;

    private static final int LIGHT_PRIMARY_TEXT = 0xFF121212;

    private static final int DARK_SECONDARY_TEXT = 0xFFBFBFBF;

    private static final int LIGHT_SECONDARY_TEXT = 0xFF5C5C5C;

    private static final int DARK_TEAL_ACCENT = 0xFF4DB6AC;

    private static final int LIGHT_TEAL_ACCENT = 0xFF00796B;

    private static final int YARU_ACCENT = 0xFFE95420;

    private static final double MIN_ACCENT_CONTRAST = 3.0;

    private static final int ACCENT_BLEND_STEPS = 10;

    final boolean dark;

    final int screenBackground;

    final int cardSurface;

    final int divider;

    final int primaryText;

    final int secondaryText;

    final int accent;

    private MenuPalette(boolean dark, int screenBackground, int cardSurface, int divider, int primaryText,
            int secondaryText, int accent) {
        this.dark = dark;
        this.screenBackground = screenBackground;
        this.cardSurface = cardSurface;
        this.divider = divider;
        this.primaryText = primaryText;
        this.secondaryText = secondaryText;
        this.accent = accent;
    }

    static MenuPalette read(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(FLUTTER_PREFERENCES, Context.MODE_PRIVATE);
        ColorMode mode = ColorMode.fromName(preferences.getString(COLOR_MODE_KEY, null));
        boolean dynamicColors = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
        boolean dark = mode == ColorMode.OLED || isDark(context, preferences.getString(THEME_KEY, null));
        switch (mode) {
            case SYSTEM:
            case OLED:
                MenuPalette system = dynamicColors ? dynamic(context, dark) : neutral(dark, tealAccent(dark));
                return (mode == ColorMode.OLED) ? system.withBlackScreen() : system;
            case YARU:
                return neutral(dark, YARU_ACCENT);
            case CUSTOM:
                return neutral(dark, customAccent(preferences.getString(CUSTOM_COLOR_KEY, null), dark));
            default:
                return neutral(dark, tealAccent(dark));
        }
    }

    private static boolean isDark(Context context, String theme) {
        if (LIGHT_THEME.equals(theme)) {
            return false;
        }
        if (DARK_THEME.equals(theme)) {
            return true;
        }
        return (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int tealAccent(boolean dark) {
        return dark ? DARK_TEAL_ACCENT : LIGHT_TEAL_ACCENT;
    }

    private static int customAccent(String hex, boolean dark) {
        if (hex == null) {
            return tealAccent(dark);
        }
        int seed;
        try {
            seed = OPAQUE | Integer.parseInt(hex, HEX_RADIX);
        } catch (NumberFormatException ex) {
            Log.w(PatchSettings.LOG_TAG, "Custom color setting is not a hex color", ex);
            return tealAccent(dark);
        }
        int surface = dark ? DARK_CARD_SURFACE : LIGHT_CARD_SURFACE;
        int target = dark ? Color.WHITE : Color.BLACK;
        int accent = seed;
        for (int step = 1; step <= ACCENT_BLEND_STEPS
                && SettingsStyle.contrastRatio(accent, surface) < MIN_ACCENT_CONTRAST; step++) {
            accent = SettingsStyle.blend(seed, target, step / (float) ACCENT_BLEND_STEPS);
        }
        return accent;
    }

    private static MenuPalette neutral(boolean dark, int accent) {
        return new MenuPalette(dark, dark ? DARK_SCREEN_BACKGROUND : LIGHT_SCREEN_BACKGROUND,
                dark ? DARK_CARD_SURFACE : LIGHT_CARD_SURFACE, dark ? DARK_DIVIDER : LIGHT_DIVIDER,
                dark ? Color.WHITE : LIGHT_PRIMARY_TEXT, dark ? DARK_SECONDARY_TEXT : LIGHT_SECONDARY_TEXT, accent);
    }

    @TargetApi(Build.VERSION_CODES.S)
    private static MenuPalette dynamic(Context context, boolean dark) {
        if (dark) {
            return new MenuPalette(true, context.getColor(android.R.color.system_neutral1_900),
                    context.getColor(android.R.color.system_neutral1_800),
                    context.getColor(android.R.color.system_neutral1_700),
                    context.getColor(android.R.color.system_neutral1_50),
                    context.getColor(android.R.color.system_neutral2_200),
                    context.getColor(android.R.color.system_accent1_200));
        }
        return new MenuPalette(false, context.getColor(android.R.color.system_neutral1_10),
                context.getColor(android.R.color.system_neutral1_50),
                context.getColor(android.R.color.system_neutral1_100),
                context.getColor(android.R.color.system_neutral1_900),
                context.getColor(android.R.color.system_neutral2_700),
                context.getColor(android.R.color.system_accent1_600));
    }

    private MenuPalette withBlackScreen() {
        return new MenuPalette(this.dark, Color.BLACK, this.screenBackground, this.cardSurface, this.primaryText,
                this.secondaryText, this.accent);
    }

}
