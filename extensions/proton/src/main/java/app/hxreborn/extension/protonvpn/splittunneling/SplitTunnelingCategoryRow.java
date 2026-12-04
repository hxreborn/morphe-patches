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
package app.hxreborn.extension.protonvpn.splittunneling;

import java.util.Collections;
import java.util.List;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import app.hxreborn.extension.proton.materialswitch.SwitchStyle;
import app.hxreborn.extension.proton.settings.PatchesDialog;
import app.hxreborn.extension.proton.theme.PatchesTheme;

final class SplitTunnelingCategoryRow extends LinearLayout {

    static final int PREVIEW_ICON_COUNT = 4;

    private static final int ROW_MIN_HEIGHT_DP = 64;

    private static final int DETAILS_VERTICAL_PADDING_DP = 8;

    private static final int DETAILS_END_PADDING_DP = 12;

    private static final int TITLE_TEXT_SP = 16;

    private static final int COUNT_TEXT_SP = 14;

    private static final int PREVIEW_TOP_MARGIN_DP = 4;

    private static final int PREVIEW_ICON_DP = 20;

    private static final int PREVIEW_ICON_GAP_DP = 4;

    private static final int COUNT_START_MARGIN_DP = 2;

    private static final int DIVIDER_WIDTH_DP = 1;

    private static final int DIVIDER_HEIGHT_DP = 32;

    private static final int DIVIDER_END_MARGIN_DP = 12;

    private static final int DIVIDER_ALPHA = 0x40;

    private final Activity activity;

    private final SplitTunnelingCategory category;

    private final LinearLayout details;

    private final LinearLayout preview;

    private final TextView countText;

    private final Switch toggle;

    private List<SplitTunnelingApp> apps = Collections.emptyList();

    SplitTunnelingCategoryRow(Activity activity, SplitTunnelingCategory category, boolean checked, int accentColor,
            Runnable onCheckedChanged) {
        super(activity);
        this.activity = activity;
        this.category = category;
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setMinimumHeight(dp(ROW_MIN_HEIGHT_DP));

        final TextView title = PatchesDialog.createTextView(activity, category.label, TITLE_TEXT_SP,
                PatchesTheme.textNorm(activity));
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);

        this.preview = new LinearLayout(activity);
        this.preview.setOrientation(HORIZONTAL);
        this.preview.setGravity(Gravity.CENTER_VERTICAL);
        this.preview.setMinimumHeight(dp(PREVIEW_ICON_DP));
        this.countText = PatchesDialog.createTextView(activity, "", COUNT_TEXT_SP, PatchesTheme.textWeak(activity));
        this.countText.setSingleLine(true);
        this.preview.addView(this.countText, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
        final LayoutParams previewParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        previewParams.topMargin = dp(PREVIEW_TOP_MARGIN_DP);

        this.details = new LinearLayout(activity);
        this.details.setOrientation(VERTICAL);
        this.details.setPadding(0, dp(DETAILS_VERTICAL_PADDING_DP), dp(DETAILS_END_PADDING_DP),
                dp(DETAILS_VERTICAL_PADDING_DP));
        this.details.addView(title, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        this.details.addView(this.preview, previewParams);
        this.preview.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        this.details.setContentDescription(category.label);
        addView(this.details, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        final View divider = new View(activity);
        divider.setBackgroundColor((PatchesTheme.textWeak(activity) & 0x00FFFFFF) | (DIVIDER_ALPHA << 24));
        final LayoutParams dividerParams = new LayoutParams(dp(DIVIDER_WIDTH_DP), dp(DIVIDER_HEIGHT_DP));
        dividerParams.rightMargin = dp(DIVIDER_END_MARGIN_DP);
        addView(divider, dividerParams);

        this.toggle = new Switch(activity);
        this.toggle.setContentDescription(category.label);
        this.toggle.setChecked(checked);
        SwitchStyle.apply(this.toggle, accentColor);
        this.toggle.setOnCheckedChangeListener((button, isChecked) -> onCheckedChanged.run());
        addView(this.toggle, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
    }

    boolean isChecked() {
        return this.toggle.isChecked();
    }

    void showApps(List<SplitTunnelingApp> categoryApps) {
        this.apps = categoryApps;
        if (categoryApps.isEmpty()) {
            this.countText.setText("No apps");
            this.details.setContentDescription(this.category.label + ", no apps");
            return;
        }
        this.details.setContentDescription(this.category.label + ", "
                + SplitTunnelingRuleEditor.appCount(categoryApps.size()) + ". Opens the list.");
        this.details
            .setOnClickListener((ignored) -> SplitTunnelingAppList.show(this.activity, this.category.label, this.apps));
        PatchesTheme.makeClickable(this.details);
    }

    void showIcons(List<Drawable> icons) {
        for (int index = 0; index < icons.size(); index++) {
            final ImageView image = new ImageView(this.activity);
            image.setImageDrawable(icons.get(index));
            final LayoutParams iconParams = new LayoutParams(dp(PREVIEW_ICON_DP), dp(PREVIEW_ICON_DP));
            iconParams.rightMargin = dp(PREVIEW_ICON_GAP_DP);
            this.preview.addView(image, index, iconParams);
        }
        final int hiddenCount = this.apps.size() - icons.size();
        if (hiddenCount > 0) {
            ((LayoutParams) this.countText.getLayoutParams()).leftMargin = dp(COUNT_START_MARGIN_DP);
            this.countText.setText("+" + hiddenCount);
        }
    }

    private int dp(int value) {
        return PatchesTheme.dpToPx(this.activity, value);
    }

}
