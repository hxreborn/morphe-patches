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

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.patchesmenu.PageRoutes;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class LicenseTextPage {

    static final String READ_ON_GNU = "Read on gnu.org";

    static final String ROUTE = "license_text";

    static final String GNU_URL = "https://www.gnu.org/licenses/gpl-3.0.html";

    static final String GNU_URL_LABEL = "gnu.org/licenses/gpl-3.0.html";

    private static final int TEXT_CARD_TOP_MARGIN_DP = 12;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private final AboutContent content;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private LicenseTextPage(AboutContent content) {
        this.content = content;
        this.style = content.host.style();
        this.rows = content.host.rows();
    }

    static void open(AboutContent content) {
        View page = new LicenseTextPage(content).create();
        PageRoutes.page(page, ROUTE);
        content.host.menu().openPage(page);
    }

    private View create() {
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        LinearLayout column = new LinearLayout(this.content.host.activity());
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(inset, 0, inset, this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        column.addView(gnuCard());
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        textParams.topMargin = this.style.dp(TEXT_CARD_TOP_MARGIN_DP);
        column.addView(ParagraphCard.create(this.style, this.content.host.activity(), LicenseText.PARAGRAPHS),
                textParams);
        return PageFrame.create(this.content.host, LicensePage.LICENSE_NAME, null, column);
    }

    private View gnuCard() {
        LinearLayout group = this.rows.card();
        LinearLayout row = IconRow.create(this.content.host, AboutIcons.external(this.style.primaryText),
                this.content.text("hx_menu_read_on_gnu", READ_ON_GNU), GNU_URL_LABEL);
        row.setOnClickListener((view) -> AboutLinks.openUrl(this.content.host.activity(), GNU_URL));
        PressFeedback.scaleOnPress(row);
        this.rows.addRow(group, row);
        return group;
    }

}
