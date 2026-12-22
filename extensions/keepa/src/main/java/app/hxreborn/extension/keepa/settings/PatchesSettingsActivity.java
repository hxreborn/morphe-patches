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
package app.hxreborn.extension.keepa.settings;

import java.util.Arrays;
import java.util.Collection;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import app.hxreborn.extension.keepa.PatchSettings;
import app.hxreborn.extension.keepa.theme.StartupTheme;
import app.hxreborn.extension.shared.hostedcomponents.HostedComponents;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final int SCREEN_REQUEST = 1;

    private static final String ACCOUNTS_ACTIVITY = "app.hxreborn.extension.keepa.accounts.AccountsActivity";

    private static final String WISHLIST_ACTIVITY = "app.hxreborn.extension.keepa.wishlist.WishlistActivity";

    private static final String OPERATION_QUEUED_STATE = "hx_keepa_operation_queued";

    private SettingsStyle style;

    private SettingsRows rows;

    private boolean operationQueued;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null && savedInstanceState.getBoolean(OPERATION_QUEUED_STATE)) {
            closeForQueuedOperation();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean(OPERATION_QUEUED_STATE, this.operationQueued);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SCREEN_REQUEST && resultCode == RESULT_OK) {
            closeForQueuedOperation();
        }
    }

    private void closeForQueuedOperation() {
        this.operationQueued = true;
        finish();
    }

    @Override
    protected AlertDialog showDialog(AlertDialog.Builder builder) {
        if (this.operationQueued) {
            builder.setCancelable(false);
        }
        return super.showDialog(builder);
    }

    @Override
    protected View createContent() {
        LinearLayout column = MenuLayout.createColumn(this);
        column.setPadding(this.style.dp(SettingsStyle.SCREEN_INSET_DP), 0, this.style.dp(SettingsStyle.SCREEN_INSET_DP),
                this.style.dp(CONTENT_BOTTOM_PADDING_DP));

        LinearLayout screens = this.rows.card();
        if (AppliedPatches.multipleAccounts()) {
            addScreenRow(screens, "hx_keepa_ic_accounts", text("hx_keepa_menu_accounts", "Accounts"),
                    text("hx_keepa_menu_accounts_description", "Manages Keepa accounts"), ACCOUNTS_ACTIVITY);
        }
        if (AppliedPatches.wishlistSync()) {
            addScreenRow(screens, "hx_keepa_ic_wishlist", text("hx_keepa_menu_wishlist", "Amazon wishlist"),
                    text("hx_keepa_menu_wishlist_description", "Tracks the products on a wishlist"), WISHLIST_ACTIVITY);
        }
        if (screens.getChildCount() > 0) {
            column.addView(screens);
        }

        LinearLayout appearance = this.rows.card();
        if (AppliedPatches.amoledTheme()) {
            addSwitchRow(appearance, "hx_keepa_ic_amoled", AppliedPatches.amoledThemeName(),
                    text("hx_keepa_menu_amoled_description", "Uses pure black in the dark theme"),
                    PatchSettings.AMOLED_THEME);
        }
        addSection(column, text("hx_keepa_menu_appearance", "Appearance"), appearance);

        LinearLayout products = this.rows.card();
        if (AppliedPatches.offerCounts()) {
            addSwitchRow(products, "hx_keepa_ic_offer_counts", AppliedPatches.offerCountsName(),
                    text("hx_keepa_menu_offer_counts_description", "Shows new and used offer counts"),
                    PatchSettings.OFFER_COUNTS);
        }
        if (AppliedPatches.priceIncrease()) {
            addSwitchRow(products, "hx_keepa_ic_price_increase", AppliedPatches.priceIncreaseName(),
                    text("hx_keepa_menu_price_increase_description", "Adds the rise option to price watches"),
                    PatchSettings.PRICE_INCREASE);
        }
        addSection(column, text("hx_keepa_menu_products", "Products"), products);

        column.addView(this.rows.resetButton(this::confirmReset));

        this.rows.addAboutSection(column, aboutRows());
        return column;
    }

    private void addScreenRow(LinearLayout card, String icon, String title, String description, String activity) {
        this.rows.pageRow(card, icon, title, description, () -> openScreen(activity));
    }

    private void addSwitchRow(LinearLayout card, String icon, String patchName, String description, String key) {
        this.rows.patchSwitchRow(card, icon, patchName, description, PatchSettings.isEnabled(this, key),
                setting(key, RestartPolicy.REQUIRED, () -> PatchSettings.isEnabled(this, key)),
                (enabled) -> saveSwitch(key, enabled));
    }

    private void saveSwitch(String key, boolean enabled) {
        PatchSettings.setEnabled(this, key, enabled);
        StartupTheme.selectLaunchScreen(this);
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        column.addView(this.rows.sectionHeader(title));
        column.addView(card);
    }

    private void openScreen(String activity) {
        Intent intent = HostedComponents.routeOrShowUnreachableMessage(this, new Intent().setClassName(this, activity));
        if (intent != null) {
            startActivityForResult(intent, SCREEN_REQUEST);
        }
    }

    private String text(String name, String english) {
        return MenuStrings.text(this, name, english);
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return Arrays.asList(AppliedPatches.disableTrackingName(), AppliedPatches.multipleAccountsName(),
                AppliedPatches.wishlistSyncName());
    }

    @Override
    protected void initializeSettings() {
    }

    @Override
    protected app.hxreborn.extension.shared.patchesmenu.SettingsStyle createStyle() {
        this.style = new SettingsStyle(this);
        return this.style;
    }

    @Override
    protected app.hxreborn.extension.shared.patchesmenu.SettingsRows createRows(
            app.hxreborn.extension.shared.patchesmenu.SettingsStyle style) {
        this.rows = new SettingsRows(this, this.style);
        return this.rows;
    }

    @Override
    protected SharedPreferences preferencesForRestart() {
        return PatchSettings.preferences(this);
    }

    @Override
    protected boolean resetToDefaults() {
        boolean saved = PatchSettings.resetToDefaults(this);
        StartupTheme.selectLaunchScreen(this);
        return saved;
    }

    @Override
    protected String logTag() {
        return PatchSettings.LOG_TAG;
    }

    @Override
    protected String restartMessage() {
        CharSequence app = getApplicationInfo().loadLabel(getPackageManager());
        return MenuStrings.text(this, "hx_keepa_menu_restart_message", "%1$s must restart to apply the change", app);
    }

}
