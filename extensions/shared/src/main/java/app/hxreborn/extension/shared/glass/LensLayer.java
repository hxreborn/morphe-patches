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
import android.graphics.Canvas;
import android.graphics.RectF;
import android.graphics.RenderNode;
import android.os.Build;

@TargetApi(Build.VERSION_CODES.TIRAMISU)
final class LensLayer {

    private final RenderNode node = new RenderNode("navigation lens");

    private final GlassLens glass;

    private final float refractionHeight;

    private final float refractionAmount;

    private LensLayer(GlassLens glass, float refractionHeight, float refractionAmount) {
        this.glass = glass;
        this.refractionHeight = refractionHeight;
        this.refractionAmount = refractionAmount;
    }

    static LensLayer create(float refractionHeight, float refractionAmount) {
        final GlassLens glass = GlassLens.magnifier();
        return (glass != null) ? new LensLayer(glass, refractionHeight, refractionAmount) : null;
    }

    Canvas beginContent(RectF bounds) {
        final int width = (int) Math.ceil(bounds.width());
        final int height = (int) Math.ceil(bounds.height());
        this.node.setPosition(0, 0, width, height);
        final Canvas content = this.node.beginRecording(width, height);
        content.translate(-bounds.left, -bounds.top);
        return content;
    }

    void endContent() {
        this.node.endRecording();
    }

    void draw(Canvas canvas, RectF bounds, float press) {
        this.node.setRenderEffect(this.glass.effect(bounds.width(), bounds.height(), bounds.height() / 2f,
                this.refractionHeight * press, this.refractionAmount * press));
        final int save = canvas.save();
        canvas.translate(bounds.left, bounds.top);
        canvas.drawRenderNode(this.node);
        canvas.restoreToCount(save);
    }

}
