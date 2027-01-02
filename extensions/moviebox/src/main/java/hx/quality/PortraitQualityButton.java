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
package hx.quality;

import android.app.Activity;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

final class PortraitQualityButton {

    private static final int PADDING_DP = 8;

    private final Activity activity;

    private final int landscapeButtonId;

    private final int timeId;

    private TextView landscapeButton;

    private TextView button;

    PortraitQualityButton(Activity activity, int landscapeButtonId, int timeId) {
        this.activity = activity;
        this.landscapeButtonId = landscapeButtonId;
        this.timeId = timeId;
    }

    void place() {
        if ((this.button == null || !this.button.isAttachedToWindow()) && !addToPlayer()) {
            return;
        }
        CharSequence quality = this.landscapeButton.getText();
        if (!TextUtils.equals(this.button.getText(), quality)) {
            this.button.setText(quality);
            this.button.setVisibility(TextUtils.isEmpty(quality) ? View.GONE : View.VISIBLE);
        }
    }

    private boolean addToPlayer() {
        View window = this.activity.getWindow().getDecorView();
        TextView time = window.findViewById(this.timeId);
        if (time == null) {
            return false;
        }
        this.landscapeButton = window.findViewById(this.landscapeButtonId);
        if (this.landscapeButton == null) {
            return false;
        }
        ViewGroup controls = (ViewGroup) time.getParent();
        if (this.button == null || this.button.getParent() != controls) {
            this.button = newButton(time, this.landscapeButton);
            controls.addView(this.button, controls.indexOfChild(time) + 1, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        return true;
    }

    private TextView newButton(TextView time, TextView landscapeButton) {
        TextView button = new TextView(this.activity);
        button.setVisibility(View.GONE);
        button.setOnClickListener((view) -> landscapeButton.performClick());
        button.setGravity(Gravity.CENTER);
        button.setTextSize(TypedValue.COMPLEX_UNIT_PX, time.getTextSize());
        button.setTypeface(landscapeButton.getTypeface());
        button.setTextColor(time.getTextColors());
        button.setShadowLayer(time.getShadowRadius(), time.getShadowDx(), time.getShadowDy(), time.getShadowColor());
        int padding = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, PADDING_DP,
                this.activity.getResources().getDisplayMetrics()));
        button.setPadding(padding, 0, padding, 0);
        return button;
    }

}
