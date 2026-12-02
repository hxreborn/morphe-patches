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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.app.Notification;
import android.content.Context;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.proton.PatchedBuild;
import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.RecordingSettingsScreen;

@RunWith(RobolectricTestRunner.class)
public final class AccountNotificationsTest {

    private static final String MAIN_USER_ID = "main-user-id";

    private static final String MAIN_EMAIL = "main@proton.me";

    private static final String SECONDARY_USER_ID = "secondary-user-id";

    private static final String SECONDARY_EMAIL = "secondary@proton.me";

    private static final String LOGIN_CHANNEL_ID = "v7_login_channel_id";

    private Context context;

    @Before
    public void useApplicationContext() {
        this.context = PatchedBuild.useApplicationContext();
    }

    private Notification notification(String channelId, String group) {
        return new Notification.Builder(this.context, channelId).setGroup(group).build();
    }

    private static List<SignedInAccount> twoAccounts() {
        return Arrays.asList(new SignedInAccount(MAIN_USER_ID, MAIN_EMAIL),
                new SignedInAccount(SECONDARY_USER_ID, SECONDARY_EMAIL));
    }

    @Test
    public void everyAccountNotifiesByDefault() {
        assertTrue(AccountNotifications.shouldPost(notification(AccountNotifications.EMAIL_CHANNEL_ID, MAIN_USER_ID)));
    }

    @Test
    public void disabledAccountPostsNoNewMailNotification() {
        AccountNotifications.setEnabled(SECONDARY_USER_ID, false);

        assertFalse(AccountNotifications
            .shouldPost(notification(AccountNotifications.EMAIL_CHANNEL_ID, SECONDARY_USER_ID)));
        assertTrue(AccountNotifications.shouldPost(notification(AccountNotifications.EMAIL_CHANNEL_ID, MAIN_USER_ID)));
    }

    @Test
    public void reenabledAccountNotifiesAgain() {
        AccountNotifications.setEnabled(SECONDARY_USER_ID, false);
        AccountNotifications.setEnabled(SECONDARY_USER_ID, true);

        assertTrue(AccountNotifications
            .shouldPost(notification(AccountNotifications.EMAIL_CHANNEL_ID, SECONDARY_USER_ID)));
    }

    @Test
    public void disabledAccountStillPostsLoginAlerts() {
        AccountNotifications.setEnabled(SECONDARY_USER_ID, false);

        assertTrue(AccountNotifications.shouldPost(notification(LOGIN_CHANNEL_ID, SECONDARY_USER_ID)));
    }

    @Test
    public void newMailNotificationWithoutGroupPosts() {
        assertTrue(AccountNotifications.shouldPost(notification(AccountNotifications.EMAIL_CHANNEL_ID, null)));
    }

    @Test
    public void encodedAccountsDecodeInOrder() {
        final List<SignedInAccount> decoded = AccountNotifications.decode(AccountNotifications.encode(twoAccounts()));

        assertEquals(2, decoded.size());
        assertEquals(MAIN_USER_ID, decoded.get(0).userId());
        assertEquals(MAIN_EMAIL, decoded.get(0).email());
        assertEquals(SECONDARY_USER_ID, decoded.get(1).userId());
        assertEquals(SECONDARY_EMAIL, decoded.get(1).email());
    }

    @Test
    public void malformedCacheDecodesToTheValidAccounts() {
        final List<SignedInAccount> decoded = AccountNotifications
            .decode("no-separator\n\t" + MAIN_EMAIL + "\n" + SECONDARY_USER_ID + "\t" + SECONDARY_EMAIL);

        assertEquals(1, decoded.size());
        assertEquals(SECONDARY_USER_ID, decoded.get(0).userId());
    }

    @Test
    public void emptyCacheDecodesToNoAccounts() {
        assertEquals(Collections.emptyList(), AccountNotifications.decode(""));
        assertEquals(Collections.emptyList(), AccountNotifications.decode(null));
    }

    @Test
    public void rowsListEachCachedAccountByAddress() {
        final RecordingSettingsScreen screen = new RecordingSettingsScreen();
        PatchSettings.setString(AccountNotifications.ACCOUNTS_KEY, AccountNotifications.encode(twoAccounts()));

        AccountNotificationRows.add(screen, screen.views());

        assertEquals(Arrays.asList(MAIN_EMAIL, SECONDARY_EMAIL), screen.titles());
        assertEquals(Arrays.asList(PatchesIcons.ACCOUNT_CIRCLE, PatchesIcons.FACE), screen.icons());
    }

    @Test
    public void rowsAreEmptyBeforeAnyAccountIsCached() {
        final RecordingSettingsScreen screen = new RecordingSettingsScreen();

        AccountNotificationRows.add(screen, screen.views());

        assertTrue(screen.titles().isEmpty());
    }

}
