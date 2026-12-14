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
package app.hxreborn.extension.deepseek.textwave;

import java.util.HashMap;
import java.util.Map;

import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;

final class WaveShader {

    static final int MAX_CACHED = 16;

    private static final float WAVELENGTH_DP = 160f;

    private static final float DIAGONAL = (float) Math.sqrt(2.0);

    private final float wavelengthPx;

    private final Map<Integer, CachedGradient> cache = new HashMap<>();

    private final Matrix matrix = new Matrix();

    WaveShader(float density) {
        this.wavelengthPx = WAVELENGTH_DP * density;
    }

    static float shift(long uptimeMs, long periodMs, float wavelengthPx) {
        float phase = (uptimeMs % periodMs) / (float) periodMs;
        return phase * wavelengthPx / DIAGONAL;
    }

    Shader forPaint(Paint paint, long uptimeMs, long periodMs) {
        int color = paint.getColor();
        if (paint.getShader() != null || !WaveColors.waveable(color)) {
            return null;
        }
        CachedGradient cached = gradientFor(WaveColors.opaque(color), color);
        if (cached.stampMs != uptimeMs) {
            float shift = shift(uptimeMs, periodMs, this.wavelengthPx);
            this.matrix.setTranslate(shift, shift);
            cached.gradient.setLocalMatrix(this.matrix);
            cached.stampMs = uptimeMs;
        }
        return cached.gradient;
    }

    private CachedGradient gradientFor(int key, int color) {
        CachedGradient cached = this.cache.get(key);
        if (cached != null) {
            return cached;
        }
        if (this.cache.size() >= MAX_CACHED) {
            this.cache.clear();
        }
        float edge = this.wavelengthPx / DIAGONAL;
        LinearGradient gradient = new LinearGradient(0f, 0f, edge, edge, WaveColors.gradient(color), WaveColors.STOPS,
                Shader.TileMode.REPEAT);
        cached = new CachedGradient(gradient);
        this.cache.put(key, cached);
        return cached;
    }

    int cachedCount() {
        return this.cache.size();
    }

}
