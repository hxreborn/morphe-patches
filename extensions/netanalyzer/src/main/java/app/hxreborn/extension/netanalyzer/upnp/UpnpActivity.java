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
package app.hxreborn.extension.netanalyzer.upnp;

import java.io.IOException;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Collections;
import java.util.List;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.Intent;
import android.net.Network;
import android.os.Build;
import android.os.Bundle;
import android.widget.LinearLayout;

import app.hxreborn.extension.netanalyzer.export.ExportMenu;
import app.hxreborn.extension.netanalyzer.ui.BrowserScreenActivity;
import app.hxreborn.extension.netanalyzer.ui.MaterialIcons;
import app.hxreborn.extension.netanalyzer.ui.ScreenArguments;

@TargetApi(Build.VERSION_CODES.Q)
@SuppressLint("UseRequiresApi")
@SuppressWarnings({ "unused", "unchecked" })
public final class UpnpActivity extends BrowserScreenActivity {

    private SsdpBrowser browser;

    @Override
    protected String screenTitle() {
        return "UPnP";
    }

    @Override
    protected boolean browsing() {
        return !hasArgument();
    }

    @Override
    protected void startBrowser(InetAddress address, Network network, NetworkInterface networkInterface)
            throws IOException {
        if (this.browser == null || !this.browser.local.equals(address) || !this.browser.network.equals(network)) {
            this.browser = new SsdpBrowser(address, network, networkInterface, this::refresh);
        }
        this.browser.start();
    }

    @Override
    protected void stopBrowser() {
        if (this.browser != null) {
            this.browser.stop();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (browsing()) {
            addToolbarIcon(MaterialIcons.MORE, "More Options", (view) -> ExportMenu.show(this, view,
                    new UpnpExport((this.browser != null) ? this.browser.devices() : Collections.emptyList())));
        }
    }

    @Override
    protected void buildContent() {
        if (browsing() && showUnavailable()) {
            return;
        }
        final List<UpnpDevice> devices;
        if (browsing()) {
            devices = (this.browser != null) ? this.browser.devices() : Collections.emptyList();
        } else {
            final Object nestedDevices = argument();
            devices = (nestedDevices != null) ? (List<UpnpDevice>) nestedDevices : Collections.emptyList();
        }
        for (UpnpDevice device : devices) {
            if (matches(ipFilter(), device.address)) {
                addDevice(device);
            }
        }
    }

    private void addDevice(UpnpDevice device) {
        section((device.address != null) ? device.address.getHostAddress() : "");
        final LinearLayout column = infoColumn();
        nameLine(column, device.friendlyName);
        propertyLines(column, device.props);
        addRow(column);
        if (!device.services.isEmpty()) {
            clickableRow("Services", "", (view) -> startActivity(new Intent(this, UpnpServicesActivity.class)
                .putExtra(EXTRA_ARGUMENT, ScreenArguments.put(device.services))));
        }
        if (!device.devices.isEmpty()) {
            clickableRow("Devices", "", (view) -> startActivity(new Intent(this, UpnpActivity.class)
                .putExtra(EXTRA_ARGUMENT, ScreenArguments.put(device.devices))));
        }
    }

}
