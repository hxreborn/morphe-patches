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
package app.hxreborn.extension.protonmail.settings;

import java.util.ArrayList;
import java.util.List;

import android.view.View;
import android.widget.LinearLayout;

import app.hxreborn.extension.proton.settings.SettingsScreen;
import app.hxreborn.extension.shared.patchesmenu.LargeTitlePage;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;

final class AccountsPage {

    static final String KEY = "accounts_page";

    static final String TITLE = "Accounts";

    private static final String SWIPE_SECTION = "Swipe to switch";

    private static final String NOTIFICATIONS_SECTION = "Notifications";

    private final SettingsScreen screen;

    private final LinearLayout column;

    AccountsPage(SettingsScreen screen) {
        this.screen = screen;
        this.column = MenuLayout.createColumn(screen.activity());
    }

    void open() {
        showRows();
        this.screen.openPage(LargeTitlePage.create(this.screen, TITLE, this.column));
    }

    private void showRows() {
        this.column.removeAllViews();
        final List<View> swipeRows = new ArrayList<>();
        MailSettings.addSwipeToSwitchAccountsRows(this.screen, swipeRows, this::showRows);
        this.screen.addSection(this.column, SWIPE_SECTION, swipeRows);
        final List<View> notificationRows = new ArrayList<>();
        MailSettings.addAccountNotificationsRows(this.screen, notificationRows, this::showRows);
        this.screen.addSection(this.column, NOTIFICATIONS_SECTION, notificationRows);
    }

}
