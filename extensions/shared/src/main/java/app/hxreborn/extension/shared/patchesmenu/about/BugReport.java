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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.net.Uri;

final class BugReport {

    static final String FORM_URL = "https://github.com/hxreborn/morphe-patches/issues/new?template=in_app_report.yml";

    private final String appName;

    private final String appVersion;

    private final String bundleVersion;

    private final DeviceInfo device;

    BugReport(String appName, String appVersion, String bundleVersion, DeviceInfo device) {
        this.appName = appName;
        this.appVersion = appVersion;
        this.bundleVersion = bundleVersion;
        this.device = device;
    }

    String url() {
        StringBuilder url = new StringBuilder(FORM_URL);
        append(url, "title", "bug(" + this.appName + "): ");
        append(url, "app", (this.appName + " " + this.appVersion).trim());
        append(url, "patches-version", this.bundleVersion);
        append(url, "device", this.device.label());
        append(url, "architecture", this.device.abi());
        return url.toString();
    }

    private static void append(StringBuilder url, String field, String value) {
        url.append('&').append(field).append('=').append(Uri.encode(value));
    }

}
