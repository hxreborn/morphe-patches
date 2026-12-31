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
import java.util.Collections;
import java.util.List;

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;

final class SectionedMenu {

    private static final int MIN_SEARCHABLE_ROWS = 12;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final int INDEX_TOP_MARGIN_DP = 16;

    private final PatchesMenuScreen menu;

    private final MenuPages pages;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final List<MenuSection> sections;

    private final Runnable reset;

    private final LargeTopAppBar appBar;

    private final ScrollView scroll;

    private final LinearLayout index;

    private final LinearLayout indexCard;

    private final SearchResults results;

    private final View searchEntry;

    private final NewSettings newSettings;

    private SearchField searchField;

    private int scrollBeforeSearch;

    private MenuSection openSection;

    private View openPage;

    SectionedMenu(PatchesMenuScreen menu, MenuPages pages, List<MenuSection> sections, Runnable reset,
            LargeTopAppBar appBar, ScrollView scroll, NewSettings newSettings) {
        this.menu = menu;
        this.pages = pages;
        this.style = menu.style();
        this.rows = menu.rows();
        this.sections = sections;
        this.reset = reset;
        this.appBar = appBar;
        this.scroll = scroll;
        this.index = MenuLayout.createColumn(menu.activity());
        this.indexCard = this.rows.card();
        this.results = new SearchResults(menu, pages, sections, reset);
        this.searchEntry = SearchField.entry(menu.activity(), this.style, this::openSearch);
        this.newSettings = newSettings;
        recordSettings();
    }

    private void recordSettings() {
        List<String> settings = new ArrayList<>();
        List<String> onFirstList = new ArrayList<>();
        for (MenuSection section : this.sections) {
            settings.addAll(section.keys());
            if (section.onlyRow() != null) {
                onFirstList.addAll(section.shownKeys());
            }
        }
        this.newSettings.record(settings, System.currentTimeMillis());
        this.newSettings.markSeen(onFirstList);
    }

    static boolean isUseful(List<MenuSection> sections) {
        int rowCount = 0;
        for (MenuSection section : sections) {
            rowCount += section.rowCount();
        }
        return rowCount >= MIN_SEARCHABLE_ROWS;
    }

    static LinearLayout flatColumn(PatchesMenuScreen menu, List<MenuSection> sections, Runnable reset) {
        LinearLayout column = paddedColumn(menu);
        for (MenuSection section : sections) {
            if (!section.title.isEmpty()) {
                column.addView(menu.rows().sectionHeader(section.title));
            }
            column.addView(section.card);
        }
        addClosingRows(menu, column, reset);
        return column;
    }

    View createView() {
        LinearLayout column = paddedColumn(this.menu);
        column.addView(this.searchEntry, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams indexParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        indexParams.topMargin = this.style.dp(INDEX_TOP_MARGIN_DP);
        this.index.addView(this.indexCard, indexParams);
        addClosingRows(this.menu, this.index, this.reset);
        column.addView(this.index);
        column.addView(this.results.view());
        this.results.view().addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {

            @Override
            public void onViewAttachedToWindow(View view) {
                refreshResults();
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
            }

        });
        this.appBar.addAction(this.style.appBarAction(SearchField.icon(this.style),
                SearchField.hint(this.menu.activity()), this::openSearch), this.searchEntry);
        showIndex();
        return column;
    }

    private static LinearLayout paddedColumn(PatchesMenuScreen menu) {
        int inset = menu.style().dp(SettingsStyle.SCREEN_INSET_DP);
        LinearLayout column = MenuLayout.createColumn(menu.activity());
        column.setPadding(inset, 0, inset, menu.style().dp(CONTENT_BOTTOM_PADDING_DP));
        return column;
    }

    private static void addClosingRows(PatchesMenuScreen menu, LinearLayout column, Runnable reset) {
        if (reset != null) {
            column.addView(menu.rows().resetButton(reset));
        }
        List<View> aboutRows = new ArrayList<>();
        MenuAboutRows.add(menu, aboutRows);
        menu.rows().addAboutSection(column, aboutRows);
    }

