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
import android.graphics.RenderEffect;
import android.graphics.RuntimeShader;
import android.os.Build;

@TargetApi(Build.VERSION_CODES.TIRAMISU)
final class GlassLens {

    private static final String CONTENT = "content";

    private static final float MAX_REFRACTION_FRACTION = 0.75f;

    private static final float SURFACE_GRAIN = 0.012f;

    private static final String PROGRAM = GlassShaders.ROUNDED_RECT_FUNCTIONS + """
            uniform shader content;
            uniform float2 size;
            uniform float radius;
            uniform float refractionHeight;
            uniform float refractionAmount;
            uniform float depth;
            uniform float grain;
            uniform float mask;

            half4 main(float2 coord) {
                float2 halfSize = size * 0.5;
                float2 point = coord - halfSize;
                float signedDistance = sdRoundedRect(point, halfSize, radius);
                float inset = -min(signedDistance, 0.0);
                half4 color;
                if (refractionHeight <= 0.0 || inset >= refractionHeight) {
                    color = content.eval(coord);
                } else {
                    float rim = 1.0 - inset / refractionHeight;
                    float bend = (1.0 - sqrt(1.0 - rim * rim)) * refractionAmount;
                    float gradRadius = min(radius * 1.5, min(halfSize.x, halfSize.y));
                    float2 outward = gradRoundedRect(point, halfSize, gradRadius);
                    float2 leaning = outward + depth * point / max(length(point), 0.001);
                    float2 normal = leaning / max(length(leaning), 0.001);
                    color = content.eval(coord - bend * normal);
                }
                float noise = fract(sin(dot(coord, float2(12.9898, 78.233))) * 43758.5453) - 0.5;
                color.rgb += half3(noise * grain) * color.a;
                float coverage = mix(1.0, clamp(0.5 - signedDistance, 0.0, 1.0), mask);
                return color * half(coverage);
            }
            """;

    private final RuntimeShader shader;

    private GlassLens(RuntimeShader shader, float depth, float grain, float mask) {
        this.shader = shader;
        this.shader.setFloatUniform("depth", depth);
        this.shader.setFloatUniform("grain", grain);
        this.shader.setFloatUniform("mask", mask);
    }

    static GlassLens surfaceEdge() {
        return create(0f, SURFACE_GRAIN, 0f);
    }

    static GlassLens magnifier() {
        return create(1f, 0f, 1f);
    }

    private static GlassLens create(float depth, float grain, float mask) {
        final RuntimeShader shader = GlassShaders.compile(PROGRAM);
        return (shader != null) ? new GlassLens(shader, depth, grain, mask) : null;
    }

    RenderEffect effect(float width, float height, float radius, float refractionHeight, float refractionAmount) {
        this.shader.setFloatUniform("size", width, height);
        this.shader.setFloatUniform("radius", radius);
        this.shader.setFloatUniform("refractionHeight",
                Math.min(refractionHeight, Math.min(width, height) / 2f * MAX_REFRACTION_FRACTION));
        this.shader.setFloatUniform("refractionAmount", refractionAmount);
        return RenderEffect.createRuntimeShaderEffect(this.shader, CONTENT);
    }

}
