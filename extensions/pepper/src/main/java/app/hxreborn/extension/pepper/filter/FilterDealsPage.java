/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.pepper.filter;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.pepper.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.LargeTopAppBar;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@SuppressWarnings("unused")
public final class FilterDealsPage {

    private static final String PATCH_NAME = "Filter deals";

    private static final String ICON = "hx_pepper_ic_tune";

    private static final int MAX_PRICE_FRACTION_DIGITS = 2;

    private static final int NOTE_TOP_MARGIN_DP = 16;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private final Activity activity;

    private final PatchesSettingsDialogBase menu;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final SharedPreferences preferences;

    private final Runnable refreshMenu;

    private final LinearLayout rules;

    private FilterDealsPage(PatchesSettingsDialogBase menu, Runnable refreshMenu) {
        this.activity = menu.activity();
        this.menu = menu;
        this.style = menu.style();
        this.rows = menu.rows();
        this.preferences = PatchSettings.preferences(this.activity);
        this.refreshMenu = refreshMenu;
        this.rules = this.rows.card();
    }

    public static void addRow(LinearLayout card, PatchesSettingsDialogBase menu, Runnable refreshMenu) {
        Activity activity = menu.activity();
        int count = FilterRules.read(PatchSettings.preferences(activity)).count();
        menu.rows().patchStates().report(PATCH_NAME, count > 0);
        menu.rows()
            .pageRow(card, ICON, title(activity), ruleSummary(activity, count),
                    () -> menu.openPage(new FilterDealsPage(menu, refreshMenu).create()));
    }

    private static String title(Activity activity) {
        return MenuStrings.text(activity, "hx_pepper_filter_title", PATCH_NAME);
    }

    private static String ruleSummary(Activity activity, int count) {
        if (count == 0) {
            return MenuStrings.text(activity, "hx_pepper_filter_no_rules", "No rules");
        }
        if (count == 1) {
            return MenuStrings.text(activity, "hx_pepper_filter_one_rule", "1 rule");
        }
        return MenuStrings.text(activity, "hx_pepper_filter_rule_count", "%1$d rules", count);
    }

