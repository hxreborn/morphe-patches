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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Rect;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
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

    static final String EXPAND_ALL = "Expand all";

    static final String COLLAPSE_ALL = "Collapse all";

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

    private final List<View> patchRows = new ArrayList<>();

    private final Map<View, View> descriptions = new LinkedHashMap<>();

    private final ImageView toggleAll;

    private PatchStatusPage(AboutContent content) {
        this.content = content;
        this.style = content.host.style();
        this.rows = content.host.rows();
        this.toggleAll = this.style.appBarAction(null, null, this::toggleAll);
        this.toggleAll.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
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
        return PageFrame.create(this.content.host, this.content.text("hx_menu_patch_status", TITLE),
                this.descriptions.isEmpty() ? copy : toggleAllBeside(copy), column);
    }

    private View toggleAllBeside(View copy) {
        int size = this.style.dp(SettingsStyle.BACK_TOUCH_TARGET_DP);
        LinearLayout actions = new LinearLayout(this.content.host.activity());
        actions.addView(this.toggleAll, new LinearLayout.LayoutParams(size, size));
        actions.addView(copy, new LinearLayout.LayoutParams(size, size));
        actions.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, size));
        showToggleAllAction();
        return actions;
    }

    private boolean allExpanded() {
        for (View description : this.descriptions.values()) {
            if (description.getVisibility() == View.GONE) {
                return false;
            }
        }
        return true;
    }

    private void showToggleAllAction() {
        boolean collapses = allExpanded();
        this.toggleAll.setImageDrawable(collapses ? AboutIcons.collapseAll(this.style.primaryText)
                : AboutIcons.expandAll(this.style.primaryText));
        this.toggleAll.setContentDescription(collapses ? this.content.text("hx_menu_collapse_all", COLLAPSE_ALL)
                : this.content.text("hx_menu_expand_all", EXPAND_ALL));
    }

    private void toggleAll() {
        keepPlace();
        int target = allExpanded() ? View.GONE : View.VISIBLE;
        for (Map.Entry<View, View> row : this.descriptions.entrySet()) {
            if (row.getValue().getVisibility() != target) {
                row.getKey().callOnClick();
            }
        }
    }

    private void keepPlace() {
        ScrollView scroll = scrollAround(this.patchRows.get(0));
        if (scroll == null) {
            return;
        }
        View anchor = firstRowBelowTop(scroll);
        int distance = topIn(scroll, anchor) - scroll.getScrollY();
        scroll.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                scroll.getViewTreeObserver().removeOnPreDrawListener(this);
                scroll.scrollTo(0, topIn(scroll, anchor) - distance);
                return true;
            }
        });
    }

    private static ScrollView scrollAround(View row) {
        ViewParent parent = row.getParent();
        while (parent != null && !(parent instanceof ScrollView)) {
            parent = parent.getParent();
        }
        return (ScrollView) parent;
    }

    private View firstRowBelowTop(ScrollView scroll) {
        for (View row : this.patchRows) {
            if (topIn(scroll, row) >= scroll.getScrollY()) {
                return row;
            }
        }
        return this.patchRows.get(this.patchRows.size() - 1);
    }

    private static int topIn(ScrollView scroll, View row) {
        Rect bounds = new Rect();
        scroll.offsetDescendantRectToMyCoords(row, bounds);
        return bounds.top;
    }

    private void addSection(LinearLayout column, String title, List<CatalogEntry> entries) {
        if (entries.isEmpty()) {
            return;
        }
        column.addView(this.rows.sectionHeader(title + " (" + entries.size() + ")"));
        LinearLayout group = this.rows.card();
        for (CatalogEntry entry : entries) {
            View row = patchRow(entry);
            this.patchRows.add(row);
            this.rows.addRow(group, row);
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
            this.descriptions.put(row, description);
            row.setOnClickListener((view) -> {
                boolean expanding = description.getVisibility() == View.GONE;
                description.setVisibility(expanding ? View.VISIBLE : View.GONE);
                setRowPadding(row, expanding ? EXPANDED_VERTICAL_PADDING_DP : ROW_VERTICAL_PADDING_DP);
                describe(row, entry, name, detail, state, expanding);
                showToggleAllAction();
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
