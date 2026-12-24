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
package hx.util;

import android.net.Uri;
import android.util.Log;
import org.json.JSONException;

public final class Logs {

    public static final String TAG = "hxreborn/moviebox";

    private Logs() {
    }

    public static String hostAndPath(String url) {
        Uri uri = Uri.parse(url);
        return uri.getHost() + uri.getPath();
    }

    public static void warn(String message, Throwable failure) {
        if (failure instanceof JSONException || failure instanceof NumberFormatException) {
            Log.w(TAG, message + ", response not parsed");
        } else {
            Log.w(TAG, message, failure);
        }
    }

}
