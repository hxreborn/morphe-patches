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
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.PageRoutes;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class NoticesPage {

    static final String MORPHE = "Morphe";

    static final String ROUTE = "notices";

    static final String DETAILS = "Details";

    static final String NOTICE_FILE = "NOTICE file";

    static final String NOTICE_FILE_SUMMARY = "Paths, versions and full license notes";

    static final String NOTICE_URL = AboutLinks.GITHUB_URL + "/blob/main/NOTICE";

    private static final float NAME_SP = 16f;

    private static final int ROW_MIN_HEIGHT_DP = 56;

    private static final int ROW_PADDING_DP = 16;

    private static final int TAG_TOP_MARGIN_DP = 8;

    private static final int SUMMARY_TOP_MARGIN_DP = 2;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private final AboutContent content;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private NoticesPage(AboutContent content) {
        this.content = content;
        this.style = content.host.style();
        this.rows = content.host.rows();
    }

    static void open(AboutContent content) {
        View page = new NoticesPage(content).create();
        PageRoutes.page(page, ROUTE);
        content.host.menu().openPage(page);
    }

    private View create() {
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        LinearLayout column = new LinearLayout(this.content.host.activity());
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(inset, 0, inset, this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        column.addView(this.rows.sectionHeader(MORPHE));
        column.addView(ParagraphCard.create(this.style, this.content.host.activity(), NoticeEntries.MORPHE));
        for (NoticeSection section : NoticeEntries.SECTIONS) {
            column.addView(this.rows.sectionHeader(this.content.text(section.stringName, section.title)));
            LinearLayout group = this.rows.card();
            for (NoticeEntry entry : section.entries) {
                this.rows.addRow(group, entryRow(entry));
            }
            column.addView(group);
        }
        column.addView(this.rows.sectionHeader(this.content.text("hx_menu_notices_details", DETAILS)));
        column.addView(noticeFileCard());
        return PageFrame.create(this.content.host,
                this.content.text("hx_menu_third_party_notices", LicensePage.THIRD_PARTY_NOTICES), null, column);
    }

    private View entryRow(NoticeEntry entry) {
        Activity activity = this.content.host.activity();
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(this.style.dp(ROW_MIN_HEIGHT_DP));
        int padding = this.style.dp(ROW_PADDING_DP);
        row.setPadding(padding, padding, padding, padding);
        LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(this.style.text(entry.name, NAME_SP, this.style.primaryText, null));
        labels.addView(this.style.text(entry.summary, SettingsStyle.BODY_SP, this.style.secondaryText, null),
                wrapWithTopMargin(SUMMARY_TOP_MARGIN_DP));
        TextView tag = OutlineTag.create(this.style, entry.license);
        if (entry.licenseLink != null) {
            tag.setOnClickListener((view) -> AboutLinks.openUrl(activity, entry.licenseLink));
        }
        labels.addView(tag, wrapWithTopMargin(TAG_TOP_MARGIN_DP));
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (entry.link != null) {
            IconRow.addTrailingIcon(this.content.host, row, AboutIcons.external(this.style.secondaryText));
            row.setOnClickListener((view) -> AboutLinks.openUrl(activity, entry.link));
            PressFeedback.scaleOnPress(row);
        }
        return row;
    }

    private LinearLayout.LayoutParams wrapWithTopMargin(int topMarginDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = this.style.dp(topMarginDp);
        return params;
    }

    private View noticeFileCard() {
        LinearLayout group = this.rows.card();
        LinearLayout row = IconRow.create(this.content.host, AboutIcons.code(this.style.primaryText),
                this.content.text("hx_menu_notice_file", NOTICE_FILE),
                this.content.text("hx_menu_notice_file_summary", NOTICE_FILE_SUMMARY));
        IconRow.addTrailingIcon(this.content.host, row, AboutIcons.external(this.style.secondaryText));
        row.setOnClickListener((view) -> AboutLinks.openUrl(this.content.host.activity(), NOTICE_URL));
        PressFeedback.scaleOnPress(row);
        this.rows.addRow(group, row);
        return group;
    }

}
