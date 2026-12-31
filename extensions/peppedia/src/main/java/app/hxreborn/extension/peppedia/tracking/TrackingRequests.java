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
package app.hxreborn.extension.peppedia.tracking;

import java.util.Set;

import android.net.Uri;

@SuppressWarnings("unused")
public final class TrackingRequests {

    private static final Set<String> TRACKING_HOSTS = Set.of("us.i.posthog.com", "us-assets.i.posthog.com",
            "eu.i.posthog.com", "eu-assets.i.posthog.com", "www.google-analytics.com");

    private static final String REJECTED_URL = "";

    private TrackingRequests() {
    }

    public static String rejectTracking(String url) {
        String host = (url != null) ? Uri.parse(url).getHost() : null;
        return (host != null && TRACKING_HOSTS.contains(host)) ? REJECTED_URL : url;
    }

}
