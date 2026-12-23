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
package app.hxreborn.extension.bereal.update;

import android.net.Uri;

@SuppressWarnings("unused")
public final class UpdatePrompts {

    private static final String BEREAL_PACKAGE = "com.bereal.ft";

    private static final String STORE_WEB_HOST = "play.google.com";

    private static final String STORE_APP_SCHEME = "market";

    private UpdatePrompts() {
    }

    public static boolean isPatchIncluded() {
        return false;
    }

    public static String patchName() {
        return null;
    }

    public static String patchDescription() {
        return null;
    }

    public static String withoutStoreListing(String link) {
        return (link == null || isOwnStoreListing(Uri.parse(link))) ? null : link;
    }

    private static boolean isOwnStoreListing(Uri link) {
        boolean opensStore = STORE_APP_SCHEME.equalsIgnoreCase(link.getScheme())
                || STORE_WEB_HOST.equalsIgnoreCase(link.getHost());
        return opensStore && link.isHierarchical() && BEREAL_PACKAGE.equals(link.getQueryParameter("id"));
    }

}
