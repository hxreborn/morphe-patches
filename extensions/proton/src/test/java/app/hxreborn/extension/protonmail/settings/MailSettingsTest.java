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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.proton.PatchedBuild;
import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.RecordingSettingsScreen;
import app.hxreborn.extension.protonmail.accountswipe.AccountSwipeRows;
import app.hxreborn.extension.protonmail.accountswipe.AvatarSwitchStyleDialog;
import app.hxreborn.extension.protonmail.layout.SidebarEntries;
import app.hxreborn.extension.protonmail.scheduleddeletion.ScheduledDeletionEditor;
import app.hxreborn.extension.protonmail.scheduleddeletion.ScheduledDeletionRows;

@RunWith(RobolectricTestRunner.class)
public final class MailSettingsTest {

    private final RecordingSettingsScreen screen = new RecordingSettingsScreen();

    @Test
    public void unpatchedBuildAddsNoRowAndNoName() {
        final MailSettings settings = new MailSettings();

        assertTrue(this.screen.rowsFrom(settings, "general").isEmpty());
        assertTrue(this.screen.rowsFrom(settings, "layout").isEmpty());
        assertTrue(settings.appliedPatchIcons().isEmpty());
    }

    @Test
    public void accountSwipeRowsAddTheStyleAndVibrationRowsInOrder() {
        AccountSwipeRows.add(this.screen, this.screen.views(), () -> {
        });

        assertEquals(Arrays.asList(AvatarSwitchStyleDialog.TITLE, "Vibrate on switch"), this.screen.titles());
        assertEquals(Arrays.asList(PatchesIcons.SWIPE, PatchesIcons.VIBRATE), this.screen.icons());
        assertEquals(2, this.screen.views().size());
    }

    @Test
    public void scheduledDeletionRowsAddTheEditorRow() {
        ScheduledDeletionRows.add(this.screen, this.screen.views());

        assertEquals(Collections.singletonList(ScheduledDeletionEditor.SETTINGS_ROW_TITLE), this.screen.titles());
        assertEquals(1, this.screen.views().size());
    }

    @Test
    @Config(shadows = { PatchedBuild.Mail.class })
    public void patchedBuildListsTheMailPatchesInDisplayOrder() {
        assertEquals(
                Arrays.asList("Remove 'Sent from' signature", "Remove free accounts limit",
                        "Scheduled Trash and Spam deletion", "Unlock custom time picker", "Swipe to switch accounts",
                        "Per-account notifications", "GmsCore support", "Keep list position",
                        "Show newest message first", "Always show entire message", "Keep text size while writing",
                        "Choose launcher icon"),
                new ArrayList<>(new MailSettings().appliedPatchIcons().keySet()));
    }

    @Test
    @Config(shadows = { PatchedBuild.Mail.class })
    public void patchedBuildAddsTheAccountsAndMessageRows() {
        final MailSettings settings = new MailSettings();

        this.screen.rowsFrom(settings, "general");

        assertEquals(Arrays.asList(AccountsPage.TITLE, "Keep list position", "Show newest message first",
                "Always show entire message", "Keep text size while writing"), this.screen.titles());
        assertEquals(
                Arrays.asList(PatchesIcons.SUPERVISOR_ACCOUNT, PatchesIcons.SWIPE_VERTICAL,
                        PatchesIcons.VERTICAL_ALIGN_TOP, PatchesIcons.UNFOLD_MORE, PatchesIcons.FORMAT_SIZE),
                this.screen.icons());
        assertEquals(Collections.singletonMap("Swipe to switch accounts", true), this.screen.patchStates());
    }

    @Test
    @Config(shadows = { SidebarShadow.class })
    public void patchedBuildAddsTheSidebarRows() {
        final MailSettings settings = new MailSettings();

        this.screen.rowsFrom(settings, "layout");

        assertEquals(Arrays.asList("Hide Subscription", "Hide Report a problem", "Hide Unread button",
                "Hide sender pictures"), this.screen.titles());
        assertEquals(Arrays.asList(PatchesIcons.CREDIT_CARD_OFF, PatchesIcons.BUG_REPORT,
                PatchesIcons.VISIBILITY_OFF, PatchesIcons.ACCOUNT_CIRCLE), this.screen.icons());
        assertTrue(settings.hasLayoutComponents());
    }

    @org.robolectric.annotation.Implements(SidebarEntries.class)
    public static final class SidebarShadow {

        @org.robolectric.annotation.Implementation
        public static boolean isPatched() {
            return true;
        }

    }

}
