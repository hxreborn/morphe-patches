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
package app.hxreborn.extension.deepseek.theme;

import java.util.ArrayList;
import java.util.List;

import android.content.Context;
import android.content.res.Resources;
import android.os.Build;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;

enum AccentPreset {

    STOCK_BLUE("stock_blue", "Stock blue", 0),

    VIOLET("violet", "Violet", 0x7C4DFF),

    TEAL("teal", "Teal", 0x00796B),

    GREEN("green", "Green", 0x2E7D32),

    ORANGE("orange", "Orange", 0xCC4100),

    RED("red", "Red", 0xD32F2F),

    PINK("pink", "Pink", 0xC2185B),

    GRAPHITE("graphite", "Graphite", 0x546E7A),

    MATERIAL_YOU("material_you", "Material You", -1);

    static final int SYSTEM_COLORS_MIN_SDK = Build.VERSION_CODES.S;

    private static final long OPAQUE = 0xFF000000L;

    private static final int RGB_MASK = 0xFFFFFF;

    private static final String LABEL_PREFIX = "hx_deepseek_accent_";

    private final String id;

    private final String label;

    private final int rgb;

    AccentPreset(String id, String label, int rgb) {
        this.id = id;
        this.label = label;
        this.rgb = rgb;
    }

    static List<AccentPreset> available(int sdk) {
        List<AccentPreset> presets = new ArrayList<>();
        for (AccentPreset preset : values()) {
            if (!preset.usesSystemColors() || sdk >= SYSTEM_COLORS_MIN_SDK) {
                presets.add(preset);
            }
        }
        return presets;
    }

    static AccentPreset fromId(String id, int sdk) {
        for (AccentPreset preset : available(sdk)) {
            if (preset.id.equals(id)) {
                return preset;
            }
        }
        return STOCK_BLUE;
    }

    static AccentPreset saved() {
        return fromId(PatchSettings.text(PatchSettings.ACCENT_COLOR), Build.VERSION.SDK_INT);
    }

    static AccentPreset active() {
        return fromId(PatchSettings.accentColor(), Build.VERSION.SDK_INT);
    }

    String id() {
        return this.id;
    }

    String label() {
        return this.label;
    }

    String labelResource() {
        return LABEL_PREFIX + this.id;
    }

    int rgb() {
        return this.rgb;
    }

    boolean isStock() {
        return this == STOCK_BLUE;
    }

    boolean usesSystemColors() {
        return this == MATERIAL_YOU;
    }

    long recolor(long argb) {
        if (isStock()) {
            return argb;
        }
        if (usesSystemColors()) {
            return systemRecolor(argb, PatchSettings.applicationContext(), Build.VERSION.SDK_INT);
        }
        return AccentColors.remap(argb, this.rgb);
    }

    static long systemRecolor(long argb, Context context, int sdk) {
        int tone = AccentColors.systemTone(argb);
        if (tone == 0 || context == null || sdk < SYSTEM_COLORS_MIN_SDK) {
            return argb;
        }
        try {
            return OPAQUE | (context.getColor(tone) & RGB_MASK);
        } catch (Resources.NotFoundException ex) {
            Log.w(PatchSettings.LOG_TAG, "System accent color is missing, keeping the stock accent", ex);
            return argb;
        }
    }

}
