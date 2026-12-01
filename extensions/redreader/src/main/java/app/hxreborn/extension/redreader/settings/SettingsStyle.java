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
package app.hxreborn.extension.redreader.settings;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.util.Log;
import android.util.TypedValue;

import app.hxreborn.extension.redreader.PatchSettings;

final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    private static final int SURFACE_BRIGHTNESS_THRESHOLD = 384;

    private static final float SURFACE_TONE = 0.10f;

    private static final int RIPPLE_ALPHA_MASK = 0x33FFFFFF;

    private static final String MEDIUM_FONT_FAMILY = "sans-serif-medium";

    SettingsStyle(Context context) {
        this(context, color(context, android.R.attr.textColorPrimary, Color.WHITE),
                color(context, android.R.attr.textColorSecondary, Color.GRAY),
                color(context, android.R.attr.colorBackground, Color.BLACK));
    }

    private SettingsStyle(Context context, int text, int secondary, int background) {
        super(context,
                Color.red(background) + Color.green(background) + Color.blue(background) < SURFACE_BRIGHTNESS_THRESHOLD,
                background, tonalSurface(background, text), secondary & RIPPLE_ALPHA_MASK, text, secondary,
                color(context, accentAttribute(), text), secondary & RIPPLE_ALPHA_MASK,
                Typeface.create(MEDIUM_FONT_FAMILY, Typeface.NORMAL));
    }

    @Override
    protected int backIconResource() {
        return backIconDrawable();
    }

    static int backIconDrawable() {
        return 0;
    }

    static int accentAttribute() {
        return 0;
    }

    @SuppressWarnings("deprecation")
    private static int color(Context context, int attribute, int fallback) {
        TypedValue value = new TypedValue();
        if (!context.getTheme().resolveAttribute(attribute, value, true)) {
            Log.w(PatchSettings.LOG_TAG, "Theme colour attribute is missing");
            return fallback;
        }
        return (value.resourceId != 0) ? context.getResources().getColor(value.resourceId) : value.data;
    }

    private static int tonalSurface(int background, int text) {
        return Color.rgb(mix(Color.red(background), Color.red(text)), mix(Color.green(background), Color.green(text)),
                mix(Color.blue(background), Color.blue(text)));
    }

    private static int mix(int from, int to) {
        return Math.round(from + (to - from) * SURFACE_TONE);
    }

}
