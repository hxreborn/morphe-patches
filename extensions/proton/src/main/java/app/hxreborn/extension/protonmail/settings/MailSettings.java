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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import android.view.View;

import app.hxreborn.extension.proton.settings.AppSettings;
import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.SettingsScreen;
import app.hxreborn.extension.protonmail.composer.ComposerTextSize;
import app.hxreborn.extension.protonmail.conversation.EntireMessage;
import app.hxreborn.extension.protonmail.conversation.MessageOrder;
import app.hxreborn.extension.protonmail.layout.MailListParts;
import app.hxreborn.extension.protonmail.layout.SidebarEntries;
import app.hxreborn.extension.protonmail.listposition.ListPosition;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class MailSettings implements AppSettings {

    private static final int DARK_BUTTON_COLOR = 0xFF7777F8;

    public static boolean removeSentFromSignature() {
        return false;
    }

    public static boolean removeFreeAccountsLimit() {
        return false;
    }

    public static boolean scheduledDeletion() {
        return false;
    }

    public static boolean unlockCustomTimePicker() {
        return false;
    }

    public static boolean swipeToSwitchAccounts() {
        return false;
    }

    public static boolean accountNotifications() {
        return false;
    }

    public static boolean gmsCoreSupport() {
        return false;
    }

    public static boolean keepListPosition() {
        return false;
    }

    public static boolean newestMessageFirst() {
        return false;
    }

    public static boolean entireMessage() {
        return false;
    }

    public static boolean composerTextSize() {
        return false;
    }

    public static boolean chooseLauncherIcon() {
        return false;
    }

    public static String removeSentFromSignatureName() {
        return null;
    }

    public static String removeFreeAccountsLimitName() {
        return null;
    }

    public static String scheduledDeletionName() {
        return null;
    }

    public static String unlockCustomTimePickerName() {
        return null;
    }

    public static String swipeToSwitchAccountsName() {
        return null;
    }

    public static String accountNotificationsName() {
        return null;
    }

    public static String gmsCoreSupportName() {
        return null;
    }

    public static String keepListPositionName() {
        return null;
    }

    public static String newestMessageFirstName() {
        return null;
    }

    public static String entireMessageName() {
        return null;
    }

    public static String composerTextSizeName() {
        return null;
    }

    public static String chooseLauncherIconName() {
        return null;
    }

    public static void addSwipeToSwitchAccountsRows(SettingsScreen screen, List<View> rows, Runnable refresh) {
    }

    public static void addAccountNotificationsRows(SettingsScreen screen, List<View> rows, Runnable refresh) {
    }

    @Override
    public void generalRows(SettingsScreen screen, List<View> rows) {
        if (swipeToSwitchAccounts() || accountNotifications()) {
            rows.add(screen.pageRow(AccountsPage.KEY, PatchesIcons.SUPERVISOR_ACCOUNT, AccountsPage.TITLE,
                    accountsSummary(), () -> new AccountsPage(screen).open()));
        }
        if (swipeToSwitchAccounts()) {
            screen.reportPatchState(swipeToSwitchAccountsName(), true);
        }
        addScheduledDeletionRows(screen, rows);
        if (keepListPosition()) {
            rows.add(screen.patchSwitchRow(PatchesIcons.SWIPE_VERTICAL, keepListPositionName(),
                    "Shows Select All in the toolbar", ListPosition.isKept(),
                    screen.setting(ListPosition.KEY, RestartPolicy.LIVE, ListPosition::isKept), ListPosition::setKept));
        }
        if (newestMessageFirst()) {
            rows.add(screen.patchSwitchRow(PatchesIcons.VERTICAL_ALIGN_TOP, newestMessageFirstName(),
                    "Puts the latest message at the top of a conversation", MessageOrder.isNewestFirst(),
                    screen.setting(MessageOrder.KEY, RestartPolicy.LIVE, MessageOrder::isNewestFirst),
                    MessageOrder::setNewestFirst));
        }
        if (entireMessage()) {
            rows.add(screen.patchSwitchRow(PatchesIcons.UNFOLD_MORE, entireMessageName(), "Opens long messages in full",
                    EntireMessage.isShown(),
                    screen.setting(EntireMessage.KEY, RestartPolicy.LIVE, EntireMessage::isShown),
                    EntireMessage::setShown));
        }
        if (composerTextSize()) {
            rows.add(screen.patchSwitchRow(PatchesIcons.FORMAT_SIZE, composerTextSizeName(),
                    "Joined lines take the size of the line above", ComposerTextSize.isKept(),
                    screen.setting(ComposerTextSize.KEY, RestartPolicy.LIVE, ComposerTextSize::isKept),
                    ComposerTextSize::setKept));
        }
    }

    private static String accountsSummary() {
        if (!accountNotifications()) {
            return "Swipe animation and vibration";
        }
        return swipeToSwitchAccounts() ? "Swipe to switch and notifications" : "Notifications for each account";
    }

    public static void addScheduledDeletionRows(SettingsScreen screen, List<View> rows) {
    }

    @Override
    public void layoutRows(SettingsScreen screen, List<View> rows) {
        if (SidebarEntries.isPatched()) {
            rows.add(screen.layoutSwitchRow(PatchesIcons.CREDIT_CARD_OFF, "Hide Subscription",
                    "Hides the plan and billing entry in the sidebar", SidebarEntries.SUBSCRIPTION,
                    RestartPolicy.REQUIRED));
            rows.add(screen.layoutSwitchRow(PatchesIcons.BUG_REPORT, "Hide Report a problem",
                    "Hides the bug report entry in the sidebar", SidebarEntries.REPORT_A_PROBLEM,
                    RestartPolicy.REQUIRED));
            rows.add(screen.layoutSwitchRow(PatchesIcons.VISIBILITY_OFF, "Hide Unread button",
                    "Hides the button while its filter is off", MailListParts.UNREAD_BUTTON, RestartPolicy.LIVE));
            rows.add(screen.layoutSwitchRow(PatchesIcons.ACCOUNT_CIRCLE, "Hide sender pictures",
                    "Hides the picture or letter beside each message", MailListParts.SENDER_PICTURES,
                    RestartPolicy.LIVE));
        }
    }

    @Override
    public int darkButtonColor() {
        return DARK_BUTTON_COLOR;
    }

    @Override
    public String generalSummary() {
        return "Accounts, deletion, lists and upgrades";
    }

    @Override
    public String layoutSummary() {
        return "Sidebar entries, Unread button and pictures";
    }

    @Override
    public boolean hasLayoutComponents() {
        return SidebarEntries.isPatched();
    }

    @Override
    public Map<String, String> appliedPatchIcons() {
        final Map<String, String> icons = new LinkedHashMap<>();
        if (removeSentFromSignature()) {
            icons.put(removeSentFromSignatureName(), PatchesIcons.DRAW);
        }
        if (removeFreeAccountsLimit()) {
            icons.put(removeFreeAccountsLimitName(), PatchesIcons.GROUP_ADD);
        }
        if (scheduledDeletion()) {
            icons.put(scheduledDeletionName(), PatchesIcons.AUTO_DELETE);
        }
        if (unlockCustomTimePicker()) {
            icons.put(unlockCustomTimePickerName(), PatchesIcons.MORE_TIME);
        }
        if (swipeToSwitchAccounts()) {
            icons.put(swipeToSwitchAccountsName(), PatchesIcons.SWIPE);
        }
        if (accountNotifications()) {
            icons.put(accountNotificationsName(), PatchesIcons.NOTIFICATIONS);
        }
        if (gmsCoreSupport()) {
            icons.put(gmsCoreSupportName(), PatchesIcons.NOTIFICATIONS);
        }
        if (keepListPosition()) {
            icons.put(keepListPositionName(), PatchesIcons.SWIPE_VERTICAL);
        }
        if (newestMessageFirst()) {
            icons.put(newestMessageFirstName(), PatchesIcons.VERTICAL_ALIGN_TOP);
        }
        if (entireMessage()) {
            icons.put(entireMessageName(), PatchesIcons.UNFOLD_MORE);
        }
        if (composerTextSize()) {
            icons.put(composerTextSizeName(), PatchesIcons.FORMAT_SIZE);
        }
        if (chooseLauncherIcon()) {
            icons.put(chooseLauncherIconName(), PatchesIcons.APPS);
        }
        return icons;
    }

}
