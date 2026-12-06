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

import android.graphics.Canvas;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

final class TabBadges {

    private static final int FULL_ALPHA = 255;

    private final Rect bounds = new Rect();

    void draw(Canvas canvas, ViewGroup bar, View item, int badgeId) {
        if (badgeId == 0 || !isAttachedUnder(bar, item)) {
            return;
        }
        final View badge = item.findViewById(badgeId);
        if (badge == null || !badge.isShown()) {
            return;
        }
        float alpha = 1f;
        for (View view = badge; view != item; view = (View) view.getParent()) {
            alpha *= view.getAlpha();
        }
        if (alpha <= 0f) {
            return;
        }
        badge.getDrawingRect(this.bounds);
        bar.offsetDescendantRectToMyCoords(badge, this.bounds);
        final int save = canvas.save();
        canvas.translate(this.bounds.left, this.bounds.top);
        canvas.concat(badge.getMatrix());
        canvas.translate(-badge.getScrollX(), -badge.getScrollY());
        if (alpha < 1f) {
            canvas.saveLayerAlpha(badge.getScrollX(), badge.getScrollY(), badge.getScrollX() + badge.getWidth(),
                    badge.getScrollY() + badge.getHeight(), Math.round(alpha * FULL_ALPHA));
        }
        badge.draw(canvas);
        canvas.restoreToCount(save);
    }

    private static boolean isAttachedUnder(ViewGroup bar, View item) {
        if (!item.isAttachedToWindow()) {
            return false;
        }
        for (ViewParent parent = item.getParent(); parent != null; parent = parent.getParent()) {
            if (parent == bar) {
                return true;
            }
        }
        return false;
    }

}