    private void showIndex() {
        this.rows.setRestrictionListener(null);
        this.results.clear();
        this.indexCard.removeAllViews();
        for (MenuSection section : this.sections) {
            if (section.onlyRow() != null) {
                MenuSection.detach(section.onlyRow());
                this.rows.addRow(this.indexCard, section.onlyRow());
            } else {
                this.rows.pageRow(this.indexCard, section.title, section.iconName, section.title, section.summary,
                        () -> open(section));
            }
        }
        this.index.setVisibility(View.VISIBLE);
        showNewSections();
    }

    private void showNewSections() {
        for (int index = 0; index < this.sections.size(); index++) {
            RowLabels.of(this.indexCard.getChildAt(index))
                .showNew(!Collections.disjoint(this.newSettings.unopened(), this.sections.get(index).shownKeys()));
        }
    }

    private void returnRowsToSections() {
        for (MenuSection section : this.sections) {
            View row = section.onlyRow();
            if (row != null && row.getParent() != section.card) {
                MenuSection.detach(row);
                this.rows.addRow(section.card, row);
            }
        }
    }

    private void open(MenuSection section) {
        this.newSettings.open(section.shownKeys());
        this.menu.openPage(createPage(section));
        showNewSections();
    }

    private View createPage(MenuSection section) {
        LinearLayout content = MenuLayout.createColumn(this.menu.activity());
        section.showNew(this.newSettings.opened());
        MenuSection.detach(section.card);
        content.addView(section.card);
        this.openSection = section;
        this.openPage = LargeTitlePage.create(this.menu, section.title, content);
        return this.openPage;
    }

    private void openSearch() {
        int entryTop = this.appBar.offsetFromTop(this.searchEntry);
        startSearch("");
        this.appBar.moveSearchFieldFrom(entryTop);
        this.searchField.showKeyboard();
    }

    private void startSearch(String query) {
        if (this.searchField != null) {
            return;
        }
        this.scrollBeforeSearch = this.scroll.getScrollY();
        this.searchField = new SearchField(this.menu.activity(), this.style, SearchField.hint(this.menu.activity()),
                query, this::showQuery);
        this.appBar.showSearchField(this.searchField);
        this.searchEntry.setVisibility(View.GONE);
        this.scroll.scrollTo(0, 0);
        returnRowsToSections();
        for (MenuSection section : this.sections) {
            section.showNew(this.newSettings.unopened());
        }
        this.results.index();
        showQuery(query);
    }

    boolean closeSearch() {
        if (this.searchField == null) {
            return false;
        }
        this.searchField.hideKeyboard();
        this.searchField = null;
        this.appBar.hideSearchField();
        this.searchEntry.setVisibility(View.VISIBLE);
        showIndex();
        AfterLayout.run(this.scroll, () -> this.scroll.scrollTo(0, this.scrollBeforeSearch));
        return true;
    }

    private void showQuery(String query) {
        if (SettingsSearch.isBlank(query)) {
            showIndex();
            return;
        }
        returnRowsToSections();
        this.index.setVisibility(View.GONE);
        this.rows.setRestrictionListener(() -> this.results.show(query));
        this.results.show(query);
    }

    private void refreshResults() {
        if (this.searchField != null && !SettingsSearch.isBlank(this.searchField.query())) {
            this.results.index();
            this.results.show(this.searchField.query());
        }
    }

    MenuPosition position() {
        boolean sectionShown = this.pages.shows(this.openPage);
        return new MenuPosition(this.scroll.getScrollY(), (this.searchField != null) ? this.searchField.query() : null,
                sectionShown ? this.openSection.title : null, sectionShown ? pageScroll().getScrollY() : 0);
    }

    void leaveAppBar() {
        if (this.searchField != null) {
            this.appBar.hideSearchField();
        }
        this.appBar.removeAction();
    }

    void restore(MenuPosition position) {
        restore(position, null);
    }

    void restore(MenuPosition position, SectionedMenu previous) {
        if (position.query != null) {
            startSearch(position.query);
        }
        AfterLayout.run(this.scroll, () -> this.scroll.scrollTo(0, position.scrollY));
        for (MenuSection section : this.sections) {
            if (section.onlyRow() == null && section.title.equals(position.section)) {
                if (previous != null) {
                    this.pages.replace(previous.openPage, createPage(section));
                } else {
                    open(section);
                }
                AfterLayout.run(this.openPage, () -> pageScroll().scrollTo(0, position.sectionScrollY));
            }
        }
    }

    private ScrollView pageScroll() {
        return LargeTitlePage.scrollOf(this.openPage);
    }

}
