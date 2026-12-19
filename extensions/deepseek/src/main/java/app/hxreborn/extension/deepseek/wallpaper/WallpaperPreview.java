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
package app.hxreborn.extension.deepseek.wallpaper;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class WallpaperPreview extends View {

    private static final int WIDTH_DP = 90;

    private static final int HEIGHT_DP = 160;

    private static final int RADIUS_DP = 12;

    private static final int STROKE_DP = 1;

    private static final int ROW_PADDING_DP = 16;

    private static final int DECODE_SCALE = 2;

    private static final String THREAD_NAME = "hxWallpaperPreview";

    private final SettingsStyle style;

    private final WallpaperFit fit;

    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);

    private Bitmap picture;

    WallpaperPreview(Context context, SettingsStyle style, WallpaperFit fit) {
        super(context);
        this.style = style;
        this.fit = fit;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setOutlineProvider(new ViewOutlineProvider() {

            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), style.dp(RADIUS_DP));
            }

        });
        setClipToOutline(true);
    }

    void addTo(LinearLayout card, SettingsRows rows) {
        Context context = getContext();
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER);
        int padding = this.style.dp(ROW_PADDING_DP);
        row.setPadding(padding, padding, padding, padding);
        row.addView(this, new LinearLayout.LayoutParams(this.style.dp(WIDTH_DP), this.style.dp(HEIGHT_DP)));
        rows.addRow(card, row);
        loadPicture(context.getApplicationContext());
    }

    private void loadPicture(Context application) {
        int edge = this.style.dp(HEIGHT_DP) * DECODE_SCALE;
        new Thread(() -> {
            Bitmap decoded = WallpaperStore.load(application, edge);
            post(() -> showPicture(decoded));
        }, THREAD_NAME).start();
    }

    private void showPicture(Bitmap decoded) {
        if (decoded == null) {
            ((View) getParent()).setVisibility(GONE);
            return;
        }
        this.picture = decoded;
        GradientDrawable outline = new GradientDrawable();
        outline.setCornerRadius(this.style.dp(RADIUS_DP));
        outline.setStroke(this.style.dp(STROKE_DP), this.style.divider);
        setForeground(outline);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (this.picture == null) {
            return;
        }
        int page = (ChatWallpaper.baseColor() != 0) ? ChatWallpaper.baseColor() : this.style.screenBackground;
        canvas.drawColor(page);
        this.fit.draw(canvas, this.picture, getWidth(), getHeight(), this.paint);
        canvas.drawColor(ChatWallpaper.pageTint(page, ChatWallpaper.visibility()));
    }

}
