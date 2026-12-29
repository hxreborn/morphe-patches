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
package app.hxreborn.extension.arcplayer.brightness;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Resources;
import android.os.PowerManager;
import android.provider.Settings;

@SuppressWarnings("unused")
public final class SystemBrightness {

    private static final int HOST_MAXIMUM = 255;

    private static final int UNKNOWN_BRIGHTNESS = -1;

    private static final float DEFAULT_WINDOW_BRIGHTNESS = 0.5f;

    private static final String SETTING_MAXIMUM_RESOURCE = "config_screenBrightnessSettingMaximum";

    private static final String FULL_BRIGHTNESS_FIELD = "BRIGHTNESS_ON";

    private SystemBrightness() {
    }

    public static float toWindowBrightness(Context context) {
        final int brightness = Settings.System.getInt(context.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS,
                UNKNOWN_BRIGHTNESS);
        return toWindowBrightness(toHostScale(context, brightness));
    }

    static float toWindowBrightness(int hostBrightness) {
        if (hostBrightness < 0 || hostBrightness > HOST_MAXIMUM) {
            return DEFAULT_WINDOW_BRIGHTNESS;
        }
        return Math.max(0, hostBrightness - 1) / (HOST_MAXIMUM - 1f);
    }

    public static int toHostScale(Context context, int brightness) {
        return toHostScale(brightness, fullBrightness(), settingMaximum(context.getResources()));
    }

    static int toHostScale(int brightness, int fullBrightness, int settingMaximum) {
        final boolean storesHigherLevels = Math.max(brightness, fullBrightness) > HOST_MAXIMUM;
        final int maximum = (fullBrightness > HOST_MAXIMUM) ? fullBrightness : settingMaximum;
        if (!storesHigherLevels || brightness > maximum) {
            return brightness;
        }
        return Math.round(1 + (brightness - 1) * (HOST_MAXIMUM - 1f) / (maximum - 1));
    }

    @SuppressLint("DiscouragedPrivateApi")
    private static int fullBrightness() {
        try {
            return PowerManager.class.getDeclaredField(FULL_BRIGHTNESS_FIELD).getInt(null);
        } catch (ReflectiveOperationException ex) {
            return HOST_MAXIMUM;
        }
    }

    private static int settingMaximum(Resources resources) {
        final int id = resources.getIdentifier(SETTING_MAXIMUM_RESOURCE, "integer", "android");
        return (id != 0) ? resources.getInteger(id) : HOST_MAXIMUM;
    }

}
