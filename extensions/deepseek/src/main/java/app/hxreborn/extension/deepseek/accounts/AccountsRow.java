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
package app.hxreborn.extension.deepseek.accounts;

import android.app.Activity;
import android.widget.LinearLayout;

import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;

@SuppressWarnings("unused")
public final class AccountsRow {

    private static final String ICON = "hx_deepseek_ic_accounts";

    private AccountsRow() {
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu) {
        Activity activity = menu.activity();
        String name = AppliedPatches.name(AppliedPatches.ACCOUNT_SWITCHER);
        menu.rows().patchStates().report(name, true);
        menu.rows()
            .pageRow(
                    card, AppliedPatches.ACCOUNT_SWITCHER, ICON, MenuStrings.patchName(activity, name), MenuStrings
                        .patchDescription(activity, name, AppliedPatches.description(AppliedPatches.ACCOUNT_SWITCHER)),
                    () -> openPage(menu));
    }

    public static void openPage(PatchesMenuScreen menu) {
        new AccountsPage(menu, AccountSwitcher.create(menu.activity().getApplicationContext())).open();
    }

}
