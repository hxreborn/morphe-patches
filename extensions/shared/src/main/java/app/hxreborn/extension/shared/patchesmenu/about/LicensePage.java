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

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.patchesmenu.PageRoutes;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuText;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

/*
 * A reminder to anyone using any code from this software project:
 * https://github.com/hxreborn/morphe-patches
 *
 * Refer to GPLv3 Section 5(d) on your obligations to preserve
 * interactive notices such as in-app licenses and in-app credits.
 *
 * Moving in-app notices outside the app does not satisfy
 * section 5(d) requirement to preserve notices in-app.
 */
final class LicensePage {

    static final String TITLE = "License";

    static final String ROUTE = "license";

    static final String LICENSE_NAME = "GPLv3";

    static final String COPYRIGHT = "\u00a9 2026 hxreborn";

    static final String READ_LICENSE = "Read the license";

    static final String TERMS = "Terms";

    static final String WARRANTY = "Warranty";

    static final String WARRANTY_NONE = "None";

    static final String REDISTRIBUTION = "Redistribution";

    static final String REDISTRIBUTION_ALLOWED = "Allowed under GPLv3";

    static final String NOTICES = "Notices";

    static final String THIRD_PARTY_NOTICES = "Third-party notices";

    static final String THIRD_PARTY_SUMMARY = "Morphe, ported code and libraries";

    private static final float NAME_SP = 16f;

    private static final float COPYRIGHT_SP = 30f;

    private static final int CARD_RADIUS_DP = 28;

    private static final int CARD_PADDING_DP = 20;

    private static final int CARD_TOP_MARGIN_DP = 8;

    private static final int COPYRIGHT_TOP_MARGIN_DP = 6;

    private static final int ACTIONS_TOP_MARGIN_DP = 12;

    private static final int ACTIONS_GAP_DP = 16;

    private static final int LOGO_WIDTH_DP = 116;

    private static final int LOGO_HEIGHT_DP = 46;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private final AboutContent content;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private LicensePage(AboutContent content) {
        this.content = content;
        this.style = content.host.style();
        this.rows = content.host.rows();
    }

    static void open(AboutContent content) {
        View page = new LicensePage(content).create();
        PageRoutes.page(page, ROUTE);
        content.host.menu().openPage(page);
    }

    private View create() {
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        LinearLayout column = new LinearLayout(this.content.host.activity());
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(inset, 0, inset, this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        column.addView(summaryCard(), withTopMargin(ViewGroup.LayoutParams.MATCH_PARENT, CARD_TOP_MARGIN_DP));
        column.addView(this.rows.sectionHeader(this.content.text("hx_menu_terms", TERMS)));
        column.addView(termsCard());
        column.addView(this.rows.sectionHeader(this.content.text("hx_menu_notices", NOTICES)));
        column.addView(noticesCard());
        return PageFrame.create(this.content.host, this.content.text("hx_menu_license", TITLE), null, column);
    }

    private View summaryCard() {
        Activity activity = this.content.host.activity();
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(this.style.rounded(this.style.tonalContainer, CARD_RADIUS_DP));
        int padding = this.style.dp(CARD_PADDING_DP);
        card.setPadding(padding, padding, padding, padding);
        card.addView(this.style.text(PatchesMenuText.MENU_TITLE, NAME_SP, this.style.primaryText, this.style.medium));
        card.addView(this.style.text(COPYRIGHT, COPYRIGHT_SP, this.style.primaryText, this.style.medium),
                withTopMargin(ViewGroup.LayoutParams.WRAP_CONTENT, COPYRIGHT_TOP_MARGIN_DP));
        LinearLayout actions = new LinearLayout(activity);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        ActionButton button = ActionButton.create(this.style, activity,
                this.content.text("hx_menu_read_license", READ_LICENSE), null, this::openLicenseText);
        PageRoutes.opener(button, LicenseTextPage.ROUTE);
        PressFeedback.scaleOnPress(button);
        actions.addView(button, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(this.style.dp(LOGO_WIDTH_DP),
                this.style.dp(LOGO_HEIGHT_DP));
        logoParams.setMarginStart(this.style.dp(ACTIONS_GAP_DP));
        actions.addView(logo(), logoParams);
        card.addView(actions, withTopMargin(ViewGroup.LayoutParams.MATCH_PARENT, ACTIONS_TOP_MARGIN_DP));
        return card;
    }

    private View logo() {
        ImageView logo = new ImageView(this.content.host.activity());
        logo.setImageDrawable(new GplLogoDrawable(this.style.accent, this.style.primaryText));
        logo.setScaleType(ImageView.ScaleType.FIT_END);
        logo.setContentDescription(this.content.text("hx_menu_read_license", READ_LICENSE));
        logo.setOnClickListener((view) -> openLicenseText());
        PressFeedback.scaleOnPress(logo);
        return logo;
    }

    private View termsCard() {
        LinearLayout group = this.rows.card();
        this.rows.addRow(group,
                IconRow.create(this.content.host, AboutIcons.info(this.style.primaryText),
                        this.content.text("hx_menu_warranty", WARRANTY),
                        this.content.text("hx_menu_warranty_none", WARRANTY_NONE)));
        this.rows.addRow(group,
                IconRow.create(this.content.host, AboutIcons.copy(this.style.primaryText),
                        this.content.text("hx_menu_redistribution", REDISTRIBUTION),
                        this.content.text("hx_menu_redistribution_allowed", REDISTRIBUTION_ALLOWED)));
        return group;
    }

    private View noticesCard() {
        LinearLayout group = this.rows.card();
        LinearLayout row = IconRow.create(this.content.host, AboutIcons.document(this.style.primaryText),
                this.content.text("hx_menu_third_party_notices", THIRD_PARTY_NOTICES),
                this.content.text("hx_menu_third_party_summary", THIRD_PARTY_SUMMARY));
        IconRow.addTrailingIcon(this.content.host, row, AboutIcons.chevron(this.style.secondaryText));
        row.setOnClickListener((view) -> NoticesPage.open(this.content));
        PageRoutes.opener(row, NoticesPage.ROUTE);
        PressFeedback.scaleOnPress(row);
        this.rows.addRow(group, row);
        return group;
    }

    private void openLicenseText() {
        LicenseTextPage.open(this.content);
    }

    private LinearLayout.LayoutParams withTopMargin(int width, int topMarginDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = this.style.dp(topMarginDp);
        return params;
    }

}
