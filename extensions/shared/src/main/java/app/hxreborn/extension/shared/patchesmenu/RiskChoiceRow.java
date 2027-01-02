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
package app.hxreborn.extension.shared.patchesmenu;

import android.annotation.SuppressLint;
import android.view.ViewGroup;
import android.widget.Checkable;
import android.widget.CheckedTextView;
import android.widget.ImageView;
import android.widget.LinearLayout;

@SuppressLint("ViewConstructor")
final class RiskChoiceRow extends LinearLayout implements Checkable {

    private static final int MARK_PADDING_DP = 16;

    private final CheckedTextView choice;

    private final ImageView mark;

    private final RiskMark riskMark;

    RiskChoiceRow(CheckedTextView choice, SettingsStyle style, String risk) {
        super(choice.getContext());
        this.choice = choice;
        this.mark = RiskIcon.mark(getContext(), style);
        this.riskMark = new RiskMark(getContext(), style, risk);
        int padding = style.dp(MARK_PADDING_DP);
        this.mark.setPadding(padding, 0, padding, 0);
        this.mark.setBackground(style.ripple(RiskIcon.RIPPLE_RADIUS_DP));
        this.mark.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        this.mark.setContentDescription(this.riskMark.description(choice.getText()));
        this.mark.setOnClickListener((view) -> showRisk());
        this.mark.setFocusable(false);
        addView(choice, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        addView(this.mark, new LayoutParams(style.dp(RiskIcon.MIN_WIDTH_DP), ViewGroup.LayoutParams.MATCH_PARENT));
    }

    void showRisk() {
        this.riskMark.showRisk(this, this.mark);
    }

    @Override
    public void setChecked(boolean checked) {
        this.choice.setChecked(checked);
    }

    @Override
    public boolean isChecked() {
        return this.choice.isChecked();
    }

    @Override
    public void toggle() {
        this.choice.toggle();
    }

}
