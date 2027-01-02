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
package hx.quality;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

import android.content.Context;
import android.util.Log;
import hx.platform.AssetConfig;
import hx.platform.LayoutWatcher;
import hx.platform.PatchSwitches;
import hx.util.Logs;

public final class PortraitQuality {

    private static final String ASSET = "hx_portrait_quality";

    private PortraitQuality() {
    }

    public static void installIfEnabled(Context context) {
        int landscapeButtonId;
        int timeId;
        try (InputStream asset = context.getAssets().open(ASSET)) {
            AssetConfig config = AssetConfig.parse(ASSET, asset);
            landscapeButtonId = config.requireId("landscape_button_id");
            timeId = config.requireId("portrait_time_id");
        } catch (FileNotFoundException ex) {
            return;
        } catch (IOException ex) {
            Log.e(Logs.TAG, "cannot read " + ASSET, ex);
            return;
        }
        if (!PatchSwitches.isEnabled(context, PatchSwitches.PORTRAIT_QUALITY)) {
            Log.i(Logs.TAG, "portrait quality menu switched off");
            return;
        }
        LayoutWatcher.register(context,
                (activity) -> new PortraitQualityButton(activity, landscapeButtonId, timeId)::place);
        Log.i(Logs.TAG, "portrait quality menu installed");
    }

}
