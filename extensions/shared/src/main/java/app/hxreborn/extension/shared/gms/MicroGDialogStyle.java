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
package app.hxreborn.extension.shared.gms;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;

import app.hxreborn.extension.shared.dimensions.Dimensions;
import app.hxreborn.extension.shared.nightmode.NightMode;

final class MicroGDialogStyle {

    private static final int CORNER_DP = 28;

    private static final int MAX_WIDTH_DP = 560;

    private static final int SCREEN_MARGIN_DP = 24;

    private static final float HEADLINE_SP = 24f;

    private static final float BODY_SP = 14f;

    private static final float LABEL_SP = 14f;

    private static final float LABEL_LETTER_SPACING = 0.00714f;

    private final Context context;

    private final boolean dark;

    MicroGDialogStyle(Context context) {
        this.context = context;
        this.dark = NightMode.isActive(context);
    }

    int theme() {
        return this.dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
    }

    void apply(AlertDialog dialog) {
        Window window = dialog.getWindow();
        if (window != null) {
            GradientDrawable surface = new GradientDrawable();
            surface.setColor(surfaceContainerHigh());
            surface.setCornerRadius(Dimensions.dp(this.context, CORNER_DP));
            window.setBackgroundDrawable(surface);
            DisplayMetrics metrics = this.context.getResources().getDisplayMetrics();
            window.setLayout(Math.min(metrics.widthPixels - 2 * Dimensions.dp(this.context, SCREEN_MARGIN_DP),
                    Dimensions.dp(this.context, MAX_WIDTH_DP)), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        View content = dialog.findViewById(systemId("contentPanel"));
        if (content != null) {
            content.setMinimumHeight(0);
        }
        TextView headline = dialog.findViewById(systemId("alertTitle"));
        if (headline != null) {
            headline.setSingleLine(false);
            headline.setTextSize(TypedValue.COMPLEX_UNIT_SP, HEADLINE_SP);
            headline.setTextColor(onSurface());
            headline.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        }
        TextView body = dialog.findViewById(android.R.id.message);
        if (body != null) {
            body.setTextSize(TypedValue.COMPLEX_UNIT_SP, BODY_SP);
            body.setTextColor(onSurfaceVariant());
        }
        styleAction(dialog.getButton(AlertDialog.BUTTON_POSITIVE));
        styleAction(dialog.getButton(AlertDialog.BUTTON_NEGATIVE));
    }

    private void styleAction(Button action) {
        action.setAllCaps(false);
        action.setTextColor(primary());
        action.setTextSize(TypedValue.COMPLEX_UNIT_SP, LABEL_SP);
        action.setLetterSpacing(LABEL_LETTER_SPACING);
        action.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
    }

    private int surfaceContainerHigh() {
        if (Build.VERSION.SDK_INT >= 34) {
            return color(android.R.color.system_surface_container_high_light,
                    android.R.color.system_surface_container_high_dark);
        }
        if (Build.VERSION.SDK_INT >= 31) {
            return color(android.R.color.system_neutral1_100, android.R.color.system_neutral1_800);
        }
        return this.dark ? 0xFF2B2930 : 0xFFECE6F0;
    }

    private int onSurface() {
        if (Build.VERSION.SDK_INT >= 34) {
            return color(android.R.color.system_on_surface_light, android.R.color.system_on_surface_dark);
        }
        if (Build.VERSION.SDK_INT >= 31) {
            return color(android.R.color.system_neutral1_900, android.R.color.system_neutral1_100);
        }
        return this.dark ? 0xFFE6E0E9 : 0xFF1D1B20;
    }

    private int onSurfaceVariant() {
        if (Build.VERSION.SDK_INT >= 34) {
            return color(android.R.color.system_on_surface_variant_light,
                    android.R.color.system_on_surface_variant_dark);
        }
        if (Build.VERSION.SDK_INT >= 31) {
            return color(android.R.color.system_neutral2_700, android.R.color.system_neutral2_200);
        }
        return this.dark ? 0xFFCAC4D0 : 0xFF49454F;
    }

    private int primary() {
        if (Build.VERSION.SDK_INT >= 34) {
            return color(android.R.color.system_primary_light, android.R.color.system_primary_dark);
        }
        if (Build.VERSION.SDK_INT >= 31) {
            return color(android.R.color.system_accent1_600, android.R.color.system_accent1_200);
        }
        return this.dark ? 0xFFD0BCFF : 0xFF6750A4;
    }

    private int color(int lightId, int darkId) {
        return this.context.getColor(this.dark ? darkId : lightId);
    }

    @SuppressLint("DiscouragedApi")
    private static int systemId(String name) {
        return Resources.getSystem().getIdentifier(name, "id", "android");
    }

}
