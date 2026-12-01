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

import java.util.Collections;
import java.util.List;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.os.Build;
import android.widget.LinearLayout;

import app.hxreborn.extension.netanalyzer.ui.BrowserScreenActivity;

@TargetApi(Build.VERSION_CODES.Q)
@SuppressLint("UseRequiresApi")
@SuppressWarnings({ "unused", "unchecked" })
public final class UpnpServicesActivity extends BrowserScreenActivity {

    @Override
    protected String screenTitle() {
        return "UPnP";
    }

    @Override
    @SuppressWarnings("DataFlowIssue")
    protected void buildContent() {
        final Object argument = argument();
        final List<UpnpService> services = (argument != null) ? (List<UpnpService>) argument
                : Collections.emptyList();
        String lastAddress = null;
        for (UpnpService service : services) {
            final String address = (service.address != null) ? service.address.getHostAddress() : "";
            if (!address.equals(lastAddress)) {
                section(address);
                lastAddress = address;
            }
            final LinearLayout column = infoColumn();
            nameLine(column, service.serviceType);
            propertyLines(column, service.props);
            addRow(column);
        }
    }

}
