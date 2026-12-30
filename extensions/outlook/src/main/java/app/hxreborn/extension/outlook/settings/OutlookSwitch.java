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
package app.hxreborn.extension.outlook.settings;

import android.content.Context;

import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum OutlookSwitch implements PatchSwitch {

    KEEP_MESSAGES_UNREAD(OutlookSection.MAIL, AppliedPatches.KEEP_MESSAGES_UNREAD, PatchSettings.KEEP_MESSAGES_UNREAD,
            PatchIcons.UNREAD, RestartPolicy.LIVE,
            "Opening a message, or flagging or moving it from the reading pane, leaves it unread"),

    KEEP_NOTIFICATIONS_DISMISSED(OutlookSection.MAIL, AppliedPatches.KEEP_NOTIFICATIONS_DISMISSED,
            PatchSettings.KEEP_NOTIFICATIONS_DISMISSED, PatchIcons.NOTIFICATIONS, RestartPolicy.LIVE,
            "A mail notification you swipe away doesn't come back when Outlook syncs again"),

    MOVE_ACTION_BUTTONS_TO_TOP(OutlookSection.MAIL, AppliedPatches.MOVE_ACTION_BUTTONS_TO_TOP,
            PatchSettings.MOVE_ACTION_BUTTONS_TO_TOP, PatchIcons.ACTION_BUTTONS, RestartPolicy.REQUIRED,
            "Shows Delete, Archive and the other buttons at the top when reading or selecting emails"),

    REMOVE_INBOX_ADS(OutlookSection.MAIL, AppliedPatches.REMOVE_INBOX_ADS, PatchSettings.REMOVE_INBOX_ADS,
            PatchIcons.ADS, RestartPolicy.REQUIRED,
            "Removes sponsored messages from Focused and Other, and Microsoft 365 offers from the inbox and Settings"),

    OPEN_EMAIL_TEMPLATES(OutlookSection.MAIL, AppliedPatches.OPEN_EMAIL_TEMPLATES, PatchSettings.OPEN_EMAIL_TEMPLATES,
            PatchIcons.TEMPLATES, RestartPolicy.LIVE,
            "Opens .oft template attachments as new drafts, without Microsoft 365"),

    IMPROVE_EMAIL_PRINTING(OutlookSection.MAIL, AppliedPatches.IMPROVE_EMAIL_PRINTING,
            PatchSettings.IMPROVE_EMAIL_PRINTING, PatchIcons.PRINT, RestartPolicy.LIVE,
            "Moves Print to the top of an email's three-dot menu and prints across the full page, with dark text"),

    SELECT_MULTIPLE_SEARCH_RESULTS(OutlookSection.SEARCH, AppliedPatches.SELECT_MULTIPLE_SEARCH_RESULTS,
            PatchSettings.SELECT_MULTIPLE_SEARCH_RESULTS, PatchIcons.SEARCH, RestartPolicy.LIVE,
            "Long-press a result in the Mail tab of search to select several, then mark, move or delete them together"),

    HIDE_COPILOT(OutlookSection.APP, AppliedPatches.HIDE_COPILOT, PatchSettings.HIDE_COPILOT, PatchIcons.COPILOT,
            RestartPolicy.REQUIRED,
            "Hides the Copilot tab, inbox card, Get a Summary, Help me write and Schedule with Copilot"),

    ADD_UNREAD_SHORTCUT(OutlookSection.APP, AppliedPatches.ADD_UNREAD_SHORTCUT, PatchSettings.ADD_UNREAD_SHORTCUT,
            PatchIcons.SHORTCUT, RestartPolicy.LIVE, "Long-press the Outlook icon, then tap Unread"),

    MATERIAL3_LOADING_INDICATOR(OutlookSection.APP, AppliedPatches.MATERIAL3_LOADING_INDICATOR,
            PatchSettings.MATERIAL3_LOADING_INDICATOR, PatchIcons.PROGRESS_ACTIVITY, RestartPolicy.LIVE,
            "Shows morphing shapes in place of loading spinners and the pull to refresh ring");

    final OutlookSection section;

    private final String appliedKey;

    private final String preferenceKey;

    private final String iconName;

    private final RestartPolicy restartPolicy;

    private final String description;

    OutlookSwitch(OutlookSection section, String appliedKey, String preferenceKey, String iconName,
            RestartPolicy restartPolicy, String description) {
        this.section = section;
        this.appliedKey = appliedKey;
        this.preferenceKey = preferenceKey;
        this.iconName = iconName;
        this.restartPolicy = restartPolicy;
        this.description = description;
    }

    @Override
    public boolean isApplied() {
        return AppliedPatches.isApplied(this.appliedKey);
    }

    @Override
    public String patchName() {
        return AppliedPatches.name(this.appliedKey);
    }

    @Override
    public String description(Context context) {
        return this.description;
    }

    @Override
    public String iconName() {
        return this.iconName;
    }

    @Override
    public String key() {
        return this.preferenceKey;
    }

    @Override
    public RestartPolicy restartPolicy() {
        return this.restartPolicy;
    }

    @Override
    public boolean isEnabled(Context context) {
        return PatchSettings.isEnabled(this.preferenceKey);
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        if (!PatchSettings.setEnabled(this.preferenceKey, enabled)) {
            PatchSettings.setEnabled(this.preferenceKey, !enabled);
            return false;
        }
        if (this == ADD_UNREAD_SHORTCUT) {
            PatchSettings.updateUnreadShortcut(context);
        }
        return true;
    }

}
