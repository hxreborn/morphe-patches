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
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import app.hxreborn.extension.deepseek.settings.PatchesSettingsActivity;
import app.hxreborn.extension.shared.patchesmenu.LargeTitlePage;
import app.hxreborn.extension.shared.patchesmenu.MenuConfirmation;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class AccountsPage {

    private static final String CURRENT_ICON = "hx_deepseek_ic_account_current";

    private static final String ACCOUNT_ICON = "hx_deepseek_ic_avatar";

    private static final String ADD_ICON = "hx_deepseek_ic_account_add";

    private static final String REMOVE_ICON = "hx_deepseek_ic_account_remove";

    private static final String ADD_KEY = "add_account";

    private final PatchesMenuScreen menu;

    private final Activity activity;

    private final AccountSwitcher switcher;

    private final LinearLayout column;

    AccountsPage(PatchesMenuScreen menu, AccountSwitcher switcher) {
        this.menu = menu;
        this.activity = menu.activity();
        this.switcher = switcher;
        this.column = MenuLayout.createColumn(this.activity);
    }

    void open() {
        showRows();
        View page = LargeTitlePage.create(this.menu, text("title", "Accounts"), this.column);
        page.setTag(PatchesSettingsActivity.ACCOUNTS_PAGE_TAG);
        this.menu.openPage(page);
    }

    private void showRows() {
        SettingsRows rows = this.menu.rows();
        SavedAccount current = this.switcher.current();
        this.column.removeAllViews();
        LinearLayout list = rows.card();
        if (current != null) {
            addCurrentRow(list, current);
        }
        for (SavedAccount account : this.switcher.others()) {
            addSavedRow(list, account);
        }
        if (list.getChildCount() > 0) {
            this.column.addView(rows.sectionHeader(text("saved", "Saved accounts")));
            this.column.addView(list);
        }
        if (current != null) {
            LinearLayout actions = rows.card();
            rows.actionRow(actions, ADD_KEY, ADD_ICON, text("add_title", "Add another account"),
                    text("add_description", "Keeps the current account signed in"), () -> confirmAdd(current));
            this.column.addView(rows.sectionHeader(text("new", "New account")));
            this.column.addView(actions);
        }
        rows.footerNote(this.column,
                text("note", "Each account keeps its own chats, custom instructions, greeting, wallpaper, "
                        + "assistant picture and emoji rain"));
    }

    private void addCurrentRow(LinearLayout list, SavedAccount account) {
        LinearLayout row = this.menu.rows()
            .patchRow(list, account.id, CURRENT_ICON, label(account), text("current_description", "Current account"));
        ((ImageView) row.getChildAt(0))
            .setImageDrawable(this.menu.style().hostIcon(CURRENT_ICON, this.menu.style().accent));
    }

    private void addSavedRow(LinearLayout list, SavedAccount account) {
        String description = account.isReadable() ? text("switch_description", "Tap to switch")
                : text("unreadable_description", "Can't be opened. Remove it and sign in again");
        LinearLayout row = this.menu.rows()
            .actionRow(list, account.id, ACCOUNT_ICON, label(account), description, () -> confirmSwitch(account));
        SettingsStyle style = this.menu.style();
        View remove = style.iconButton(style.hostIcon(REMOVE_ICON, style.secondaryText),
                text("remove_label", "Remove %1$s", label(account)), () -> confirmRemove(account));
        int size = style.dp(SettingsStyle.BACK_TOUCH_TARGET_DP);
        row.addView(remove, new LinearLayout.LayoutParams(size, size));
    }

    private void confirmSwitch(SavedAccount account) {
        if (!account.isReadable()) {
            toast("open_failed", "Couldn't open this saved account. Remove it and sign in again");
            return;
        }
        this.menu.confirm(MenuConfirmation.action(this.activity, text("switch_title", "Switch account?"),
                text("switch_message", "The app restarts and opens %1$s", label(account)),
                text("switch_confirm", "Switch"), () -> restartIfReady(this.switcher.prepareSwitch(account))));
    }

    private void confirmAdd(SavedAccount current) {
        this.menu
            .confirm(MenuConfirmation.action(this.activity, text("add_confirm_title", "Add another account?"),
                    text("add_message",
                            "The app restarts at the sign-in screen. %1$s is saved in this list and "
                                    + "not signed out",
                            label(current)),
                    text("add_confirm", "Continue"), () -> restartIfReady(this.switcher.prepareSignIn())));
    }

    private void confirmRemove(SavedAccount account) {
        this.menu.confirm(MenuConfirmation.action(this.activity, text("remove_title", "Remove from this list?"),
                text("remove_message",
                        "Removes the sign-in, custom instructions, greeting, wallpaper, assistant picture and "
                                + "emoji rain saved on this device for %1$s. The account and its chats are not deleted",
                        label(account)),
                text("remove_confirm", "Remove"), () -> remove(account)));
    }

    private void remove(SavedAccount account) {
        if (!this.switcher.remove(account)) {
            toast("remove_failed", "Couldn't remove the account. Try again");
        }
        showRows();
    }

    private void restartIfReady(boolean ready) {
        if (ready) {
            this.switcher.restart(this.activity);
        } else {
            toast("save_failed", "Couldn't save the account. Nothing was changed");
        }
    }

    private String label(SavedAccount account) {
        return account.label.isEmpty() ? text("unnamed", "Saved account") : account.label;
    }

    private void toast(String name, String english) {
        Toast.makeText(this.activity, text(name, english), Toast.LENGTH_LONG).show();
    }

    private String text(String name, String english, Object... arguments) {
        return MenuStrings.text(this.activity, "hx_deepseek_accounts_" + name, english, arguments);
    }

}
