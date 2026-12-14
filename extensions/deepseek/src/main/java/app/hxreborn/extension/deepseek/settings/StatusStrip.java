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
package app.hxreborn.extension.deepseek.settings;

import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;

final class StatusStrip {

    private static final int STRIP_LAYER = 1;

    private final LinearLayout screen;

    private final ColorDrawable barColor;

    private final ColorDrawable stripColor;

    private final LayerDrawable background;

    private int shownHeight;

    private StatusStrip(LinearLayout screen, ColorDrawable barColor, int screenBackground) {
        this.screen = screen;
        this.barColor = barColor;
        this.stripColor = new ColorDrawable(barColor.getColor());
        this.background = new LayerDrawable(new Drawable[] { new ColorDrawable(screenBackground), this.stripColor });
        this.background.setLayerGravity(STRIP_LAYER, Gravity.TOP);
        this.background.setLayerHeight(STRIP_LAYER, 0);
        screen.setBackground(this.background);
    }

    static void attach(LinearLayout screen, int screenBackground) {
        View bar = screen.getChildAt(0);
        View content = screen.getChildAt(1);
        if (!(bar.getBackground() instanceof ColorDrawable barColor) || !(content instanceof ScrollView)) {
            return;
        }
        StatusStrip strip = new StatusStrip(screen, barColor, screenBackground);
        content.getViewTreeObserver().addOnScrollChangedListener(strip::follow);
        screen.addOnLayoutChangeListener(
                (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> strip.follow());
        strip.follow();
    }

    private void follow() {
        this.stripColor.setColor(this.barColor.getColor());
        int height = this.screen.getPaddingTop();
        if (height != this.shownHeight) {
            this.shownHeight = height;
            this.background.setLayerHeight(STRIP_LAYER, height);
        }
    }

}
