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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.shared.patchesmenu.PageRoutes;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class PatchStatusPage {

    static final String TITLE = "Patch status";

    static final String ROUTE = "patch_status";

    static final String COPY_DESCRIPTION = "Copy patch status";

    static final String COPIED = "Copied";

    static final String ON = "On";

    static final String OFF = "Off";

    private static final String CLIP_LABEL = "Patch status";

    private static final float NAME_SP = 16f;

    private static final float DETAIL_SP = 14f;

    private static final int ROW_MIN_HEIGHT_DP = 48;

    private static final int ROW_HORIZONTAL_PADDING_DP = 16;

    private static final int ROW_VERTICAL_PADDING_DP = 6;

    private static final int EXPANDED_VERTICAL_PADDING_DP = 10;

    private static final int STATE_START_MARGIN_DP = 16;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private final AboutContent content;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private PatchStatusPage(AboutContent content) {
        this.content = content;
        this.style = content.host.style();
        this.rows = content.host.rows();
    }

    static void open(AboutContent content) {
        View page = create(content);
        PageRoutes.page(page, ROUTE);
        content.host.menu().openPage(page);
    }

    static View create(AboutContent content) {
        return new PatchStatusPage(content).create();
    }

    private View create() {
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        LinearLayout column = new LinearLayout(this.content.host.activity());
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(inset, 0, inset, this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        addSection(column, this.content.text("hx_menu_applied", "Applied"), this.content.catalog.applied());
        addSection(column, this.content.text("hx_menu_not_applied", "Not applied"), this.content.catalog.notApplied());
        View copy = this.style.appBarAction(AboutIcons.copy(this.style.primaryText),
                this.content.text("hx_menu_copy_patch_status", COPY_DESCRIPTION), this::copy);
        return PageFrame.create(this.content.host, this.content.text("hx_menu_patch_status", TITLE), copy, column);
    }

    private void addSection(LinearLayout column, String title, List<CatalogEntry> entries) {
        if (entries.isEmpty()) {
            return;
        }
        column.addView(this.rows.sectionHeader(title + " (" + entries.size() + ")"));
        LinearLayout group = this.rows.card();
        for (CatalogEntry entry : entries) {
            this.rows.addRow(group, patchRow(entry));
        }
        column.addView(group);
    }

    private View patchRow(CatalogEntry entry) {
        LinearLayout row = new LinearLayout(this.content.host.activity());
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(this.style.dp(ROW_MIN_HEIGHT_DP));
        setRowPadding(row, ROW_VERTICAL_PADDING_DP);
        LinearLayout labels = new LinearLayout(this.content.host.activity());
        labels.setOrientation(LinearLayout.VERTICAL);
        String name = this.content.patchName(entry);
        String detail = this.content.patchDescription(entry);
        labels.addView(this.style.text(name, NAME_SP, this.style.primaryText, null));
        TextView description = this.style.text(detail, DETAIL_SP, this.style.secondaryText, null);
        description.setVisibility(View.GONE);
        labels.addView(description);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        String state = stateLabel(entry);
        if (state != null) {
            TextView value = this.style.text(state, DETAIL_SP, this.style.secondaryText, null);
            LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            valueParams.setMarginStart(this.style.dp(STATE_START_MARGIN_DP));
            row.addView(value, valueParams);
        }
        describe(row, entry, name, detail, state, false);
        if (!entry.description.isEmpty()) {
            row.setOnClickListener((view) -> {
                boolean expanding = description.getVisibility() == View.GONE;
                description.setVisibility(expanding ? View.VISIBLE : View.GONE);
                setRowPadding(row, expanding ? EXPANDED_VERTICAL_PADDING_DP : ROW_VERTICAL_PADDING_DP);
                describe(row, entry, name, detail, state, expanding);
            });
        }
        return row;
    }

    private void describe(View row, CatalogEntry entry, String name, String detail, String state, boolean expanded) {
        StringBuilder text = new StringBuilder(name);
        if (state != null) {
            text.append(", ").append(state);
        }
        if (!entry.description.isEmpty()) {
            text.append(expanded ? ". " + this.content.text("hx_menu_expanded", "Expanded.") + " " + detail
                    : ". " + this.content.text("hx_menu_collapsed", "Collapsed."));
        }
        row.setContentDescription(text.toString());
    }

    private void setRowPadding(View row, int verticalDp) {
        row.setPadding(this.style.dp(ROW_HORIZONTAL_PADDING_DP), this.style.dp(verticalDp),
                this.style.dp(ROW_HORIZONTAL_PADDING_DP), this.style.dp(verticalDp));
    }

    private String stateLabel(CatalogEntry entry) {
        SwitchState state = this.content.host.switchState(entry.name);
        if (state == SwitchState.ON) {
            return this.content.text("hx_menu_on", ON);
        }
        return (state == SwitchState.OFF) ? this.content.text("hx_menu_off", OFF) : null;
    }

    private String englishStateLabel(CatalogEntry entry) {
        SwitchState state = this.content.host.switchState(entry.name);
        if (state == SwitchState.ON) {
            return ON;
        }
        return (state == SwitchState.OFF) ? OFF : null;
    }

    private Map<String, String> stateLabels() {
        Map<String, String> labels = new HashMap<>();
        for (CatalogEntry entry : this.content.catalog.applied()) {
            String state = englishStateLabel(entry);
            if (state != null) {
                labels.put(entry.name, state);
            }
        }
        return labels;
    }

    private void copy() {
        ClipboardManager clipboard = this.content.host.activity().getSystemService(ClipboardManager.class);
        if (clipboard == null) {
            return;
        }
        clipboard.setPrimaryClip(ClipData.newPlainText(CLIP_LABEL,
                this.content.catalog.copyText(this.content.appLabel(), this.content.bundleVersion, stateLabels())));
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            Toast
                .makeText(this.content.host.activity(), this.content.text("hx_menu_copied", COPIED), Toast.LENGTH_SHORT)
                .show();
        }
    }

}
