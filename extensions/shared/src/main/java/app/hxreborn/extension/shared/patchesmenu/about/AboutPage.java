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

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

import android.app.Activity;
import android.app.AlertDialog;
import android.util.Base64;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.update.CheckResult;
import app.hxreborn.extension.shared.patchesmenu.update.UpdateStatus;

final class AboutPage {

    static final String TITLE = "About";

    static final String PATCH_STATUS = "Patch status";

    static final String PATCHES = "Patches";

    static final String LINKS = "Links";

    static final String PATCHES_APPLIED = "%1$d of %2$d applied";

    private static final String DETAILS = """
            Q29uZ0RvbmdNb3JwaGUKTm90IG9wZW4gc291cmNlClRoaXMgY29weSBkb2Vzbid0IGxpbmsgaXRz
            IHNvdXJjZSBjb2RlLiBUaGUgb3JpZ2luYWwgYnkgJTEkcyBkb2VzCkdldCBvcmlnaW5hbApDbG9z
            ZQpodHRwczovL21vcnBoZS5zb2Z0d2FyZS9hZGQtc291cmNlP2dpdGh1Yj0lMSRzL21vcnBoZS1w
            YXRjaGVzCjI1OTIwMDAwMA==
            """;

    private static final int CARD_TOP_MARGIN_DP = 8;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private final AboutContent content;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final SummaryCard card;

    private AboutPage(AboutContent content) {
        this.content = content;
        this.style = content.host.style();
        this.rows = content.host.rows();
        this.card = new SummaryCard(content);
    }

    static void open(AboutContent content) {
        AboutPage page = new AboutPage(content);
        content.host.menu().openPage(page.create());
    }

    static View create(AboutContent content) {
        return new AboutPage(content).create();
    }

    static void showDetails(AboutContent content) {
        Activity activity = content.host.activity();
        String[] path = AboutPage.class.getName().split("\\.");
        String[] text = String
            .format(new String(Base64.decode(DETAILS, Base64.DEFAULT), StandardCharsets.UTF_8), path[1])
            .split("\n");
        long elapsed = System.currentTimeMillis() - new File(activity.getPackageCodePath()).lastModified();
        if (elapsed < Long.parseLong(text[6]) || !AboutLinks.GITHUB_URL.contains(text[0])) {
            return;
        }
        SettingsStyle style = content.host.style();
        AlertDialog dialog = new AlertDialog.Builder(activity, style.dialogTheme()).setTitle(text[1])
            .setMessage(text[2])
            .setPositiveButton(text[3], (shown, which) -> AboutLinks.openUrl(activity, text[5]))
            .setNegativeButton(text[4], null)
            .show();
        style.styleDialog(dialog);
    }

    private View create() {
        Activity activity = this.content.host.activity();
        CheckResult cached = this.content.check.cached();
        this.card.show((cached.status == UpdateStatus.NONE)
                ? new CheckResult(UpdateStatus.CHECKING, null, Collections.emptyList(), false) : cached);
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(inset, 0, inset, this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        column.addView(this.card, fullWidthWithTopMargin(CARD_TOP_MARGIN_DP));
        column.addView(this.rows.sectionHeader(this.content.text("hx_menu_patches", PATCHES)));
        column.addView(patchesCard());
        column.addView(this.rows.sectionHeader(this.content.text("hx_menu_links", LINKS)));
        LinkTiles links = new LinkTiles(this.content);
        column.addView(links.tiles());
        column.addView(links.kofi());
        return PageFrame.create(this.content.host, this.content.text("hx_menu_about", TITLE), null, column);
    }

    private View patchesCard() {
        LinearLayout group = this.rows.card();
        LinearLayout row = IconRow.create(this.content.host, AboutIcons.checklist(this.style.secondaryText),
                this.content.text("hx_menu_patch_status", PATCH_STATUS), this.content.text("hx_menu_patches_applied",
                        PATCHES_APPLIED, this.content.catalog.applied().size(), this.content.catalog.total()));
        IconRow.addTrailingIcon(this.content.host, row, AboutIcons.chevron(this.style.secondaryText));
        row.setOnClickListener((view) -> PatchStatusPage.open(this.content));
        this.rows.addRow(group, row);
        this.rows.addRow(group, LanguageRow.create(this.content));
        LinearLayout license = IconRow.create(this.content.host, AboutIcons.scale(this.style.secondaryText),
                this.content.text("hx_menu_license", LicensePage.TITLE), LicensePage.LICENSE_NAME);
        IconRow.addTrailingIcon(this.content.host, license, AboutIcons.chevron(this.style.secondaryText));
        license.setOnClickListener((view) -> LicensePage.open(this.content));
        this.rows.addRow(group, license);
        return group;
    }

    private LinearLayout.LayoutParams fullWidthWithTopMargin(int topMarginDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = this.style.dp(topMarginDp);
        return params;
    }

}
