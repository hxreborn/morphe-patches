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

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import android.graphics.Paint;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

final class SearchResults {

    private static final String EMPTY_FORMAT = "No settings match \"%1$s\"";

    private static final String NOT_APPLIED = "Not applied";

    private static final float EMPTY_SP = 16f;

    private static final int EMPTY_VERTICAL_PADDING_DP = 24;

    private static final int EMPTY_HORIZONTAL_PADDING_DP = 16;

    private static final float AVAILABLE_ALPHA = 1f;

    private static final float UNAVAILABLE_ALPHA = 0.5f;

    private static final int ROW_POSITION_DIVISOR = 3;

    private static final int FLASH_MS = 600;

    private final PatchesMenuScreen menu;

    private final MenuPages pages;

    private final SettingsRows rows;

    private final List<MenuSection> sections;

    private final Runnable reset;

    private final LinearLayout column;

    private final Map<SearchEntry, SearchTarget> targets = new LinkedHashMap<>();

    private final List<SearchEntry> notApplied = new ArrayList<>();

    private final Map<View, Integer> unlabelledVisibility = new HashMap<>();

    private View patchStatusRow;

    SearchResults(PatchesMenuScreen menu, MenuPages pages, List<MenuSection> sections, Runnable reset) {
        this.menu = menu;
        this.pages = pages;
        this.rows = menu.rows();
        this.sections = sections;
        this.reset = reset;
        this.column = MenuLayout.createColumn(menu.activity());
        this.column.setVisibility(View.GONE);
    }

    View view() {
        return this.column;
    }

    void index() {
        this.targets.clear();
        this.notApplied.clear();
        this.patchStatusRow = null;
        for (MenuSection section : this.sections) {
            List<RowLabels> sectionLabels = labelsIn(section.card);
            for (RowLabels labels : sectionLabels) {
                addTarget(new SearchTarget(section, labels, null), section.title);
            }
            for (RowLabels pageRow : sectionLabels) {
                if (pageRow.page() != null) {
                    for (RowLabels labels : labelsIn(this.pages.capture(pageRow.page()))) {
                        addTarget(new SearchTarget(section, labels, pageRow), pageRow.title());
                    }
                }
            }
        }
        MenuAboutRows.addNotApplied(this.menu, this.notApplied);
    }

    private void addTarget(SearchTarget target, String group) {
        this.targets.put(new SearchEntry(target.labels.title(), target.labels.description(), group), target);
    }

    void show(String query) {
        List<SearchEntry> entries = new ArrayList<>(this.targets.keySet());
        entries.addAll(this.notApplied);
        Map<SearchTarget, SearchMatch> shown = new LinkedHashMap<>();
        List<SearchMatch> missing = new ArrayList<>();
        for (SearchMatch match : SettingsSearch.find(query, entries)) {
            SearchTarget target = this.targets.get(match.entry);
            if (target != null) {
                shown.put(target, match);
            } else {
                missing.add(match);
            }
        }
        for (SearchTarget target : new ArrayList<>(shown.keySet())) {
            addRequiredTarget(target, shown);
        }
        this.column.removeAllViews();
        for (MenuSection section : this.sections) {
            showSection(section, shown);
        }
        showNotApplied(missing);
        if (this.reset != null && matchesReset(query)) {
            this.column.addView(this.rows.resetButton(this.reset));
        }
        if (this.column.getChildCount() == 0) {
            showEmpty(query);
        }
        this.column.setVisibility(View.VISIBLE);
    }

    void clear() {
        this.column.removeAllViews();
        this.column.setVisibility(View.GONE);
        for (MenuSection section : this.sections) {
            for (int index = 0; index < section.card.getChildCount(); index++) {
                View row = section.card.getChildAt(index);
                RowLabels labels = RowLabels.of(row);
                if (labels == null) {
                    Integer visibility = this.unlabelledVisibility.remove(row);
                    if (visibility != null) {
                        row.setVisibility(visibility);
                    }
                    continue;
                }
                labels.clearMatch();
                if (labels.requiredTitle() != null) {
                    setAvailable(row, true);
                }
                row.setVisibility((labels.requirement() != null) ? View.GONE : View.VISIBLE);
            }
            this.rows.shapeRows(section.card);
        }
    }

