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
package app.hxreborn.extension.pepper.loading;

import android.app.Application;

import app.hxreborn.extension.pepper.PatchSettings;

@SuppressWarnings("unused")
public final class LoadingIndicator {

    private static final float COMPOSE_INDICATOR_SIZE_DP = 48f;

    private static boolean enabled;

    private LoadingIndicator() {
    }

    public static void initialize(Application application) {
        enabled = PatchSettings.isEnabled(application, PatchSettings.MATERIAL3_LOADING_INDICATOR);
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static int layout(int stockId) {
        return enabled ? expressiveLayout(stockId) : stockId;
    }

    public static float composeIndicatorSizeDp(float stockSizeDp) {
        return enabled ? COMPOSE_INDICATOR_SIZE_DP : stockSizeDp;
    }

    private static int expressiveLayout(int stockId) {
        return stockId;
    }

}
