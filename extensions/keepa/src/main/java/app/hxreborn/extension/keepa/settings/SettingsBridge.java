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

import android.content.Context;
import android.content.Intent;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.keepa.PatchSettings;
import app.hxreborn.extension.shared.hostedcomponents.HostedComponents;

@SuppressWarnings("unused")
public final class SettingsBridge {

    private SettingsBridge() {
    }

    public static String switches(Context context) {
        try {
            return new JSONObject().put("amoled", PatchSettings.isEnabled(context, PatchSettings.AMOLED_THEME))
                .put("offerCounts", PatchSettings.isEnabled(context, PatchSettings.OFFER_COUNTS))
                .put("priceIncrease", PatchSettings.isEnabled(context, PatchSettings.PRICE_INCREASE))
                .toString();
        } catch (JSONException ex) {
            throw new IllegalStateException("Cannot encode the patch switches", ex);
        }
    }

    public static void openMenu(Context context) {
        HostedComponents.startActivity(context,
                new Intent().setClassName(context.getPackageName(), PatchesSettingsActivity.class.getName())
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

}
