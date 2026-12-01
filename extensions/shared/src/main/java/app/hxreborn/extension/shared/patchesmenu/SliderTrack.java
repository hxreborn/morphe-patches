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
package app.hxreborn.extension.shared.patchesmenu;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

final class SliderTrack extends Drawable {

    private static final float TRACK_HEIGHT_DP = 16f;

    private static final float OUTER_RADIUS_DP = 8f;

    private static final float INNER_RADIUS_DP = 2f;

    private static final float HANDLE_CLEARANCE_DP = 8f;

    private static final float STOP_RADIUS_DP = 2f;

    private static final float STOP_INSET_DP = 8f;

    private static final float MAX_LEVEL = 10000f;

    private final Paint active = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint inactive = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path path = new Path();

    private final RectF segment = new RectF();

    private final float[] radii = new float[8];

    private final float density;

    SliderTrack(Context context, int activeColor, int inactiveColor) {
        this.density = context.getResources().getDisplayMetrics().density;
        this.active.setColor(activeColor);
        this.inactive.setColor(inactiveColor);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        float handle = bounds.left + bounds.width() * getLevel() / MAX_LEVEL;
        float clearance = dp(HANDLE_CLEARANCE_DP);
        float top = bounds.exactCenterY() - dp(TRACK_HEIGHT_DP) / 2;
        float bottom = top + dp(TRACK_HEIGHT_DP);
        drawSegment(canvas, bounds.left, top, handle - clearance, bottom, this.active);
        float inactiveStart = handle + clearance;
        drawSegment(canvas, inactiveStart, top, bounds.right, bottom, this.inactive);
        float stop = bounds.right - dp(STOP_INSET_DP);
        if (inactiveStart <= stop - dp(STOP_RADIUS_DP)) {
            canvas.drawCircle(stop, bounds.exactCenterY(), dp(STOP_RADIUS_DP), this.active);
        }
    }

    @Override
    protected boolean onLevelChange(int level) {
        invalidateSelf();
        return true;
    }

    @Override
    public void setAlpha(int alpha) {
        this.active.setAlpha(alpha);
        this.inactive.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        this.active.setColorFilter(colorFilter);
        this.inactive.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    private void drawSegment(Canvas canvas, float left, float top, float right, float bottom, Paint paint) {
        float width = right - left;
        if (width <= 0) {
            return;
        }
        boolean startsAtEdge = left <= getBounds().left;
        float limit = Math.min(width, bottom - top) / 2;
        float start = Math.min(dp(startsAtEdge ? OUTER_RADIUS_DP : INNER_RADIUS_DP), limit);
        float end = Math.min(dp(startsAtEdge ? INNER_RADIUS_DP : OUTER_RADIUS_DP), limit);
        this.radii[0] = start;
        this.radii[1] = start;
        this.radii[2] = end;
        this.radii[3] = end;
        this.radii[4] = end;
        this.radii[5] = end;
        this.radii[6] = start;
        this.radii[7] = start;
        this.segment.set(left, top, right, bottom);
        this.path.reset();
        this.path.addRoundRect(this.segment, this.radii, Path.Direction.CW);
        canvas.drawPath(this.path, paint);
    }

    private float dp(float value) {
        return value * this.density;
    }

}
