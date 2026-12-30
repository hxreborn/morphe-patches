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
import java.util.List;
import java.util.Map;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import app.hxreborn.extension.shared.patchesmenu.MenuMotion;
import app.hxreborn.extension.shared.patchesmenu.PageRoutes;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.motion.FoldAllIcon;
import app.hxreborn.extension.shared.patchesmenu.motion.FoldSpring;
import app.hxreborn.extension.shared.patchesmenu.motion.OpenRowShapes;
import app.hxreborn.extension.shared.patchesmenu.motion.ScrollPlace;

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

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final long ROW_DELAY_MS = 20L;

    private static final long LAST_ROW_DELAY_MS = 300L;

    private final AboutContent content;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final List<PatchStatusRow> patchRows = new ArrayList<>();

    private final ImageView toggleAll;

    private final FoldAllIcon toggleAllIcon;

    private ScrollPlace place;

    private PatchStatusPage(AboutContent content) {
        this.content = content;
        this.style = content.host.style();
        this.rows = content.host.rows();
        this.toggleAllIcon = new FoldAllIcon(this.style.primaryText);
        this.toggleAll = this.style.appBarAction(this.toggleAllIcon, null, this::toggleAll);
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
                hasExpandableRow() ? toggleAllBeside(copy) : copy, column);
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

    private boolean hasExpandableRow() {
        for (PatchStatusRow row : this.patchRows) {
            if (row.isExpandable()) {
                return true;
            }
        }
        return false;
    }

    private boolean allExpanded() {
        for (PatchStatusRow row : this.patchRows) {
            if (row.isExpandable() && !row.isExpanded()) {
                return false;
            }
        }
        return true;
    }

    private void showToggleAllAction() {
        boolean collapses = allExpanded();
        if (this.toggleAll.isLaidOut() && MenuMotion.isEnabled(this.toggleAll.getContext())) {
            this.toggleAllIcon.springTo(collapses);
        } else {
            this.toggleAllIcon.jumpTo(collapses);
        }
        this.toggleAll.setContentDescription(collapses ? this.content.text("hx_menu_collapse_all", COLLAPSE_ALL)
                : this.content.text("hx_menu_expand_all", EXPAND_ALL));
    }

    private void toggleRow(PatchStatusRow row) {
        row.springTo(!row.isExpanded(), 0L);
        showToggleAllAction();
    }

    private void toggleAll() {
        boolean expands = !allExpanded();
        ScrollView scroll = ScrollPlace.enclosingScroll(this.patchRows.get(0));
        if (scroll != null) {
            holdPlace(scroll);
        }
        long delayMs = 0L;
        for (PatchStatusRow row : this.patchRows) {
            if (!row.isExpandable() || row.isExpanded() == expands) {
                continue;
            }
            if (scroll != null && isOnScreen(scroll, row)) {
                row.springTo(expands, delayMs);
                delayMs = Math.min(delayMs + ROW_DELAY_MS, LAST_ROW_DELAY_MS);
            } else {
                row.jumpTo(expands);
            }
        }
        showToggleAllAction();
    }

    private void holdPlace(ScrollView scroll) {
        if (this.place != null) {
            this.place.release();
        }
        this.place = ScrollPlace.hold(scroll, firstRowBelowTop(scroll), LAST_ROW_DELAY_MS + FoldSpring.DURATION_MS);
    }

    private View firstRowBelowTop(ScrollView scroll) {
        for (View row : this.patchRows) {
            if (ScrollPlace.topIn(scroll, row) >= scroll.getScrollY()) {
                return row;
            }
        }
        return this.patchRows.get(this.patchRows.size() - 1);
    }

    private static boolean isOnScreen(ScrollView scroll, View row) {
        int top = ScrollPlace.topIn(scroll, row) - scroll.getScrollY();
        return top < scroll.getHeight() && top + row.getHeight() > 0;
    }

    private void addSection(LinearLayout column, String title, List<CatalogEntry> entries) {
        if (entries.isEmpty()) {
            return;
        }
        column.addView(this.rows.sectionHeader(title + " (" + entries.size() + ")"));
        LinearLayout group = this.rows.card();
        List<PatchStatusRow> sectionRows = new ArrayList<>();
        for (CatalogEntry entry : entries) {
            PatchStatusRow row = new PatchStatusRow(this.content, entry, stateLabel(entry));
            if (row.isExpandable()) {
                row.setOnClickListener((view) -> toggleRow(row));
            }
            this.rows.addRow(group, row);
            sectionRows.add(row);
        }
        OpenRowShapes shapes = new OpenRowShapes(this.style, group);
        for (int index = 0; index < sectionRows.size(); index++) {
            int position = index;
            sectionRows.get(index).setFoldListener((size, opacity) -> shapes.setOpenness(position, size));
        }
        this.patchRows.addAll(sectionRows);
        column.addView(group);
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
