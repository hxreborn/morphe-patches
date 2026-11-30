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
package app.hxreborn.extension.showly;

import java.util.List;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import app.hxreborn.extension.shared.GlassBackdrop;

final class GlassBarPreview extends FrameLayout {

    private static final int PREVIEW_HEIGHT_DP = 240;

    private static final int PREVIEW_RADIUS_DP = 12;

    private static final int TILE_HEIGHT_DP = 150;

    private static final int TILE_GAP_DP = 8;

    private static final int TILE_RADIUS_DP = 8;

    private static final int TILES_PER_ROW = 3;

    private static final List<int[]> TILE_GRADIENTS = List.of(new int[] { 0xFF0B4F6C, 0xFF01BAEF },
            new int[] { 0xFFE4572E, 0xFFF3A712 }, new int[] { 0xFF29335C, 0xFFA8C686 },
            new int[] { 0xFF7B2D26, 0xFFF0A202 }, new int[] { 0xFF2E294E, 0xFFD90368 },
            new int[] { 0xFF1B998B, 0xFFC5D86D }, new int[] { 0xFF3D348B, 0xFF7678ED },
            new int[] { 0xFF8C2F39, 0xFFFED0BB }, new int[] { 0xFF0D3B66, 0xFFFAF0CA },
            new int[] { 0xFF453750, 0xFF73648A }, new int[] { 0xFF114B5F, 0xFF88D498 },
            new int[] { 0xFF9E2A2B, 0xFFE09F3E });

    private final SettingsStyle style;

    private final FrameLayout content;

    private final FrameLayout bar;

    private final Drawable barBackground;

    private GlassBackdrop backdrop;

    private int blurStrengthDp;

    GlassBarPreview(Context context, SettingsStyle style) {
        super(context);
        this.style = style;
        Resources resources = context.getResources();
        ScrollView scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOnScrollChangeListener((view, scrollX, scrollY, oldX, oldY) -> invalidate());
        scroll.addView(sampleContent(context),
                new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        this.content = new FrameLayout(context);
        this.content.setBackgroundColor(style.screenBackground);
        this.content.addView(scroll);
        addView(this.content,
                new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        this.barBackground = context.getDrawable(bottomMenuBackground()).mutate();
        this.bar = new FrameLayout(context);
        this.bar.setBackground(this.barBackground);
        this.bar.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        LayoutInflater.from(context).inflate(bottomMenuLayout(), this.bar, true);
        LayoutParams barParams = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                resources.getDimensionPixelSize(bottomMenuHeight()), Gravity.BOTTOM);
        int sideMargin = resources.getDimensionPixelSize(bottomMenuSideMargin());
        barParams.setMargins(sideMargin, 0, sideMargin, resources.getDimensionPixelSize(bottomMenuBottomMargin()));
        addView(this.bar, barParams);

        GradientDrawable outline = new GradientDrawable();
        outline.setColor(style.screenBackground);
        outline.setCornerRadius(style.dp(PREVIEW_RADIUS_DP));
        setBackground(outline);
        setClipToOutline(true);
        setContentDescription("Navigation bar preview. Scroll to compare the blur.");
        updateAppearance();
    }

    private static int bottomMenuLayout() {
        return 0;
    }

    private static int bottomMenuBackground() {
        return 0;
    }

    private static int bottomMenuHeight() {
        return 0;
    }

    private static int bottomMenuSideMargin() {
        return 0;
    }

    private static int bottomMenuBottomMargin() {
        return 0;
    }

    private LinearLayout sampleContent(Context context) {
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        int gap = this.style.dp(TILE_GAP_DP);
        column.setPadding(gap, gap, gap, 0);
        LinearLayout row = null;
        for (int index = 0; index < TILE_GRADIENTS.size(); index++) {
            if (index % TILES_PER_ROW == 0) {
                row = new LinearLayout(context);
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        this.style.dp(TILE_HEIGHT_DP));
                rowParams.bottomMargin = gap;
                column.addView(row, rowParams);
            }
            GradientDrawable poster = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    TILE_GRADIENTS.get(index));
            poster.setCornerRadius(this.style.dp(TILE_RADIUS_DP));
            View tile = new View(context);
            tile.setBackground(poster);
            LinearLayout.LayoutParams tileParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT,
                    1f);
            if (index % TILES_PER_ROW != 0) {
                tileParams.setMarginStart(gap);
            }
            row.addView(tile, tileParams);
        }
        return column;
    }

    void updateAppearance() {
        Context context = getContext();
        this.barBackground.setAlpha(GlassNavigationSettings.tintAlpha(context));
        int blurStrengthDp = GlassNavigationSettings.blurStrengthDp(context);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurStrengthDp > 0
                && blurStrengthDp != this.blurStrengthDp) {
            float radius = this.style.dp(blurStrengthDp);
            if (this.backdrop == null) {
                this.backdrop = new GlassBackdrop(radius);
            } else {
                this.backdrop.setRadius(radius);
            }
        }
        this.blurStrengthDp = blurStrengthDp;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec,
                MeasureSpec.makeMeasureSpec(this.style.dp(PREVIEW_HEIGHT_DP), MeasureSpec.EXACTLY));
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        getParent()
            .requestDisallowInterceptTouchEvent(action != MotionEvent.ACTION_UP && action != MotionEvent.ACTION_CANCEL);
        return super.dispatchTouchEvent(event);
    }

    @Override
    protected boolean drawChild(Canvas canvas, View child, long drawingTime) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && child == this.bar && this.blurStrengthDp > 0
                && canvas.isHardwareAccelerated() && child.getWidth() > 0 && child.getHeight() > 0) {
            int save = canvas.save();
            canvas.translate(child.getLeft(), child.getTop());
            this.backdrop.draw(canvas, this.content, child);
            canvas.restoreToCount(save);
        }
        return super.drawChild(canvas, child, drawingTime);
    }

}
