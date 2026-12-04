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
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.RuntimeShader;
import android.os.Build;

import app.hxreborn.extension.shared.dimensions.Dimensions;

@TargetApi(Build.VERSION_CODES.TIRAMISU)
final class GlassRim {

    private static final float BLOOM_DP = 2f;

    private static final String PROGRAM = GlassShaders.ROUNDED_RECT_FUNCTIONS + """
            uniform float2 size;
            uniform float radius;
            uniform float width;
            uniform float bloom;
            uniform float2 light;
            uniform float strength;
            uniform float shade;
            uniform float shadeRadius;
            layout(color) uniform half4 stroke;
            layout(color) uniform half4 glint;

            half4 main(float2 coord) {
                float2 halfSize = size * 0.5;
                float2 point = coord - halfSize;
                float signedDistance = sdRoundedRect(point, halfSize, radius);
                float coverage = clamp(0.5 - signedDistance, 0.0, 1.0);
                float line = smoothstep(-width - 0.5, -width + 0.5, signedDistance);
                float halo = smoothstep(-bloom, 0.0, signedDistance);
                float2 normal = gradRoundedRect(point, halfSize, radius);
                float facing = dot(normal, light);
                float lit = facing * facing;
                float band = max(line, 0.35 * halo * halo);
                half4 edge = half4(stroke.rgb * stroke.a, stroke.a) * half(line);
                edge += half4(glint.rgb * glint.a, glint.a) * half(lit * band);
                edge = clamp(edge * half(strength * coverage), half4(0.0), half4(1.0));
                float lowered = sdRoundedRect(point - float2(0.0, shadeRadius), halfSize, radius);
                float shadow = smoothstep(-shadeRadius, 0.0, lowered) * shade * coverage;
                return half4(edge.rgb, edge.a + half(shadow) * (1.0 - edge.a));
            }
            """;

    private final RuntimeShader shader;

    private final Paint paint = new Paint();

    private float boundsWidth;

    private float boundsHeight;

    private float radius;

    private float strength;

    private GlassRim(RuntimeShader shader) {
        this.shader = shader;
        this.paint.setShader(this.shader);
    }

    static GlassRim create(Context context, float width, int stroke, int glint, float lightX, float lightY) {
        final RuntimeShader shader = GlassShaders.compile(PROGRAM);
        if (shader == null) {
            return null;
        }
        shader.setFloatUniform("width", width);
        shader.setFloatUniform("bloom", Dimensions.dpExact(context, BLOOM_DP));
        shader.setColorUniform("stroke", stroke);
        shader.setColorUniform("glint", glint);
        shader.setFloatUniform("shade", 0f);
        shader.setFloatUniform("shadeRadius", 1f);
        final float length = (float) Math.hypot(lightX, lightY);
        shader.setFloatUniform("light", lightX / length, lightY / length);
        return new GlassRim(shader);
    }

    void setInnerShadow(float opacity, float radius) {
        this.shader.setFloatUniform("shade", opacity);
        this.shader.setFloatUniform("shadeRadius", Math.max(1f, radius));
    }

    void draw(Canvas canvas, RectF bounds, float radius, float strength) {
        if (bounds.width() != this.boundsWidth || bounds.height() != this.boundsHeight) {
            this.boundsWidth = bounds.width();
            this.boundsHeight = bounds.height();
            this.shader.setFloatUniform("size", this.boundsWidth, this.boundsHeight);
        }
        if (radius != this.radius) {
            this.radius = radius;
            this.shader.setFloatUniform("radius", radius);
        }
        if (strength != this.strength) {
            this.strength = strength;
            this.shader.setFloatUniform("strength", strength);
        }
        final int save = canvas.save();
        canvas.translate(bounds.left, bounds.top);
        canvas.drawRect(0f, 0f, bounds.width(), bounds.height(), this.paint);
        canvas.restoreToCount(save);
    }

}
