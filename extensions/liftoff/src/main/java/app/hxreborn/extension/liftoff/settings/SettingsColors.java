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
package app.hxreborn.extension.liftoff.settings;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.text.TextPaint;
import android.view.View;
import android.widget.ScrollView;
import android.widget.TextView;

final class SettingsColors {

    private static final int RIPPLE_ALPHA = 48;

    private static final int OPAQUE_ALPHA = 255;

    private static final int CARD_TINT_PERCENT = 7;

    private static final int PERCENT = 100;

    private static final int SECONDARY_TEXT_ALPHA = 179;

    final int screenBackground;

    final int cardSurface;

    final int divider;

    final int primaryText;

    final int secondaryText;

    final int accent;

    final boolean dark;

    final Typeface medium;

    final Typeface regular;

    final int rippleColor;

    SettingsColors(TextView template) {
        TextPaint hostText = SettingsStyle.hostTextPaint(template);
        this.primaryText = hostText.getColor();
        this.secondaryText = withAlpha(this.primaryText, SECONDARY_TEXT_ALPHA);
        this.accent = this.primaryText;
        View page = settingsPage(template);
        this.screenBackground = pageBackground(page);
        this.cardSurface = blend(this.screenBackground, this.primaryText);
        this.divider = this.screenBackground;
        this.dark = brightness(this.screenBackground) < brightness(this.primaryText);
        this.regular = hostText.getTypeface();
        this.medium = Typeface.create(this.regular, Typeface.BOLD);
        this.rippleColor = Color.argb(RIPPLE_ALPHA, Color.red(this.primaryText), Color.green(this.primaryText),
                Color.blue(this.primaryText));
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(Math.min(Color.alpha(color), alpha), Color.red(color), Color.green(color), Color.blue(color));
    }

    private static int blend(int base, int tint) {
        int basePercent = PERCENT - CARD_TINT_PERCENT;
        return Color.rgb((Color.red(base) * basePercent + Color.red(tint) * CARD_TINT_PERCENT) / PERCENT,
                (Color.green(base) * basePercent + Color.green(tint) * CARD_TINT_PERCENT) / PERCENT,
                (Color.blue(base) * basePercent + Color.blue(tint) * CARD_TINT_PERCENT) / PERCENT);
    }

    private static int brightness(int color) {
        return Color.red(color) + Color.green(color) + Color.blue(color);
    }

    private static View settingsPage(TextView template) {
        View page = template;
        while (page.getParent() instanceof View) {
            if (page instanceof ScrollView) {
                return (View) page.getParent();
            }
            page = (View) page.getParent();
        }
        return page;
    }

    private static int pageBackground(View page) {
        View ancestor = page;
        while (true) {
            Drawable background = ancestor.getBackground();
            if (background != null) {
                int color = backgroundColor(background);
                if (Color.alpha(color) == OPAQUE_ALPHA) {
                    return color;
                }
            }
            if (!(ancestor.getParent() instanceof View)) {
                return ancestor.getSolidColor();
            }
            ancestor = (View) ancestor.getParent();
        }
    }

    private static int backgroundColor(Drawable background) {
        if (background instanceof ColorDrawable) {
            return ((ColorDrawable) background).getColor();
        }
        Bitmap pixel = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(pixel);
        canvas.translate(-background.getBounds().centerX(), -background.getBounds().centerY());
        background.draw(canvas);
        int color = pixel.getPixel(0, 0);
        pixel.recycle();
        return color;
    }

}
