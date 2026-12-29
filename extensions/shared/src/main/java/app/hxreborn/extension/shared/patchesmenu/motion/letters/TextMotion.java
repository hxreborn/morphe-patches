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

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.text.Layout;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

abstract class TextMotion extends Drawable {

    private final ViewGroup page;

    private final TextView text;

    private final ColorStateList colors;

    private final Rect place = new Rect();

    private float progress;

    TextMotion(ViewGroup page, TextView text) {
        this.page = page;
        this.text = text;
        this.colors = text.getTextColors();
    }

    static TextMotion replace(ViewGroup page, TextView text, String replacement) {
        TextMotion motion = LetterTravel.suits(text.getText(), replacement) ? new LetterTravel(page, text, replacement)
                : new TextFade(page, text, replacement);
        text.setTextColor(Color.TRANSPARENT);
        motion.moveTo(0f);
        page.getOverlay().add(motion);
        return motion;
    }

    static Paint paint(TextView text) {
        Paint paint = new Paint(text.getPaint());
        paint.setColor(text.getCurrentTextColor());
        return paint;
    }

    static Layout layOut(TextView text, String replacement) {
        text.setText(replacement);
        text.measure(View.MeasureSpec.makeMeasureSpec(text.getWidth(), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        return text.getLayout();
    }

    final void moveTo(float progress) {
        this.progress = progress;
        setBounds(0, 0, this.page.getWidth(), this.page.getHeight());
        invalidateSelf();
    }

    final void finish() {
        this.page.getOverlay().remove(this);
        this.text.setTextColor(this.colors);
    }

    @Override
    public final void draw(Canvas canvas) {
        if (!this.text.isAttachedToWindow()) {
            return;
        }
        int saved = canvas.save();
        clipToRow(canvas);
        this.place.setEmpty();
        this.page.offsetDescendantRectToMyCoords(this.text, this.place);
        canvas.translate(this.place.left, this.place.top);
        drawText(canvas, this.progress);
        canvas.restoreToCount(saved);
    }

    private void clipToRow(Canvas canvas) {
        View row = (View) this.text.getParent();
        this.place.set(0, 0, row.getWidth(), row.getHeight());
        this.page.offsetDescendantRectToMyCoords(row, this.place);
        canvas.clipRect(0, this.place.top, this.page.getWidth(), this.place.bottom);
    }

    abstract void drawText(Canvas canvas, float progress);

    @Override
    public final void setAlpha(int alpha) {
    }

    @Override
    public final void setColorFilter(ColorFilter colorFilter) {
    }

    @Override
    @SuppressWarnings("deprecation")
    public final int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

}
