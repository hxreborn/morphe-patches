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
package app.hxreborn.extension.aliexpress.settings;

import java.util.Collection;
import java.util.Currency;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.aliexpress.PatchSettings;
import app.hxreborn.extension.aliexpress.navigation.NavigationTab;
import app.hxreborn.extension.shared.patchesmenu.AppliedPatchNames;
import app.hxreborn.extension.shared.patchesmenu.MenuRestart;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;

@SuppressWarnings("deprecation")
final class PatchesSettingsDialog extends PatchesSettingsDialogBase {

    private static final String HIDE_NAVIGATION_BUTTONS_PATCH = "hideNavigationButtons";

    private static final String CHECKOUT_CURRENCY_PATCH = "chooseCheckoutCurrency";

    private static final String HIDE_NAVIGATION_BUTTONS_ICON = "hx_aliexpress_ic_bottom_navigation";

    private static final String CHECKOUT_CURRENCY_ICON = "hx_aliexpress_ic_currency";

    private static final String REWARD_CHECKS_ICON = "hx_aliexpress_ic_timer";

    private final Activity activity;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final Dialog dialog;

    private final ScrollView scroll;

    PatchesSettingsDialog(Activity activity, TextView nativeTitle) {
        super(activity, createMenuDialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar));
        this.activity = activity;
        configureRestart(MenuStrings.text(activity, "hx_aliexpress_restart_message",
                "AliExpress must restart to apply the change"), PatchSettings.LOG_TAG, this::restartApp);
        this.style = new SettingsStyle(activity, nativeTitle);
        this.rows = new SettingsRows(activity, this.style);
        this.dialog = dialog();
        this.dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.scroll = new ScrollView(activity);
    }

    void show() {
        View root = createLargeTitleScreen(PatchesMenu.SETTINGS_ROW_TITLE, this.scroll);
        refreshContent(this.scroll);
        root.setBackgroundColor(this.style.screenBackground);
        root.setOnApplyWindowInsetsListener(PatchesSettingsDialog::applySystemBarInsets);
        this.dialog.setContentView(root);
        this.dialog.show();
        Window window = this.dialog.getWindow();
        if (window == null) {
            return;
        }
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        window.setBackgroundDrawable(new ColorDrawable(this.style.screenBackground));
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
                | WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(this.style.screenBackground);
        window.setNavigationBarColor(navigationBarColor());
        window.getDecorView().setSystemUiVisibility(systemBarIconFlags());
    }

    private int navigationBarColor() {
        return (this.style.lightScreen && Build.VERSION.SDK_INT < Build.VERSION_CODES.O) ? Color.BLACK
                : this.style.screenBackground;
    }

    private int systemBarIconFlags() {
        if (!this.style.lightScreen) {
            return View.SYSTEM_UI_FLAG_VISIBLE;
        }
        int flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        return flags;
    }

    @Override
    protected View createContent() {
        SectionCards<SettingSection> cards = new SectionCards<>(this, SettingSection.class);
        for (PatchToggle toggle : PatchToggle.values()) {
            LinearLayout row = cards.addSwitch(toggle.section, toggle);
            if (row == null) {
                continue;
            }
            if (toggle == PatchToggle.REMOVE_BUNDLE_DEALS) {
                addSuperDealsSwitch(cards.card(toggle.section));
            } else if (toggle == PatchToggle.FLOATING_NAVIGATION_BAR) {
                addNavigationBarRow(this, cards.card(toggle.section), row);
            }
        }
        LinearLayout rewards = cards.card(SettingSection.REWARDS);
        if (rewards.getChildCount() > 0) {
            addRewardChecksRow(rewards);
            addRewardMessagesSwitch(rewards);
        }
        if (AppliedPatches.isApplied(HIDE_NAVIGATION_BUTTONS_PATCH)) {
            addHiddenTabsRow(cards.card(SettingSection.NAVIGATION));
        }
        if (AppliedPatches.isApplied(CHECKOUT_CURRENCY_PATCH)) {
            addCheckoutCurrencyRow(cards.card(SettingSection.CHECKOUT));
        }
        return createSectionedContent(cards.sections(), () -> confirmReset(PatchSettings::resetToDefaults));
    }

    @Override
    public SettingsStyle style() {
        return this.style;
    }

    @Override
    public SettingsRows rows() {
        return this.rows;
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return AppliedPatchNames.of(AppliedPatches.keys(), AppliedPatches::name);
    }

    private void addSuperDealsSwitch(LinearLayout card) {
        String key = AppliedPatches.HIDE_SUPER_DEALS;
        this.rows.switchRow(card, "hx_aliexpress_ic_deals",
                MenuStrings.text(this.activity, "hx_aliexpress_hide_super_deals", "Hide SuperDeals"),
                MenuStrings.text(this.activity, "hx_aliexpress_hide_super_deals_summary",
                        "Hides the SuperDeals tile on Home"),
                PatchSettings.isEnabled(key), setting(key, RestartPolicy.LIVE, () -> PatchSettings.isEnabled(key)),
                (checked) -> PatchSettings.setEnabled(key, checked));
    }

    private void addHiddenTabsRow(LinearLayout card) {
        String name = AppliedPatches.name(HIDE_NAVIGATION_BUTTONS_PATCH);
        this.rows.choiceRow(card, HIDE_NAVIGATION_BUTTONS_ICON, MenuStrings.patchName(this.activity, name),
                MenuStrings.patchDescription(this.activity, name,
                        AppliedPatches.description(HIDE_NAVIGATION_BUTTONS_PATCH)),
                setting(AppliedPatches.HIDE_NAVIGATION_BUTTONS, RestartPolicy.REQUIRED, PatchSettings::hiddenTabs),
                this::showHiddenTabSelection);
    }

    private void addCheckoutCurrencyRow(LinearLayout card) {
        String name = AppliedPatches.name(CHECKOUT_CURRENCY_PATCH);
        String saved = PatchSettings.checkoutCurrency();
        this.rows.choiceRow(card, CHECKOUT_CURRENCY_ICON, MenuStrings.patchName(this.activity, name),
                MenuStrings.text(this.activity, "hx_aliexpress_checkout_currency_summary",
                        "Used only for checkout and payment"),
                saved.isEmpty() ? checkoutCurrencyLabel(saved) : saved,
                setting(PatchSettings.CHECKOUT_CURRENCY_KEY, RestartPolicy.LIVE, PatchSettings::checkoutCurrency),
                this::showCheckoutCurrencySelection);
        this.rows.patchStates().report(name, !saved.isEmpty());
    }

    private void showCheckoutCurrencySelection(RestartSetting change) {
        List<String> currencies = PatchSettings.CHECKOUT_CURRENCIES;
        String[] labels = new String[currencies.size()];
        for (int index = 0; index < labels.length; index++) {
            labels[index] = checkoutCurrencyLabel(currencies.get(index));
        }
        showChoices(change, MenuStrings.patchName(this.activity, AppliedPatches.name(CHECKOUT_CURRENCY_PATCH)), labels,
                currencies.indexOf(PatchSettings.checkoutCurrency()),
                (shown, index) -> PatchSettings.setCheckoutCurrency(currencies.get(index)));
    }

    private AlertDialog showChoices(RestartSetting change, String title, String[] labels, int checked,
            DialogInterface.OnClickListener save) {
        AlertDialog selection = new AlertDialog.Builder(this.activity, this.style.dialogTheme()).setTitle(title)
            .setSingleChoiceItems(labels, checked, (shown, index) -> {
                save.onClick(shown, index);
                change.changed();
                shown.dismiss();
                refreshContent(this.scroll);
            })
            .setNegativeButton(MenuStrings.text(this.activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        this.style.styleDialog(selection);
        return selection;
    }

    private String checkoutCurrencyLabel(String currency) {
        if (currency.isEmpty()) {
            return MenuStrings.text(this.activity, "hx_aliexpress_checkout_currency_app", "App currency");
        }
        return Currency.getInstance(currency).getDisplayName() + " (" + currency + ")";
    }

    private void addRewardChecksRow(LinearLayout card) {
        int minutes = PatchSettings.rewardCheckMinutes();
        boolean onReturn = minutes == PatchSettings.CHECK_ON_RETURN;
        TextView value = this.rows.choiceRow(card, REWARD_CHECKS_ICON, rewardChecksTitle(),
                MenuStrings.text(this.activity, "hx_aliexpress_reward_checks_summary",
                        "Sets how often rewards are checked"),
                onReturn ? MenuStrings.text(this.activity, "hx_aliexpress_reward_checks_on_open", "On open")
                        : rewardChecksLabel(minutes),
                setting(PatchSettings.REWARD_CHECK_MINUTES_KEY, RestartPolicy.LIVE, PatchSettings::rewardCheckMinutes),
                this::showRewardChecksSelection);
        this.rows.showAsDefault(value, onReturn);
        if (!onReturn) {
            this.rows.addRiskMark((LinearLayout) SettingsRows.lastRow(card), rewardChecksRisk());
        }
    }

    private void addRewardMessagesSwitch(LinearLayout card) {
        String key = AppliedPatches.SHOW_REWARD_MESSAGES;
        this.rows.switchRow(card, "hx_aliexpress_ic_messages",
                MenuStrings.text(this.activity, "hx_aliexpress_reward_messages", "Show reward messages"),
                MenuStrings.text(this.activity, "hx_aliexpress_reward_messages_summary",
                        "Shows a short message when rewards are collected"),
                PatchSettings.isEnabled(key), setting(key, RestartPolicy.LIVE, () -> PatchSettings.isEnabled(key)),
                (checked) -> PatchSettings.setEnabled(key, checked));
    }

    private void showRewardChecksSelection(RestartSetting change) {
        List<Integer> choices = PatchSettings.REWARD_CHECK_MINUTES;
        String[] labels = new String[choices.size()];
        for (int index = 0; index < labels.length; index++) {
            labels[index] = rewardChecksLabel(choices.get(index));
        }
        AlertDialog selection = showChoices(change, rewardChecksTitle(), labels,
                choices.indexOf(PatchSettings.rewardCheckMinutes()),
                (shown, index) -> PatchSettings.setRewardCheckMinutes(choices.get(index)));
        this.rows.addRiskMarks(selection.getListView(), choices.indexOf(PatchSettings.CHECK_ON_RETURN) + 1,
                rewardChecksRisk());
    }

    private String rewardChecksRisk() {
        return MenuStrings.text(this.activity, "hx_aliexpress_reward_checks_risk",
                "Checks for rewards by itself while the app is open. "
                        + "AliExpress may notice the regular requests, so a longer gap is safer");
    }

    private String rewardChecksTitle() {
        return MenuStrings.text(this.activity, "hx_aliexpress_reward_checks", "Check for rewards");
    }

    private String rewardChecksLabel(int minutes) {
        return switch (minutes) {
            case PatchSettings.CHECK_ON_RETURN -> MenuStrings.text(this.activity, "hx_aliexpress_reward_checks_return",
                    "When the app opens or comes back");
            case 1 -> MenuStrings.text(this.activity, "hx_aliexpress_reward_checks_minute", "Every minute");
            default ->
                MenuStrings.text(this.activity, "hx_aliexpress_reward_checks_minutes", "Every %1$s minutes", minutes);
        };
    }

    private void showHiddenTabSelection(RestartSetting change) {
        List<NavigationTab> tabs = PatchSettings.offeredTabs();
        Set<NavigationTab> saved = PatchSettings.hiddenTabs();
        Set<NavigationTab> hidden = EnumSet.copyOf(saved);
        String[] labels = new String[tabs.size()];
        boolean[] checked = new boolean[tabs.size()];
        for (int index = 0; index < tabs.size(); index++) {
            labels[index] = PatchSettings.tabLabel(tabs.get(index), this.activity);
            checked[index] = saved.contains(tabs.get(index));
        }
        AlertDialog selection = new AlertDialog.Builder(this.activity)
            .setTitle(MenuStrings.patchName(this.activity, AppliedPatches.name(HIDE_NAVIGATION_BUTTONS_PATCH)))
            .setMultiChoiceItems(labels, checked, (shown, index, enabled) -> {
                if (enabled) {
                    hidden.add(tabs.get(index));
                } else {
                    hidden.remove(tabs.get(index));
                }
            })
            .setPositiveButton(MenuStrings.text(this.activity, "hx_menu_save", "Save"), (shown, which) -> {
                if (hidden.equals(saved)) {
                    return;
                }
                PatchSettings.setHiddenTabs(hidden);
                change.changed();
            })
            .setNegativeButton(MenuStrings.text(this.activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        styleConfirmation(selection);
    }

    private static void addNavigationBarRow(PatchesMenuScreen menu, LinearLayout card, View floatingBarSwitch) {
    }

    @Override
    protected void styleConfirmation(AlertDialog dialog) {
        super.styleConfirmation(dialog);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(this.style.accentText);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(this.style.accentText);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTypeface(this.style.medium);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTypeface(this.style.medium);
    }

    private void restartApp() {
        MenuRestart.restart(this.activity, this.activity.getSharedPreferences(PatchSettings.PREFERENCES_NAME,
                android.content.Context.MODE_PRIVATE), PatchSettings.LOG_TAG);
    }

    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

}
