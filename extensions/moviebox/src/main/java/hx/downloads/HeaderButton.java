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
package hx.downloads;

import java.util.Map;
import java.util.WeakHashMap;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

final class HeaderButton {

    private static final int GAP_DP = 8;

    private final Activity activity;

    private final SaveDownloadsConfig config;

    private final SheetOpener opener;

    private final Map<ViewGroup, TextView> buttons = new WeakHashMap<>();

    private final int gap;

    HeaderButton(Activity activity, SaveDownloadsConfig config, SheetOpener opener) {
        this.activity = activity;
        this.config = config;
        this.opener = opener;
        this.gap = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, GAP_DP,
                activity.getResources().getDisplayMetrics()));
    }

    void place() {
        View transfer = this.activity.getWindow().getDecorView().findViewById(this.config.transferButtonId());
        if (transfer == null || !(transfer.getParent() instanceof ViewGroup) || transfer.getHeight() == 0) {
            return;
        }
        ViewGroup header = (ViewGroup) transfer.getParent();
        TextView button = this.buttons.get(header);
        if (button == null) {
            button = newButton(transfer);
            this.buttons.put(header, button);
            header.addView(button,
                    new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, transfer.getHeight()));
            return;
        }
        position(button, header, transfer);
    }

    private TextView newButton(View transfer) {
        TextView button = new TextView(this.activity);
        button.setText(SaveDownloads.LABEL);
        button.setVisibility(View.INVISIBLE);
        button.setOnClickListener((view) -> this.opener.open(this.activity));
        Drawable background = transfer.getBackground();
        if (background != null && background.getConstantState() != null) {
            button.setBackground(background.getConstantState().newDrawable(this.activity.getResources()).mutate());
        }
        button.setPaddingRelative(transfer.getPaddingStart(), transfer.getPaddingTop(), transfer.getPaddingEnd(),
                transfer.getPaddingBottom());
        if (transfer instanceof TextView) {
            TextView source = (TextView) transfer;
            button.setTextSize(TypedValue.COMPLEX_UNIT_PX, source.getTextSize());
            button.setTypeface(source.getTypeface());
            button.setTextColor(source.getTextColors());
            button.setGravity(source.getGravity());
            button.setCompoundDrawablePadding(source.getCompoundDrawablePadding());
            button.setCompoundDrawablesRelative(icon(source), null, null, null);
        }
        return button;
    }

    private Drawable icon(TextView transfer) {
        Drawable icon = this.activity.getDrawable(this.config.saveIconId());
        if (icon == null) {
            return null;
        }
        icon = icon.mutate();
        icon.setTint(transfer.getCurrentTextColor());
        Drawable transferIcon = transfer.getCompoundDrawablesRelative()[0];
        if (transferIcon != null) {
            icon.setBounds(transferIcon.getBounds());
        } else {
            icon.setBounds(0, 0, icon.getIntrinsicWidth(), icon.getIntrinsicHeight());
        }
        return icon;
    }

    private void position(TextView button, ViewGroup header, View transfer) {
        View anchor = transfer;
        View speedUp = header.findViewById(this.config.speedUpButtonId());
        if (speedUp != null && speedUp.getVisibility() == View.VISIBLE && speedUp.getWidth() > 0) {
            anchor = speedUp;
        }
        View title = header.findViewById(this.config.titleId());
        boolean rightToLeft = header.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        int left = rightToLeft ? anchor.getRight() + this.gap : anchor.getLeft() - this.gap - button.getWidth();
        boolean fits = title == null || (rightToLeft ? left + button.getWidth() + this.gap <= title.getLeft()
                : left >= title.getRight() + this.gap);
        int visibility = (fits && transfer.getVisibility() == View.VISIBLE) ? View.VISIBLE : View.INVISIBLE;
        if (button.getVisibility() != visibility) {
            button.setVisibility(visibility);
        }
        float translationX = left - button.getLeft();
        float translationY = transfer.getTop() + (transfer.getHeight() - button.getHeight()) / 2f - button.getTop();
        if (button.getTranslationX() != translationX) {
            button.setTranslationX(translationX);
        }
        if (button.getTranslationY() != translationY) {
            button.setTranslationY(translationY);
        }
    }

}
