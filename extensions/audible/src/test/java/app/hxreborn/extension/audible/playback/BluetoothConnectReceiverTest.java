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
package app.hxreborn.extension.audible.playback;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.time.Duration;

import android.bluetooth.BluetoothProfile;
import android.content.Intent;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowSystemClock;

@RunWith(RobolectricTestRunner.class)
public final class BluetoothConnectReceiverTest {

    private static final Duration WINDOW = Duration.ofSeconds(10);

    @Before
    public void forgetEarlierConnection() {
        BluetoothConnectReceiver.consumeRecentConnection();
    }

    @Test
    public void playKeyWithoutConnectionStartsTheBook() {
        assertFalse(BluetoothConnectReceiver.consumeRecentConnection());
    }

    @Test
    public void onlyTheFirstPlayKeyAfterAConnectionIsIgnored() {
        receive(BluetoothProfile.STATE_CONNECTED);

        assertTrue(BluetoothConnectReceiver.consumeRecentConnection());
        assertFalse(BluetoothConnectReceiver.consumeRecentConnection());
    }

    @Test
    public void playKeyAfterTheWindowStartsTheBook() {
        receive(BluetoothProfile.STATE_CONNECTED);
        ShadowSystemClock.advanceBy(WINDOW);

        assertFalse(BluetoothConnectReceiver.consumeRecentConnection());
    }

    @Test
    public void disconnectionDoesNotCountAsAConnection() {
        receive(BluetoothProfile.STATE_DISCONNECTED);

        assertFalse(BluetoothConnectReceiver.consumeRecentConnection());
    }

    private static void receive(int state) {
        Intent intent = new Intent().putExtra(BluetoothProfile.EXTRA_STATE, state);
        new BluetoothConnectReceiver().onReceive(RuntimeEnvironment.getApplication(), intent);
    }

}
