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
package app.hxreborn.extension.pepper;

import java.util.HashMap;
import java.util.Map;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

final class PageEdgeFill extends Drawable {

    private static final String LOG_TAG = "hxPepper";

    private static final int SAMPLE_ABOVE_DP = 16;

    private static final long SAMPLE_DELAY_MS = 120;

    private final ViewGroup content;

    private final int basePadding;

    private final int sampleAbove;

    private final int[] location = new int[2];

    private final Rect source = new Rect();

    private final Rect strip = new Rect();

    private final Runnable sample = this::copyRow;

    private Bitmap sampled;

    private Bitmap fill;

    private boolean scheduled;

    private boolean copying;

    PageEdgeFill(ViewGroup content, int basePadding) {
        this.content = content;
        this.basePadding = basePadding;
        this.sampleAbove = Math.round(SAMPLE_ABOVE_DP * content.getResources().getDisplayMetrics().density);
    }

    void refresh() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || this.scheduled || reserved() <= 0) {
            return;
        }
        this.scheduled = true;
        this.content.postDelayed(this.sample, SAMPLE_DELAY_MS);
    }

    @Override
    public void draw(Canvas canvas) {
        final int reserved = reserved();
        if (reserved <= 0 || this.fill == null) {
            return;
        }
        final int top = this.content.getHeight() - reserved;
        this.strip.set(0, top, this.content.getWidth(), this.content.getHeight());
        canvas.drawBitmap(this.fill, null, this.strip, null);
    }

    private int reserved() {
        return this.content.getPaddingBottom() - this.basePadding;
    }

    @TargetApi(Build.VERSION_CODES.O)
    private void copyRow() {
        this.scheduled = false;
        final Window window = windowOf(this.content.getContext());
        final int width = this.content.getWidth();
        final int reserved = reserved();
        if (this.copying || window == null || width <= 0 || reserved <= 0 || !this.content.isAttachedToWindow()
                || this.content.getWindowVisibility() != View.VISIBLE) {
            return;
        }
        this.content.getLocationInWindow(this.location);
        final int row = this.location[1] + this.content.getHeight() - reserved - this.sampleAbove;
        if (row < this.location[1]) {
            return;
        }
        this.source.set(this.location[0], row, this.location[0] + width, row + 1);
        if (this.sampled == null || this.sampled.getWidth() != width) {
            this.sampled = Bitmap.createBitmap(width, 1, Bitmap.Config.ARGB_8888);
        }
        this.copying = true;
        final Bitmap target = this.sampled;
        try {
            PixelCopy.request(window, this.source, target, (result) -> {
                this.copying = false;
                if (result == PixelCopy.SUCCESS) {
                    this.fill = backgroundRow(target);
                    this.content.invalidate();
                }
            }, new Handler(Looper.getMainLooper()));
        } catch (IllegalArgumentException ex) {
            this.copying = false;
            Log.w(LOG_TAG, "Cannot sample the page edge from a window without a surface", ex);
        }
    }

    private static Bitmap backgroundRow(Bitmap row) {
        final int width = row.getWidth();
        final int[] colors = new int[width];
        row.getPixels(colors, 0, width, 0, 0, width, 1);
        final int dominant = dominantColor(colors);
        int leftEnd = 0;
        while (leftEnd < width && colors[leftEnd] == colors[0]) {
            leftEnd++;
        }
        int rightStart = width - 1;
        while (rightStart >= 0 && colors[rightStart] == colors[width - 1]) {
            rightStart--;
        }
        for (int index = leftEnd; index <= rightStart; index++) {
            colors[index] = dominant;
        }
        return Bitmap.createBitmap(colors, width, 1, Bitmap.Config.ARGB_8888);
    }

    private static int dominantColor(int[] colors) {
        final Map<Integer, Integer> counts = new HashMap<>();
        int dominant = colors[0];
        int best = 0;
        for (int color : colors) {
            final Integer previous = counts.get(color);
            final int count = (previous != null) ? previous + 1 : 1;
            counts.put(color, count);
            if (count > best) {
                best = count;
                dominant = color;
            }
        }
        return dominant;
    }

    private static Window windowOf(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper wrapper) {
            if (current instanceof Activity activity) {
                return activity.getWindow();
            }
            current = wrapper.getBaseContext();
        }
        return null;
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

}
