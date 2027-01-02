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
package hx.settings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import hx.platform.Notices;
import hx.tabs.HiddenHomeItems;
import hx.tabs.HomeCache;
import hx.tabs.HomeCatalog;
import hx.tabs.HomeCategory;
import hx.tabs.HomeRow;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

final class HomeItemsPicker {

    private static final String COUNT_GAP = "   ";

    private final Activity activity;

    private final SettingsStyle style;

    private final boolean buzzBoxRemoved;

    private final Runnable refreshMenu;

    HomeItemsPicker(Activity activity, SettingsStyle style, boolean buzzBoxRemoved, Runnable refreshMenu) {
        this.activity = activity;
        this.style = style;
        this.buzzBoxRemoved = buzzBoxRemoved;
        this.refreshMenu = refreshMenu;
    }

    String categoriesTitle() {
        return text("hx_moviebox_hide_home_categories", "Hide Home categories");
    }

    String bottomTabsTitle() {
        return text("hx_moviebox_hide_bottom_tabs", "Hide navigation buttons");
    }

    String rowsTitle() {
        return text("hx_moviebox_hide_home_rows", "Hide Home rows");
    }

    String hiddenCount(int hidden) {
        return (hidden == 0) ? text("hx_moviebox_none_hidden", "None")
                : MenuStrings.text(this.activity, "hx_moviebox_hidden_count", "%1$d hidden", hidden);
    }

    void showCategories(RestartSetting setting) {
        List<HomeCategory> categories = offeredCategories();
        if (categories.isEmpty()) {
            showHomeNotLoaded(categoriesTitle());
            return;
        }
        Set<String> saved = HiddenHomeItems.categories(this.activity);
        showTabs(categoriesTitle(), categories, saved, (hidden) -> {
            if (HiddenHomeItems.saveCategories(this.activity, hidden)) {
                if (everyCategoryWithRowsHidden(categories, hidden)) {
                    Notices.show(text("hx_moviebox_one_category_stays", "Home always keeps one category"));
                }
                finishSaving(setting);
            }
        });
    }

    void showBottomTabs(RestartSetting setting) {
        showTabs(bottomTabsTitle(), new HomeCatalog(this.activity).bottomTabs(),
                HiddenHomeItems.bottomTabs(this.activity), (hidden) -> {
                    if (HiddenHomeItems.saveBottomTabs(this.activity, hidden)) {
                        finishSaving(setting);
                    }
                });
    }

    private void showTabs(String title, List<HomeCategory> tabs, Set<String> saved, HiddenTabsListener listener) {
        String[] labels = new String[tabs.size()];
        boolean[] ticked = new boolean[tabs.size()];
        for (int index = 0; index < labels.length; index++) {
            labels[index] = tabs.get(index).name;
            ticked[index] = saved.contains(tabs.get(index).code);
        }
        showChoices(title, labels, ticked, () -> {
            Set<String> hidden = new HashSet<>(saved);
            for (int index = 0; index < ticked.length; index++) {
                if (ticked[index]) {
                    hidden.add(tabs.get(index).code);
                } else {
                    hidden.remove(tabs.get(index).code);
                }
            }
            if (!hidden.equals(saved)) {
                listener.onHiddenTabsChanged(hidden);
            }
        });
    }

    private static boolean everyCategoryWithRowsHidden(List<HomeCategory> categories, Set<String> hidden) {
        for (HomeCategory category : categories) {
            if (category.hasRows() && !hidden.contains(category.code)) {
                return false;
            }
        }
        return true;
    }

    int countHiddenRows() {
        List<HomeRow> hidden = HiddenHomeItems.rows(this.activity);
        List<HomeCategory> categories = categoriesWithRows();
        int count = rowsOutside(categories, hidden).size();
        for (HomeCategory category : categories) {
            count += countHidden(rowsIn(category, hidden), hidden);
        }
        return count;
    }

    void showRowCategories(RestartSetting setting) {
        List<HomeRow> hidden = HiddenHomeItems.rows(this.activity);
        List<HomeCategory> categories = categoriesWithRows();
        List<HomeRow> otherRegionRows = rowsOutside(categories, hidden);
        List<CharSequence> labels = new ArrayList<>();
        for (HomeCategory category : categories) {
            labels.add(labelWithHiddenRows(category.name, countHidden(rowsIn(category, hidden), hidden)));
        }
        if (!otherRegionRows.isEmpty()) {
            labels.add(labelWithHiddenRows(otherRegionTitle(), otherRegionRows.size()));
        }
        if (labels.isEmpty()) {
            showHomeNotLoaded(rowsTitle());
            return;
        }
        show(new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(rowsTitle())
            .setItems(labels.toArray(new CharSequence[0]), (dialog, index) -> {
                if (index < categories.size()) {
                    showRowsOf(categories.get(index), setting);
                } else {
                    showRows(otherRegionTitle(), otherRegionRows, setting);
                }
            })
            .setNegativeButton(cancelLabel(), null));
    }