    private void addRequiredTarget(SearchTarget target, Map<SearchTarget, SearchMatch> shown) {
        if (target.requirement() == null) {
            return;
        }
        for (SearchTarget candidate : this.targets.values()) {
            if (candidate.page == null && candidate.labels.title().equals(target.requiredTitle())
                    && !shown.containsKey(candidate)) {
                shown.put(candidate, null);
                addRequiredTarget(candidate, shown);
            }
        }
    }

    private void showSection(MenuSection section, Map<SearchTarget, SearchMatch> shown) {
        List<SearchMatch> matches = new ArrayList<>();
        Map<RowLabels, List<SearchTarget>> pages = new LinkedHashMap<>();
        List<View> visible = new ArrayList<>();
        for (SearchTarget target : this.targets.values()) {
            if (target.section != section || !shown.containsKey(target)) {
                continue;
            }
            if (target.page != null) {
                if (!pages.containsKey(target.page)) {
                    pages.put(target.page, new ArrayList<>());
                }
                pages.get(target.page).add(target);
                continue;
            }
            matches.add(shown.get(target));
            visible.add(rowOf(section.card, target.labels));
            showMatch(target.labels, shown.get(target));
        }
        if (!visible.isEmpty()) {
            for (int index = 0; index < section.card.getChildCount(); index++) {
                View row = section.card.getChildAt(index);
                RowLabels labels = RowLabels.of(row);
                if (labels == null && !this.unlabelledVisibility.containsKey(row)) {
                    this.unlabelledVisibility.put(row, row.getVisibility());
                }
                row.setVisibility(visible.contains(row) ? View.VISIBLE : View.GONE);
                if (labels != null && labels.requiredTitle() != null) {
                    setAvailable(row, labels.requirement() == null);
                }
            }
            MenuSection.detach(section.card);
            addGroup(section.title, matches, section.card);
            this.rows.shapeRows(section.card);
        }
        for (Map.Entry<RowLabels, List<SearchTarget>> page : pages.entrySet()) {
            showPageRows(page.getKey(), page.getValue(), shown);
        }
    }

    private void showPageRows(RowLabels page, List<SearchTarget> pageTargets, Map<SearchTarget, SearchMatch> shown) {
        LinearLayout card = this.rows.card();
        List<SearchMatch> matches = new ArrayList<>();
        for (SearchTarget target : pageTargets) {
            LinearLayout row = this.rows.valuePageRow(card, target.labels.key(), page.pageIcon(), target.labels.title(),
                    target.labels.description(), shownValue(target.labels), () -> openAt(page, target.labels.title()));
            RowLabels labels = RowLabels.of(row);
            if (labels.value() != null) {
                showValueStyle(labels.value(), target.labels.value());
            }
            if (target.requirement() != null) {
                labels.require(target.requiredTitle(), target.requirement());
                setAvailable(row, false);
            }
            showMatch(labels, shown.get(target));
            matches.add(shown.get(target));
        }
        addGroup(page.title(), matches, card);
    }

