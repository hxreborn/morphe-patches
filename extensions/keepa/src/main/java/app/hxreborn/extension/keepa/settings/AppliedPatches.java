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
package app.hxreborn.extension.keepa.settings;

@SuppressWarnings("unused")
public final class AppliedPatches {

    private AppliedPatches() {
    }

    private static String metadata(String key, boolean description) {
        return null;
    }

    public static boolean amoledTheme() {
        return metadata("amoledTheme", false) != null;
    }

    public static String amoledThemeName() {
        return metadata("amoledTheme", false);
    }

    public static boolean offerCounts() {
        return metadata("offerCounts", false) != null;
    }

    public static String offerCountsName() {
        return metadata("offerCounts", false);
    }

    public static boolean priceIncrease() {
        return metadata("priceIncrease", false) != null;
    }

    public static String priceIncreaseName() {
        return metadata("priceIncrease", false);
    }

    public static String disableTrackingName() {
        return metadata("disableTracking", false);
    }

    public static boolean multipleAccounts() {
        return metadata("multipleAccounts", false) != null;
    }

    public static boolean wishlistSync() {
        return metadata("wishlistSync", false) != null;
    }

    public static String wishlistSyncName() {
        return metadata("wishlistSync", false);
    }

    public static String multipleAccountsName() {
        return metadata("multipleAccounts", false);
    }

}
