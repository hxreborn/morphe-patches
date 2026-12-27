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
package app.hxreborn.extension.deepseek.localapi.host;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowConnectivityManager;
import org.robolectric.shadows.ShadowNetwork;
import org.robolectric.shadows.ShadowNetworkCapabilities;
import org.robolectric.shadows.ShadowNetworkInfo;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class UnderlyingNetworksTest {

    private static final int VPN_ID = 1;

    private static final int WIFI_ID = 2;

    private ConnectivityManager connectivity;

    private ShadowConnectivityManager networks;

    @Before
    public void removeDefaultNetworks() {
        this.connectivity = (ConnectivityManager) RuntimeEnvironment.getApplication()
            .getSystemService(Context.CONNECTIVITY_SERVICE);
        this.networks = Shadows.shadowOf(this.connectivity);
        this.networks.clearAllNetworks();
    }

    @Test
    public void hasNoInternetWithoutNetworks() {
        Assert.assertFalse(new UnderlyingNetworks(this.connectivity).hasInternet());
    }

    @Test
    public void hasNoInternetWhenOnlyVpnIsConnected() {
        connect(VPN_ID, ConnectivityManager.TYPE_VPN, NetworkCapabilities.TRANSPORT_VPN, true);

        Assert.assertFalse(new UnderlyingNetworks(this.connectivity).hasInternet());
    }

    @Test
    public void hasInternetThroughWifi() {
        connect(WIFI_ID, ConnectivityManager.TYPE_WIFI, NetworkCapabilities.TRANSPORT_WIFI, true);

        Assert.assertTrue(new UnderlyingNetworks(this.connectivity).hasInternet());
    }

    @Test
    public void hasInternetThroughWifiBehindVpn() {
        connect(VPN_ID, ConnectivityManager.TYPE_VPN, NetworkCapabilities.TRANSPORT_VPN, true);
        connect(WIFI_ID, ConnectivityManager.TYPE_WIFI, NetworkCapabilities.TRANSPORT_WIFI, true);

        Assert.assertTrue(new UnderlyingNetworks(this.connectivity).hasInternet());
    }

    @Test
    public void hasNoInternetOnWifiWithoutInternetCapability() {
        connect(WIFI_ID, ConnectivityManager.TYPE_WIFI, NetworkCapabilities.TRANSPORT_WIFI, false);

        Assert.assertFalse(new UnderlyingNetworks(this.connectivity).hasInternet());
    }

    @Test
    public void skipsNetworkWithoutCapabilities() {
        this.networks.addNetwork(ShadowNetwork.newInstance(WIFI_ID), connectedInfo(ConnectivityManager.TYPE_WIFI));

        Assert.assertFalse(new UnderlyingNetworks(this.connectivity).hasInternet());
    }

    private void connect(int id, int type, int transport, boolean internet) {
        Network network = ShadowNetwork.newInstance(id);
        NetworkCapabilities capabilities = ShadowNetworkCapabilities.newInstance();
        Shadows.shadowOf(capabilities).addTransportType(transport);
        if (internet) {
            Shadows.shadowOf(capabilities).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        }
        this.networks.addNetwork(network, connectedInfo(type));
        this.networks.setNetworkCapabilities(network, capabilities);
    }

    private static NetworkInfo connectedInfo(int type) {
        return ShadowNetworkInfo.newInstance(NetworkInfo.DetailedState.CONNECTED, type, 0, true,
                NetworkInfo.State.CONNECTED);
    }

}
