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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.annotation.SuppressLint;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@SuppressLint("ViewConstructor")
final class LinkButtons extends LinearLayout {

    static final String GITHUB = "GitHub";

    static final String GITHUB_ADDRESS = "hxreborn/morphe-patches";

    static final String REPORT_BUG = "Report a bug";

    static final String REPORT_BUG_SUMMARY = "Open an issue on GitHub";

    static final String SUPPORT = "Support development";

    static final String SUPPORT_ADDRESS = "ko-fi.com/hxreborn";

    private static final float LABEL_SP = 14f;

    private static final float SUMMARY_SP = 12f;

    private static final int MIN_HEIGHT_DP = 64;

    private static final int PADDING_DP = 8;

    private static final int ICON_DP = 20;

    private static final int ICON_GAP_DP = 8;

    private static final int SUMMARY_GAP_DP = 2;

    private final SettingsStyle style;

    private final LinearLayout topButtons;

    LinkButtons(AboutContent content) {
        super(content.host.activity());
        this.style = content.host.style();
        setOrientation(VERTICAL);
        separate(this, SettingsStyle.ROW_GAP_DP);
        this.topButtons = new LinearLayout(getContext());
        this.topButtons.setBaselineAligned(false);
        separate(this.topButtons, SettingsStyle.ROW_GAP_DP);
        int iconColor = this.style.primaryText;
        this.topButtons.addView(button(AboutIcons.code(iconColor), content.text("hx_menu_github", GITHUB),
                GITHUB_ADDRESS, (view) -> AboutLinks.openUrl(getContext(), AboutLinks.GITHUB_URL)));
        this.topButtons.addView(button(AboutIcons.report(iconColor), content.text("hx_menu_report_bug", REPORT_BUG),
                content.text("hx_menu_report_bug_summary", REPORT_BUG_SUMMARY),
                (view) -> BugReportDialog.show(content)));
        addView(this.topButtons, fullWidth());
        View support = button(AboutIcons.coffee(iconColor), content.text("hx_menu_support", SUPPORT), SUPPORT_ADDRESS,
                (view) -> AboutLinks.openUrl(getContext(), AboutLinks.KOFI_URL));
        support.setBackground(surface(false, false, true, true));
        addView(support, fullWidth());
        arrangeTopButtons(HORIZONTAL);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int orientation = topButtonsFitSideBySide(MeasureSpec.getSize(widthMeasureSpec)) ? HORIZONTAL : VERTICAL;
        if (orientation != this.topButtons.getOrientation()) {
            arrangeTopButtons(orientation);
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    private boolean topButtonsFitSideBySide(int widthPx) {
        int buttonWidthPx = (widthPx - this.style.dp(SettingsStyle.ROW_GAP_DP)) / this.topButtons.getChildCount();
        int unlimited = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
        for (int index = 0; index < this.topButtons.getChildCount(); index++) {
            View button = this.topButtons.getChildAt(index);
            button.measure(unlimited, unlimited);
            if (button.getMeasuredWidth() > buttonWidthPx) {
                return false;
            }
        }
        return true;
    }

    private void arrangeTopButtons(int orientation) {
        this.topButtons.setOrientation(orientation);
        boolean sideBySide = orientation == HORIZONTAL;
        for (int index = 0; index < this.topButtons.getChildCount(); index++) {
            this.topButtons.getChildAt(index)
                .setLayoutParams(
                        sideBySide ? new LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f) : fullWidth());
        }
        boolean rightToLeft = getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        this.topButtons.getChildAt(0)
            .setBackground(surface(!sideBySide || !rightToLeft, !sideBySide || rightToLeft, false, false));
        this.topButtons.getChildAt(1)
            .setBackground(surface(sideBySide && rightToLeft, sideBySide && !rightToLeft, false, false));
    }

    private View button(Drawable icon, String label, String summary, View.OnClickListener action) {
        LinearLayout heading = new LinearLayout(getContext());
        heading.setGravity(Gravity.CENTER);
        separate(heading, ICON_GAP_DP);
        ImageView image = new ImageView(getContext());
        image.setImageDrawable(icon);
        image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        heading.addView(image, new LayoutParams(this.style.dp(ICON_DP), this.style.dp(ICON_DP)));
        heading.addView(this.style.text(label, LABEL_SP, this.style.primaryText, this.style.medium));
        TextView summaryText = this.style.text(summary, SUMMARY_SP, this.style.secondaryText, null);
        summaryText.setGravity(Gravity.CENTER);
        LinearLayout button = new LinearLayout(getContext());
        button.setOrientation(VERTICAL);
        button.setGravity(Gravity.CENTER);
        button.setMinimumHeight(this.style.dp(MIN_HEIGHT_DP));
        int padding = this.style.dp(PADDING_DP);
        button.setPadding(padding, padding, padding, padding);
        separate(button, SUMMARY_GAP_DP);
        button.addView(heading, wrapContent());
        button.addView(summaryText, wrapContent());
        button.setOnClickListener(action);
        return button;
    }

    private static LayoutParams fullWidth() {
        return new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static LayoutParams wrapContent() {
        return new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private void separate(LinearLayout layout, int gapDp) {
        GradientDrawable gap = new GradientDrawable();
        gap.setSize(this.style.dp(gapDp), this.style.dp(gapDp));
        layout.setDividerDrawable(gap);
        layout.setShowDividers(SHOW_DIVIDER_MIDDLE);
    }

    private Drawable surface(boolean topLeft, boolean topRight, boolean bottomRight, boolean bottomLeft) {
        boolean[] rounded = { topLeft, topRight, bottomRight, bottomLeft };
        float outer = this.style.dp(SettingsStyle.GROUP_OUTER_RADIUS_DP);
        float inner = this.style.dp(SettingsStyle.GROUP_INNER_RADIUS_DP);
        float[] radii = new float[rounded.length * 2];
        for (int index = 0; index < radii.length; index++) {
            radii[index] = (rounded[index / 2]) ? outer : inner;
        }
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(this.style.cardSurface);
        surface.setCornerRadii(radii);
        int pressed = SettingsStyle.colorWithAlpha(this.style.primaryText, SettingsStyle.PRESSED_ALPHA);
        return new RippleDrawable(ColorStateList.valueOf(pressed), surface, null);
    }

}
