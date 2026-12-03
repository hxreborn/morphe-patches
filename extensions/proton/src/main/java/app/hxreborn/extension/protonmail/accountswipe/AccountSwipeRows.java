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
package app.hxreborn.extension.protonmail.accountswipe;

import java.util.List;

import android.view.View;

import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.SettingsScreen;
import app.hxreborn.extension.protonmail.settings.MailSettings;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class AccountSwipeRows {

    private AccountSwipeRows() {
    }

    public static void add(SettingsScreen screen, List<View> rows) {
        screen.reportPatchState(MailSettings.swipeToSwitchAccountsName(), true);
        rows.add(screen.choiceRow(PatchesIcons.SWIPE, AvatarSwitchStyleDialog.TITLE,
                AccountAvatarSwipe.getSwitchStyle().getLabel(),
                screen.setting(AccountAvatarSwipe.SWITCH_STYLE_KEY, RestartPolicy.LIVE,
                        AccountAvatarSwipe::getSwitchStyle),
                (change) -> AvatarSwitchStyleDialog.show(screen.activity(), () -> {
                    screen.recreateContent();
                    change.changed();
                })));
        rows.add(screen.switchRow(PatchesIcons.VIBRATE, "Vibrate on switch", "Vibrates when the account changes.",
                AccountAvatarSwipe.isHapticFeedbackEnabled(), screen.setting(AccountAvatarSwipe.HAPTIC_FEEDBACK_KEY,
                        RestartPolicy.LIVE, AccountAvatarSwipe::isHapticFeedbackEnabled),
                AccountAvatarSwipe::setHapticFeedbackEnabled));
    }

}