    private View create() {
        LinearLayout column = MenuLayout.createColumn(this.activity);
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        column.setPadding(inset, 0, inset, this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        column.addView(this.rows.sectionHeader(text("hx_pepper_filter_section", "Hide deals")));
        column.addView(this.rules);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        noteParams.topMargin = this.style.dp(NOTE_TOP_MARGIN_DP);
        column.addView(this.rows.note(text("hx_pepper_filter_note",
                "Rules ignore letter case. Lists already on screen change after a refresh.")), noteParams);
        showRules();
        LargeTopAppBar appBar = this.style.largeTopAppBar(title(this.activity), this.menu::closePage, null);
        ScrollView scroll = new ScrollView(this.activity);
        this.style.fadeScrollEdges(scroll);
        scroll.addView(appBar.wrapWithLargeTitle(column),
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        appBar.collapseOnScroll(scroll);
        LinearLayout page = MenuLayout.createColumn(this.activity);
        page.setBackgroundColor(this.style.screenBackground);
        page.setOnApplyWindowInsetsListener(FilterDealsPage::applySystemBarInsets);
        page.addView(appBar.pinnedRow());
        MenuLayout.addWeightedContent(page, scroll);
        return page;
    }

    private void showRules() {
        this.rules.removeAllViews();
        addListRow(FilterRules.KEYWORDS, "hx_pepper_ic_search", text("hx_pepper_filter_keywords", "Keywords"), text(
                "hx_pepper_filter_keywords_summary", "Hides deals and discussions with these words in the title."));
        addListRow(FilterRules.STORES, "hx_pepper_ic_storefront", text("hx_pepper_filter_stores", "Stores"),
                text("hx_pepper_filter_stores_summary", "Hides deals from these stores."));
        addListRow(FilterRules.MEMBERS, "hx_pepper_ic_person", text("hx_pepper_filter_members", "Members"),
                text("hx_pepper_filter_members_summary", "Hides deals and discussions these members posted."));
        addListRow(FilterRules.CATEGORIES, "hx_pepper_ic_category", text("hx_pepper_filter_categories", "Categories"),
                text("hx_pepper_filter_categories_summary", "Hides deals whose main category is in this list."));
        addMaxPriceRow();
        addMinTemperatureRow();
        addSwitchRow(FilterRules.HIDE_EXPIRED, "hx_pepper_ic_event_busy",
                text("hx_pepper_filter_hide_expired", "Hide expired deals"),
                text("hx_pepper_filter_hide_expired_summary", "Hides deals marked as expired."));
        addSwitchRow(FilterRules.ONLINE_ONLY, "hx_pepper_ic_public",
                text("hx_pepper_filter_online_only", "Online deals only"),
                text("hx_pepper_filter_online_only_summary", "Hides in-store and local deals."));
    }

    private void addListRow(String key, String icon, String title, String summary) {
        List<String> entries = FilterRules.entries(this.preferences, key);
        TextView value = this.rows.valueActionRow(this.rules, icon, title, summary,
                () -> new TextEntryDialog(this.activity, this.style, title,
                        text("hx_pepper_filter_list_hint", "One entry per line."))
                    .showList(TextUtils.join("\n", FilterRules.entries(this.preferences, key)),
                            (text) -> saveEntries(key, text)));
        value.setText(entries.isEmpty() ? off() : String.valueOf(entries.size()));
    }

    private void saveEntries(String key, String text) {
        List<String> entries = new ArrayList<>();
        for (String line : text.split("\n")) {
            String entry = line.trim();
            if (!entry.isEmpty() && !entries.contains(entry)) {
                entries.add(entry);
            }
        }
        saved(FilterRules.saveEntries(this.preferences, key, entries));
    }

    private void addMaxPriceRow() {
        Double maxPrice = FilterRules.maxPrice(this.preferences);
        String title = text("hx_pepper_filter_max_price", "Maximum price");
        TextView value = this.rows.valueActionRow(this.rules, "hx_pepper_ic_sell", title,
                text("hx_pepper_filter_max_price_summary", "Hides deals that cost more."),
                () -> new TextEntryDialog(this.activity, this.style, title, emptyTurnsOff())
                    .showPrice((maxPrice != null) ? formatPrice(maxPrice) : "", this::saveMaxPrice));
        value.setText((maxPrice != null) ? formatPrice(maxPrice) : off());
    }

    private void saveMaxPrice(String text) {
        String entry = text.trim().replace(',', '.');
        if (entry.isEmpty()) {
            saved(this.preferences.edit().remove(FilterRules.MAX_PRICE).commit());
            return;
        }
        try {
            double price = Double.parseDouble(entry);
            if (price < 0 || Double.isNaN(price) || Double.isInfinite(price)) {
                invalidNumber();
                return;
            }
            saved(this.preferences.edit().putString(FilterRules.MAX_PRICE, Double.toString(price)).commit());
        } catch (NumberFormatException ex) {
            invalidNumber();
        }
    }

    private void addMinTemperatureRow() {
        Integer minTemperature = FilterRules.minTemperature(this.preferences);
        String title = text("hx_pepper_filter_min_temperature", "Minimum temperature");
        TextView value = this.rows.valueActionRow(this.rules, "hx_pepper_ic_thermostat", title,
                text("hx_pepper_filter_min_temperature_summary", "Hides deals colder than this."),
                () -> new TextEntryDialog(this.activity, this.style, title, emptyTurnsOff()).showWholeNumber(
                        (minTemperature != null) ? String.valueOf(minTemperature) : "", this::saveMinTemperature));
        value.setText((minTemperature != null) ? minTemperature + "°" : off());
    }

    private void saveMinTemperature(String text) {
        String entry = text.trim();
        if (entry.isEmpty()) {
            saved(this.preferences.edit().remove(FilterRules.MIN_TEMPERATURE).commit());
            return;
        }
        try {
            saved(this.preferences.edit().putInt(FilterRules.MIN_TEMPERATURE, Integer.parseInt(entry)).commit());
        } catch (NumberFormatException ex) {
            invalidNumber();
        }
    }

    private void addSwitchRow(String key, String icon, String title, String summary) {
        this.rows.switchRow(this.rules, icon, title, summary, this.preferences.getBoolean(key, false),
                this.menu.setting(key, RestartPolicy.LIVE, () -> this.preferences.getBoolean(key, false)),
                (checked) -> saved(this.preferences.edit().putBoolean(key, checked).commit()));
    }

    private void saved(boolean committed) {
        if (!committed) {
            Toast
                .makeText(this.activity, text("hx_menu_save_failed", "Couldn't save settings. Try again."),
                        Toast.LENGTH_SHORT)
                .show();
        }
        showRules();
        this.refreshMenu.run();
    }

    private void invalidNumber() {
        Toast.makeText(this.activity, text("hx_pepper_filter_invalid_number", "Enter a number."), Toast.LENGTH_SHORT)
            .show();
    }

    private String emptyTurnsOff() {
        return text("hx_pepper_filter_number_hint", "Leave empty to turn this rule off.");
    }

    private String off() {
        return text("hx_pepper_filter_off", "Off");
    }

    private static String formatPrice(double price) {
        NumberFormat format = NumberFormat.getNumberInstance();
        format.setMaximumFractionDigits(MAX_PRICE_FRACTION_DIGITS);
        format.setGroupingUsed(false);
        return format.format(price);
    }

    private String text(String name, String english) {
        return MenuStrings.text(this.activity, name, english);
    }

    @SuppressWarnings("deprecation")
    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

}
