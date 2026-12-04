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
package app.hxreborn.extension.shared.glass;

import android.annotation.TargetApi;
import android.graphics.RuntimeShader;
import android.os.Build;
import android.util.Log;

final class GlassShaders {

    static final String ROUNDED_RECT_FUNCTIONS = """
            float sdRoundedRect(float2 point, float2 halfSize, float cornerRadius) {
                float2 corner = abs(point) - (halfSize - float2(cornerRadius));
                return length(max(corner, 0.0)) - cornerRadius + min(max(corner.x, corner.y), 0.0);
            }

            float2 gradRoundedRect(float2 point, float2 halfSize, float cornerRadius) {
                float2 corner = abs(point) - (halfSize - float2(cornerRadius));
                if (corner.x >= 0.0 || corner.y >= 0.0) {
                    float2 outside = max(corner, 0.0);
                    float reach = length(outside);
                    return (reach > 0.0) ? sign(point) * outside / reach : float2(0.0);
                }
                float alongX = step(corner.y, corner.x);
                return sign(point) * float2(alongX, 1.0 - alongX);
            }
            """;

    private static final String LOG_TAG = "hxGlass";

    private GlassShaders() {
    }

    static boolean isSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU;
    }

    @TargetApi(Build.VERSION_CODES.TIRAMISU)
    static RuntimeShader compile(String program) {
        try {
            return new RuntimeShader(program);
        } catch (IllegalArgumentException ex) {
            Log.w(LOG_TAG, "Glass shader did not compile, drawing without it", ex);
            return null;
        }
    }

}
