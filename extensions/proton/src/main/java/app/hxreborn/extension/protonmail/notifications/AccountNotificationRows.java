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
package app.hxreborn.extension.protonmail.notifications;

import java.util.List;

import android.view.View;

import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.SettingsScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class AccountNotificationRows {

    static final String SUMMARY = "Notifies about new mail in this account.";

    private AccountNotificationRows() {
    }

    public static void add(SettingsScreen screen, List<View> rows) {
        int index = 0;
        for (SignedInAccount account : AccountNotifications.cachedAccounts()) {
            final String userId = account.userId();
            rows.add(screen.switchRow(PatchesIcons.account(index++), account.email(), SUMMARY,
                    AccountNotifications.isEnabled(userId),
                    screen.setting(AccountNotifications.enabledKey(userId), RestartPolicy.LIVE,
                            () -> AccountNotifications.isEnabled(userId)),
                    (checked) -> AccountNotifications.setEnabled(userId, checked)));
        }
        AccountNotifications.refreshAccounts(screen::recreateContent);
    }

}
