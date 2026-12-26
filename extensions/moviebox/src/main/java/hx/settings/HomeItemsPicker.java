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
        String[] labels = new String[categories.size()];
        boolean[] ticked = new boolean[categories.size()];
        for (int index = 0; index < labels.length; index++) {
            labels[index] = categories.get(index).name;
            ticked[index] = saved.contains(categories.get(index).code);
        }
        showChoices(categoriesTitle(), labels, ticked, () -> {
            Set<String> hidden = new HashSet<>(saved);
            boolean everyCategoryWithRowsHidden = true;
            for (int index = 0; index < ticked.length; index++) {
                if (ticked[index]) {
                    hidden.add(categories.get(index).code);
                } else {
                    hidden.remove(categories.get(index).code);
                    everyCategoryWithRowsHidden &= !categories.get(index).hasRows();
                }
            }
            if (!hidden.equals(saved) && HiddenHomeItems.saveCategories(this.activity, hidden)) {
                if (everyCategoryWithRowsHidden) {
                    Notices.show(text("hx_moviebox_one_category_stays", "Home always keeps one category"));
                }
                finishSaving(setting);
            }
        });
    }

    void showRowCategories(RestartSetting setting) {
        List<HomeCategory> categories = new ArrayList<>();
        for (HomeCategory category : offeredCategories()) {
            if (category.hasRows()) {
                categories.add(category);
            }
        }
        if (categories.isEmpty()) {
            showHomeNotLoaded(rowsTitle());
            return;
        }
        List<HomeRow> hidden = HiddenHomeItems.rows(this.activity);
        CharSequence[] labels = new CharSequence[categories.size()];
        for (int index = 0; index < labels.length; index++) {
            labels[index] = labelWithHiddenRows(categories.get(index), hidden);
        }
        show(new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(rowsTitle())
            .setItems(labels, (dialog, index) -> showRows(categories.get(index), setting))
            .setNegativeButton(cancelLabel(), null));
    }

    private CharSequence labelWithHiddenRows(HomeCategory category, List<HomeRow> hidden) {
        int count = 0;
        for (HomeRow row : hidden) {
            count += row.isInCategory(category.tabId) ? 1 : 0;
        }
        if (count == 0) {
            return category.name;
        }
        SpannableStringBuilder sb = new SpannableStringBuilder(category.name).append(COUNT_GAP);
        int start = sb.length();
        sb.append(hiddenCount(count));
        sb.setSpan(new ForegroundColorSpan(this.style.accentText), start, sb.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return sb;
    }

    private void showRows(HomeCategory category, RestartSetting setting) {
        HomeCatalog catalog = new HomeCatalog(this.activity);
        List<HomeRow> rows = catalog.rows(category.tabId);
        if (rows.isEmpty()) {
            showMessage(category.name, catalog.isRecorded(category.tabId)
                    ? text("hx_moviebox_category_without_rows", "This category has no rows to hide")
                    : text("hx_moviebox_category_not_loaded", "Open this category on Home once to list its rows"));
            return;
        }
        List<HomeRow> saved = HiddenHomeItems.rows(this.activity);
        String[] labels = new String[rows.size()];
        boolean[] ticked = new boolean[rows.size()];
        for (int index = 0; index < labels.length; index++) {
            labels[index] = rowLabel(rows.get(index));
            ticked[index] = rows.get(index).isIn(saved);
        }
        boolean[] before = ticked.clone();
        showChoices(category.name, labels, ticked, () -> {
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

    private String cancelLabel() {
        return text("hx_menu_cancel", "Cancel");
    }

    private String text(String name, String english) {
        return MenuStrings.text(this.activity, name, english);
    }

}
