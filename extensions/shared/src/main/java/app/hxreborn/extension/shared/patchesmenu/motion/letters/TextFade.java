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
package app.hxreborn.extension.shared.patchesmenu.motion.letters;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.Layout;
import android.view.ViewGroup;
import android.widget.TextView;

final class TextFade extends TextMotion {

    private static final float LEAVING_END = 0.25f;

    private static final float ARRIVING_START = 0.1f;

    private static final float ARRIVING_END = 0.5f;

    private static final int OPAQUE = 255;

    private final Bitmap previous;

    private final Bitmap next;

    private final Paint paint = new Paint();

    TextFade(ViewGroup page, TextView text, String replacement) {
        super(page, text);
        text.getPaint().setColor(text.getCurrentTextColor());
        this.previous = picture(text.getLayout());
        this.next = picture(layOut(text, replacement));
    }

    private static Bitmap picture(Layout layout) {
        Bitmap picture = Bitmap.createBitmap(Math.max(1, layout.getWidth()), Math.max(1, layout.getHeight()),
                Bitmap.Config.ARGB_8888);
        layout.draw(new Canvas(picture));
        return picture;
    }

    @Override
    void drawText(Canvas canvas, float progress) {
        drawPicture(canvas, this.previous, 1f - progress / LEAVING_END);
        drawPicture(canvas, this.next, (progress - ARRIVING_START) / (ARRIVING_END - ARRIVING_START));
    }

    private void drawPicture(Canvas canvas, Bitmap picture, float strength) {
        if (strength > 0f) {
            this.paint.setAlpha(Math.round(OPAQUE * Math.min(1f, strength)));
            canvas.drawBitmap(picture, 0f, 0f, this.paint);
        }
    }

}
