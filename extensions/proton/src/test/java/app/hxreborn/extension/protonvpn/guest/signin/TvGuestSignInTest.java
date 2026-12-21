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
package app.hxreborn.extension.protonvpn.guest.signin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Intent;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;

@RunWith(RobolectricTestRunner.class)
public final class TvGuestSignInTest {

    private static final int REQUEST_GUEST = 0x4750;

    private static final String TV_IDENTITY = "android_tv-vpn";

    private Activity activity;

    @Before
    public void startActivity() {
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
    }

    @Test
    public void guestResultOpensTheMainScreenBeforeClosing() {
        TvGuestSignIn.onActivityResult(this.activity, REQUEST_GUEST, Activity.RESULT_OK, new Intent("main"));

        Intent started = Shadows.shadowOf(this.activity).getNextStartedActivity();
        assertEquals("main", started.getAction());
        assertTrue(started.hasCategory(Intent.CATEGORY_LEANBACK_LAUNCHER));
        assertTrue(this.activity.isFinishing());
    }

    @Test
    public void cancelledGuestScreenKeepsTheSignInScreenOpen() {
        TvGuestSignIn.onActivityResult(this.activity, REQUEST_GUEST, Activity.RESULT_CANCELED);

        assertFalse(this.activity.isFinishing());
    }

    @Test
    public void otherRequestsLeaveTheSignInScreenOpen() {
        TvGuestSignIn.onActivityResult(this.activity, REQUEST_GUEST + 1, Activity.RESULT_OK);

        assertFalse(this.activity.isFinishing());
    }

    @Test
    public void tvIdentityIsKeptUntilTheGuestScreenOpens() {
        assertFalse(TvGuestSignIn.isOpen());
        assertEquals(TV_IDENTITY, TvGuestSignIn.appIdentity(TV_IDENTITY));
    }

    @Test
    public void guestScreenSendsThePhoneIdentityUntilItReturns() {
        TvGuestSignIn.open(this.activity, new Intent("guest"));

        assertTrue(TvGuestSignIn.isOpen());
        assertNotEquals(TV_IDENTITY, TvGuestSignIn.appIdentity(TV_IDENTITY));

        TvGuestSignIn.onActivityResult(this.activity, REQUEST_GUEST, Activity.RESULT_CANCELED);

        assertFalse(TvGuestSignIn.isOpen());
        assertEquals(TV_IDENTITY, TvGuestSignIn.appIdentity(TV_IDENTITY));
    }

}
