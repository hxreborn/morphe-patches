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
package app.hxreborn.extension.protonmail.conversation;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.protonmail.settings.MailSettings;

@SuppressWarnings("unused")
public final class EntireMessage {

    public static final String KEY = "entire_message";

    static final int HEIGHT_LIMIT_PX = 190_000;

    private static final int LAYER_HEIGHT_STEP_PX = 64;

    private static final int SMALLEST_TEXTURE_LIMIT_PX = 8_192;

    private static final int LARGEST_TEXTURE_LIMIT_PX = 32_768;

    private EntireMessage() {

    }

    public static boolean isShown() {
        return PatchSettings.isFeatureEnabled(MailSettings.entireMessage(), KEY);
    }

    public static void setShown(boolean shown) {
        PatchSettings.setEnabled(KEY, shown);
    }

    public static boolean limitsHeight(boolean limitedByApp, boolean opensOnItsOwnScreen) {
        return isShown() ? !opensOnItsOwnScreen : limitedByApp;
    }

    public static boolean cutsBody(boolean cutByApp) {
        return cutByApp && !isShown();
    }

    public static int heightLimit(int appLimit) {
        return isShown() ? HEIGHT_LIMIT_PX : appLimit;
    }

    public static int heightSafeForLayer(int height) {
        if (!isShown()) {
            return height;
        }
        final int layerHeight = (height + LAYER_HEIGHT_STEP_PX - 1) / LAYER_HEIGHT_STEP_PX * LAYER_HEIGHT_STEP_PX;
        final boolean reachesTextureLimit = Integer.bitCount(layerHeight) == 1
                && layerHeight >= SMALLEST_TEXTURE_LIMIT_PX && layerHeight <= LARGEST_TEXTURE_LIMIT_PX;
        return reachesTextureLimit ? layerHeight : height;
    }

}
