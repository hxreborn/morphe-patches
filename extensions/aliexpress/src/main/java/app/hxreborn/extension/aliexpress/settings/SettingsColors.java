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
package app.hxreborn.extension.aliexpress.settings;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.ViewParent;
import android.widget.TextView;

@SuppressWarnings("unused")
final class SettingsColors {

    private static final int CHANNEL_COUNT = 3;

    private static final int MID_CHANNEL = 0x80;

    private static final int OPAQUE_ALPHA = 0xFF;

    private static final int SECONDARY_TEXT_ALPHA = 0xB3;

    private static final int DIVIDER_ALPHA = 0x1F;

    private static final float DARK_PAGE_BRIGHTNESS = 0.6f;

    private static final int MISSING_COLOR_ID = 0;

    private static final int LIGHT_PAGE_FALLBACK = 0xFFF5F5F5;

    final Context context;

    final int screenBackground;

    final int cardSurface;

    final int divider;

    final int primaryText;

    final int secondaryText;

    final Typeface medium;

    final int accent;

    final boolean lightScreen;

    final Typeface regular;

    final int rippleColor;

    SettingsColors(Context context, TextView nativeTitle, int white, int lightGray, int brand) {
        this.context = context;
        this.primaryText = nativeTitle.getCurrentTextColor();
        this.regular = nativeTitle.getTypeface();
        this.medium = Typeface.create(this.regular, Typeface.BOLD);
        View rowSurface = opaqueBackgroundOwner(nativeTitle);
        View pageSurface = (rowSurface != null) ? opaqueBackgroundOwner(parentView(rowSurface)) : null;
        int row = (rowSurface != null) ? opaqueColor(rowSurface) : color(white, Color.WHITE);
        this.lightScreen = isLight(row);
        int page = (pageSurface != null) ? opaqueColor(pageSurface) : row;
        if (page == row) {
            page = this.lightScreen ? color(lightGray, LIGHT_PAGE_FALLBACK) : darker(row);
        }
        this.screenBackground = this.lightScreen ? row : page;
        this.cardSurface = this.lightScreen ? page : row;
        this.secondaryText = withAlpha(this.primaryText, SECONDARY_TEXT_ALPHA);
        this.divider = withAlpha(this.primaryText, DIVIDER_ALPHA);
        this.rippleColor = themeColor(android.R.attr.colorControlHighlight, this.secondaryText);
        this.accent = color(brand, themeColor(android.R.attr.colorAccent, this.primaryText));
    }

    private static View parentView(View view) {
        ViewParent parent = view.getParent();
        return (parent instanceof View) ? (View) parent : null;
    }

    private static View opaqueBackgroundOwner(View start) {
        View view = start;
        while (view != null) {
            if (view.getBackground() instanceof ColorDrawable && Color.alpha(opaqueColor(view)) == OPAQUE_ALPHA) {
                return view;
            }
            view = parentView(view);
        }
        return null;
    }

    private static int opaqueColor(View view) {
        return ((ColorDrawable) view.getBackground()).getColor();
    }

    private static int darker(int color) {
        return Color.rgb((int) (Color.red(color) * DARK_PAGE_BRIGHTNESS),
                (int) (Color.green(color) * DARK_PAGE_BRIGHTNESS), (int) (Color.blue(color) * DARK_PAGE_BRIGHTNESS));
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    private static boolean isLight(int color) {
        return (Color.red(color) + Color.green(color) + Color.blue(color)) / CHANNEL_COUNT > MID_CHANNEL;
    }

    @SuppressWarnings("resource")
    private int themeColor(int attribute, int fallback) {
        TypedArray theme = this.context.obtainStyledAttributes(new int[] { attribute });
        int color = theme.getColor(0, fallback);
        theme.recycle();
        return color;
    }

    @SuppressWarnings("deprecation")
    private int color(int id, int fallback) {
        return (id != MISSING_COLOR_ID) ? this.context.getResources().getColor(id) : fallback;
    }

}