    private void addGroup(String title, List<SearchMatch> matches, LinearLayout card) {
        TextView header = this.rows.sectionHeader(title);
        if (isFoundByGroup(matches)) {
            header.setPaintFlags(header.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        }
        this.column.addView(header);
        this.column.addView(card);
    }

    private static boolean isFoundByGroup(List<SearchMatch> matches) {
        for (SearchMatch match : matches) {
            if (match == null || !match.isByGroup()) {
                return false;
            }
        }
        return !matches.isEmpty();
    }

    private void showNotApplied(List<SearchMatch> matches) {
        if (matches.isEmpty()) {
            return;
        }
        View status = patchStatusRow();
        LinearLayout card = this.rows.card();
        for (SearchMatch match : matches) {
            LinearLayout row = this.rows.pageRow(card, match.entry.title, null, match.entry.title,
                    match.entry.description, status::performClick);
            RowLabels.of(row).showMatch(match.titleRanges, match.descriptionRanges);
        }
        this.column.addView(
                this.rows.sectionHeader(MenuStrings.text(this.menu.activity(), "hx_menu_not_applied", NOT_APPLIED)));
        this.column.addView(card);
    }

    private void showEmpty(String query) {
        SettingsStyle style = this.menu.style();
        TextView message = style.text(
                MenuStrings.text(this.menu.activity(), "hx_menu_no_results", EMPTY_FORMAT, query.trim()), EMPTY_SP,
                style.primaryText, null);
        int horizontal = style.dp(EMPTY_HORIZONTAL_PADDING_DP);
        int vertical = style.dp(EMPTY_VERTICAL_PADDING_DP);
        message.setPadding(horizontal, vertical, horizontal, vertical);
        message.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        this.column.addView(message);
        View status = patchStatusRow();
        if (status != null) {
            LinearLayout card = this.rows.card();
            MenuSection.detach(status);
            this.rows.addRow(card, status);
            this.column.addView(card);
        }
    }

    private View patchStatusRow() {
        if (this.patchStatusRow == null) {
            List<View> status = new ArrayList<>();
            MenuAboutRows.addPatchStatusRow(this.menu, status);
            this.patchStatusRow = status.isEmpty() ? null : status.get(0);
        }
        return this.patchStatusRow;
    }

    private boolean matchesReset(String query) {
        String title = MenuStrings.text(this.menu.activity(), "hx_menu_reset_title", PatchesMenuText.RESET_TITLE);
        return !SettingsSearch.find(query, Collections.singletonList(new SearchEntry(title, "", ""))).isEmpty();
    }

    private static void showMatch(RowLabels labels, SearchMatch match) {
        if (match != null) {
            labels.showMatch(match.titleRanges, match.descriptionRanges);
        } else {
            labels.showMatch(Collections.emptyList(), Collections.emptyList());
        }
    }

    private String shownValue(RowLabels labels) {
        if (labels.value() != null) {
            return labels.value().getText().toString();
        }
        Boolean checked = SwitchRowAccessibility.checkedIn((View) labels.getParent());
        if (checked == null) {
            return "";
        }
        return checked ? MenuStrings.text(this.menu.activity(), "hx_menu_on", "On")
                : MenuStrings.text(this.menu.activity(), "hx_menu_off", "Off");
    }

    private void showValueStyle(TextView shown, TextView original) {
        if (original == null) {
            this.rows.showAsDefault(shown, true);
            return;
        }
        shown.setTextColor(original.getTextColors());
        shown.setTypeface(original.getTypeface());
    }

    private static void setAvailable(View row, boolean available) {
        row.setAlpha(available ? AVAILABLE_ALPHA : UNAVAILABLE_ALPHA);
        row.setEnabled(available);
        if (SwitchRowAccessibility.toggleOf(row) instanceof View toggle) {
            toggle.setEnabled(available);
        }
    }

    private void openAt(RowLabels page, String title) {
        page.notifyUsed();
        View opened = this.pages.capture(page.page());
        this.menu.openPage(opened);
        AfterLayout.run(opened, () -> {
            for (RowLabels labels : labelsIn(opened)) {
                if (labels.title().equals(title)) {
                    reveal(labels);
                    return;
                }
            }
        });
    }

    private static void reveal(RowLabels labels) {
        View row = labels;
        while (row.getBackground() == null && row.getParent() instanceof View parent) {
            row = parent;
        }
        View ancestor = row;
        while (!(ancestor instanceof ScrollView) && ancestor.getParent() instanceof View parent) {
            ancestor = parent;
        }
        if (ancestor instanceof ScrollView scroll) {
            Rect bounds = new Rect();
            row.getDrawingRect(bounds);
            scroll.offsetDescendantRectToMyCoords(row, bounds);
            scroll.scrollTo(0, bounds.top - scroll.getHeight() / ROW_POSITION_DIVISOR);
        }
        View flashed = row;
        flashed.setPressed(true);
        flashed.postDelayed(() -> flashed.setPressed(false), FLASH_MS);
    }

    private static View rowOf(LinearLayout card, View labels) {
        View row = labels;
        while (row.getParent() != card) {
            row = (View) row.getParent();
        }
        return row;
    }

    private static List<RowLabels> labelsIn(View view) {
        List<RowLabels> found = new ArrayList<>();
        collectLabels(view, found);
        return found;
    }

    private static void collectLabels(View view, Collection<RowLabels> found) {
        if (view instanceof RowLabels labels) {
            found.add(labels);
        } else if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                collectLabels(group.getChildAt(index), found);
            }
        }
    }

}
