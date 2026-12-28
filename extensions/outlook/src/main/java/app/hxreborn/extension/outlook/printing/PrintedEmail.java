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
package app.hxreborn.extension.outlook.printing;

import android.view.View;

import app.hxreborn.extension.outlook.settings.PatchSettings;

@SuppressWarnings("unused")
public final class PrintedEmail {

    static final int PAGE_WIDTH_DP = 720;

    private static final int SIDE_PADDING_CSS_PX = 16;

    static final String FULL_WIDTH_STYLE = "<style>@media print{body{min-width:calc(100vw - " + 2 * SIDE_PADDING_CSS_PX
            + "px)!important}}</style>";

    private PrintedEmail() {
    }

    public static boolean isImproved(boolean printing) {
        return printing && PatchSettings.improveEmailPrinting();
    }

    public static int pageWidth(View email) {
        return Math.round(PAGE_WIDTH_DP * email.getResources().getDisplayMetrics().density);
    }

    public static String addFullWidthStyle(String header) {
        return PatchSettings.improveEmailPrinting() ? FULL_WIDTH_STYLE + header : header;
    }

    public static Object lightTheme() {
        return null;
    }

}
