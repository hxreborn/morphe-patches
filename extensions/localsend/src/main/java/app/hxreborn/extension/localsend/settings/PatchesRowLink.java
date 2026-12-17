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
package app.hxreborn.extension.localsend.settings;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;

@SuppressWarnings("unused")
public final class PatchesRowLink {

    private static final String TERMS_OF_USE_URL = "https://www.apple.com/legal/internet-services/itunes/dev/stdeula/";

    private PatchesRowLink() {
    }

    public static void startActivity(Activity activity, Intent intent) {
        Uri data = intent.getData();
        if (data != null && TERMS_OF_USE_URL.equals(data.toString())) {
            activity.startActivity(new Intent(activity, PatchesSettingsActivity.class));
            return;
        }
        activity.startActivity(intent);
    }

}
