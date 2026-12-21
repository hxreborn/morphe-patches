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
package hx.debuginfo;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.text.Layout;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

final class PlayerButton {

    private static final String LABEL = "Debug info";

    private final Activity activity;

    private final DebugInfoConfig config;

    private TextView help;

    private TextView button;

    PlayerButton(Activity activity, DebugInfoConfig config) {
        this.activity = activity;
        this.config = config;
    }

    void place() {
        if (this.help == null || !this.help.isAttachedToWindow()) {
            View help = this.activity.getWindow().getDecorView().findViewById(this.config.helpButtonId);
            if (!(help instanceof TextView) || !(help.getParent() instanceof ViewGroup)) {
                return;
            }
            this.help = (TextView) help;
        }
        if (this.help.getHeight() == 0) {
            return;
        }
        ViewGroup bar = (ViewGroup) this.help.getParent();
        if (this.button == null || this.button.getParent() != bar) {
            this.button = newButton();
            bar.addView(this.button,
                    new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, this.help.getHeight()));
            return;
        }
        position(bar);
    }

    private TextView newButton() {
        TextView help = this.help;
        TextView button = new TextView(this.activity);
        button.setText(LABEL);
        button.setContentDescription(DebugReport.LABEL);
        button.setVisibility(View.INVISIBLE);
        button.setOnClickListener((view) -> DebugReport.copyAndShare(this.activity));
        button.setTextSize(TypedValue.COMPLEX_UNIT_PX, help.getTextSize());
        button.setTypeface(help.getTypeface());
        button.setTextColor(help.getTextColors());
        button.setGravity(help.getGravity());
        button.setIncludeFontPadding(help.getIncludeFontPadding());
        button.setMaxLines(1);
        button.setShadowLayer(help.getShadowRadius(), help.getShadowDx(), help.getShadowDy(), help.getShadowColor());
        button.setPaddingRelative(help.getPaddingStart(), help.getPaddingTop(), help.getPaddingEnd(),
                help.getPaddingBottom());
        button.setCompoundDrawablePadding(help.getCompoundDrawablePadding());
        button.setCompoundDrawablesRelative(null, copyIcon(), null, null);
        return button;
    }

    private Drawable copyIcon() {
        Drawable icon = this.activity.getDrawable(this.config.iconId);
        if (icon == null) {
            return null;
        }
        icon = icon.mutate();
        icon.setTint(this.help.getCurrentTextColor());
        Drawable helpIcon = this.help.getCompoundDrawablesRelative()[1];
        if (helpIcon != null) {
            icon.setBounds(helpIcon.getBounds());
        } else {
            icon.setBounds(0, 0, icon.getIntrinsicWidth(), icon.getIntrinsicHeight());
        }
        return icon;
    }

    private void position(ViewGroup bar) {
        boolean rightToLeft = bar.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        View anchor = this.help;
        for (int id : this.config.neighbourIds) {
            View neighbour = bar.findViewById(id);
            if (neighbour != null && neighbour.getVisibility() == View.VISIBLE && neighbour.getWidth() > 0
                    && (rightToLeft ? neighbour.getRight() > anchor.getRight()
                            : neighbour.getLeft() < anchor.getLeft())) {
                anchor = neighbour;
            }
        }
        int gap = gap();
        int width = this.button.getWidth();
        int left = rightToLeft ? anchor.getRight() + gap : anchor.getLeft() - gap - width;
        View title = bar.findViewById(this.config.titleId);
        int titleText = titleTextWidth(title);
        boolean fits = (titleText < 0) || (rightToLeft ? left + width + gap <= title.getRight() - titleText
                : left >= title.getLeft() + titleText + gap);
        this.button.setVisibility((fits && this.help.getVisibility() == View.VISIBLE) ? View.VISIBLE : View.INVISIBLE);
        this.button.setTranslationX(left - this.button.getLeft());
        this.button.setTranslationY(
                this.help.getTop() + (this.help.getHeight() - this.button.getHeight()) / 2f - this.button.getTop());
    }

    private int gap() {
        ViewGroup.LayoutParams params = this.help.getLayoutParams();
        return (params instanceof ViewGroup.MarginLayoutParams) ? ((ViewGroup.MarginLayoutParams) params).getMarginEnd()
                : 0;
    }

    private static int titleTextWidth(View title) {
        if (!(title instanceof TextView) || title.getVisibility() != View.VISIBLE) {
            return -1;
        }
        Layout layout = ((TextView) title).getLayout();
        if (layout == null || layout.getLineCount() == 0) {
            return title.getWidth();
        }
        int padding = (title.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) ? title.getPaddingRight()
                : title.getPaddingLeft();
        return padding + (int) Math.ceil(layout.getLineWidth(0));
    }

}