    private CharSequence labelWithHiddenRows(String name, int count) {
        if (count == 0) {
            return name;
        }
        SpannableStringBuilder sb = new SpannableStringBuilder(name).append(COUNT_GAP);
        int start = sb.length();
        sb.append(hiddenCount(count));
        sb.setSpan(new ForegroundColorSpan(this.style.accentText), start, sb.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return sb;
    }

    private void showRowsOf(HomeCategory category, RestartSetting setting) {
        List<HomeRow> rows = rowsIn(category, HiddenHomeItems.rows(this.activity));
        if (rows.isEmpty()) {
            showMessage(category.name, new HomeCatalog(this.activity).isRecorded(category.tabId)
                    ? text("hx_moviebox_category_without_rows", "This category has no rows to hide")
                    : text("hx_moviebox_category_not_loaded", "Open this category on Home once to list its rows"));
            return;
        }
        showRows(category.name, rows, setting);
    }

    private void showRows(String title, List<HomeRow> rows, RestartSetting setting) {
        List<HomeRow> saved = HiddenHomeItems.rows(this.activity);
        String[] labels = new String[rows.size()];
        boolean[] ticked = new boolean[rows.size()];
        for (int index = 0; index < labels.length; index++) {
            labels[index] = rowLabel(rows.get(index));
            ticked[index] = rows.get(index).isIn(saved);
        }
        boolean[] before = ticked.clone();
        showChoices(title, labels, ticked, () -> {
            List<HomeRow> hidden = new ArrayList<>(saved);
            boolean everyRowHidden = true;
            for (int index = 0; index < ticked.length; index++) {
                everyRowHidden &= ticked[index];
                if (ticked[index] == before[index]) {
                    continue;
                }
                HomeRow row = rows.get(index);
                if (ticked[index]) {
                    hidden.add(row);
                } else {
                    row.removeFrom(hidden);
                }
            }
            if (!Arrays.equals(before, ticked) && HiddenHomeItems.saveRows(this.activity, hidden)) {
                if (everyRowHidden) {
                    Notices.show(text("hx_moviebox_every_row_hidden",
                            "To remove the whole category, use Hide Home categories"));
                }
                finishSaving(setting);
            }
        });
    }

    private List<HomeRow> rowsIn(HomeCategory category, List<HomeRow> hidden) {
        List<HomeRow> rows = new HomeCatalog(this.activity).rows(category.tabId);
        for (HomeRow row : hidden) {
            if (row.isInCategory(category.tabId) && !row.isIn(rows)) {
                rows.add(row);
            }
        }
        return rows;
    }

    private static List<HomeRow> rowsOutside(List<HomeCategory> categories, List<HomeRow> hidden) {
        List<HomeRow> rows = new ArrayList<>();
        for (HomeRow row : hidden) {
            if (!isInAny(categories, row) && !row.isIn(rows)) {
                rows.add(row);
            }
        }
        return rows;
    }

    private static boolean isInAny(List<HomeCategory> categories, HomeRow row) {
        for (HomeCategory category : categories) {
            if (row.isInCategory(category.tabId)) {
                return true;
            }
        }
        return false;
    }

    private static int countHidden(List<HomeRow> rows, List<HomeRow> hidden) {
        int count = 0;
        for (HomeRow row : rows) {
            count += row.isIn(hidden) ? 1 : 0;
        }
        return count;
    }

    private List<HomeCategory> categoriesWithRows() {
        List<HomeCategory> categories = new ArrayList<>();
        for (HomeCategory category : offeredCategories()) {
            if (category.hasRows()) {
                categories.add(category);
            }
        }
        return categories;
    }

    private List<HomeCategory> offeredCategories() {
        List<HomeCategory> offered = new ArrayList<>();
        for (HomeCategory category : new HomeCatalog(this.activity).categories()) {
            if (!this.buzzBoxRemoved || !category.isBuzzBox()) {
                offered.add(category);
            }
        }
        return offered;
    }

    private String rowLabel(HomeRow row) {
        if (row.isBanner()) {
            return text("hx_moviebox_banner_row", "Banner");
        }
        return row.title.isEmpty() ? text("hx_moviebox_untitled_row", "Untitled row") : row.title;
    }

    private void finishSaving(RestartSetting setting) {
        HomeCache.applyHiddenItems(this.activity);
        this.refreshMenu.run();
        setting.changed();
    }

    private void showChoices(String title, String[] labels, boolean[] ticked, Runnable save) {
        show(new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(title)
            .setMultiChoiceItems(labels, ticked, (dialog, index, checked) -> ticked[index] = checked)
            .setPositiveButton(text("hx_menu_save", "Save"), (dialog, which) -> save.run())
            .setNegativeButton(cancelLabel(), null));
    }

    private void showHomeNotLoaded(String title) {
        showMessage(title, text("hx_moviebox_home_not_loaded", "Open Home once to list what it shows"));
    }

    private void showMessage(String title, String message) {
        show(new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(title)
            .setMessage(message)
            .setPositiveButton(android.R.string.ok, null));
    }

    private void show(AlertDialog.Builder builder) {
        this.style.styleDialog(builder.show());
    }

    private String otherRegionTitle() {
        return text("hx_moviebox_other_region_rows", "From another region");
    }

    private String cancelLabel() {
        return text("hx_menu_cancel", "Cancel");
    }

    private String text(String name, String english) {
        return MenuStrings.text(this.activity, name, english);
    }

}
