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

import java.util.Collection;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import app.hxreborn.extension.keepa.PatchSettings;
import app.hxreborn.extension.keepa.theme.StartupTheme;
import app.hxreborn.extension.shared.hostedcomponents.HostedComponents;
import app.hxreborn.extension.shared.patchesmenu.AppliedPatchNames;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    private static final int SCREEN_REQUEST = 1;

    private static final String ACCOUNTS_ACTIVITY = "app.hxreborn.extension.keepa.accounts.AccountsActivity";

    private static final String WISHLIST_ACTIVITY = "app.hxreborn.extension.keepa.wishlist.WishlistActivity";

    private static final String OPERATION_QUEUED_STATE = "hx_keepa_operation_queued";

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
        SectionCards<SettingSection> cards = new SectionCards<>(this, SettingSection.class);
        LinearLayout tracking = cards.card(SettingSection.TRACKING);
        if (AppliedPatches.isApplied(AppliedPatches.MULTIPLE_ACCOUNTS)) {
            addScreenRow(tracking, "hx_keepa_ic_accounts", AppliedPatches.MULTIPLE_ACCOUNTS,
                    text("hx_keepa_menu_accounts", "Accounts"),
                    text("hx_keepa_menu_accounts_description", "Manages Keepa accounts"), ACCOUNTS_ACTIVITY);
        }
        if (AppliedPatches.isApplied(AppliedPatches.WISHLIST_SYNC)) {
            addScreenRow(tracking, "hx_keepa_ic_wishlist", AppliedPatches.WISHLIST_SYNC,
                    text("hx_keepa_menu_wishlist", "Amazon wishlist"),
                    text("hx_keepa_menu_wishlist_description", "Tracks the products on a wishlist"), WISHLIST_ACTIVITY);
        }
        for (PatchToggle toggle : PatchToggle.values()) {
            cards.addSwitch(toggle.section, toggle);
        }
        return createSectionedContent(cards.sections(), this::confirmReset);
    }

    private void addScreenRow(LinearLayout card, String icon, String patchKey, String title, String description,
            String activity) {
        rows().patchPageRow(card, patchKey, icon, AppliedPatches.name(patchKey), title, description,
                () -> openScreen(activity));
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
        return AppliedPatchNames.of(AppliedPatches.keys(), AppliedPatches::name);
    }

    @Override
    protected void initializeSettings() {
    }

    @Override
    protected app.hxreborn.extension.shared.patchesmenu.SettingsStyle createStyle() {
        return new SettingsStyle(this);
    }

    @Override
    protected SharedPreferences preferencesForRestart() {
        return PatchSettings.preferences(this);
    }

    @Override
    protected boolean resetToDefaults() {
        boolean saved = PatchSettings.resetToDefaults(this);
        deselectWishlist(this);
        StartupTheme.selectLaunchScreen(this);
        return saved;
    }

    private static void deselectWishlist(Context context) {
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
