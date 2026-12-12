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

import java.util.List;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.dimensions.Dimensions;

public final class GlassPreview extends FrameLayout {

    private static final int PREVIEW_HEIGHT_DP = 136;

    private static final int PREVIEW_RADIUS_DP = 28;

    private static final int BAR_SIDE_MARGIN_DP = 24;

    private static final int BAR_BOTTOM_MARGIN_DP = 8;

    private static final int PAGE_PADDING_DP = 16;

    private static final int TILE_BOTTOM_INSET_DP = 4;

    private static final int TILE_GAP_DP = 12;

    private static final int TILE_RADIUS_DP = 20;

    private static final List<int[]> TILE_COLORS = List.of(new int[] { 0xFF1F6F78, 0xFF3A3F8F },
            new int[] { 0xFFB7793A, 0xFF8E4A2B });

    private static final List<Float> TILE_WEIGHTS = List.of(3f, 2f);

    private final TabRowFactory tabs;

    private final int barHeight;

    private final FrameLayout screen;

    private final FrameLayout content;

    private FloatingNavigationView bar;

    private final int selectedTab;

    private final GradientDrawable outline = new GradientDrawable();

    public GlassPreview(Context context, int selectedTab, TabRowFactory tabs, int barHeight) {
        super(context);
        this.tabs = tabs;
        this.barHeight = barHeight;
        this.selectedTab = selectedTab;
        this.content = new FrameLayout(context);
        this.content.addView(placeholderPage(context));
        this.screen = new FrameLayout(context);
        this.screen.setPivotX(0);
        this.screen.setPivotY(0);
        this.screen.addView(this.content,
                new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        addView(this.screen);
        this.outline.setCornerRadius(dp(PREVIEW_RADIUS_DP));
        setBackground(this.outline);
        setClipToOutline(true);
        setContentDescription(NavigationBarText.text(getContext(), "preview", "Navigation bar preview"));
        update();
    }

    void setSurfaceColor(int color) {
        this.outline.setColor(color);
        this.content.setBackgroundColor(color);
    }

    public void update() {
        if (this.bar != null) {
            this.bar.reload();
            return;
        }
        final Context context = getContext();
        this.bar = new FloatingNavigationView(context, null, true);
        this.bar.setSource(this.content);
        this.bar.addView(this.tabs.createRow(context),
                new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, this.barHeight));
        this.bar.onFinishInflate();
        final LayoutParams params = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        final int side = (int) dp(BAR_SIDE_MARGIN_DP);
        params.setMargins(side, 0, side, (int) dp(BAR_BOTTOM_MARGIN_DP));
        this.screen.addView(this.bar, params);
        this.bar.selectTab(this.selectedTab);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        final int width = MeasureSpec.getSize(widthMeasureSpec);
        final int height = (int) dp(PREVIEW_HEIGHT_DP);
        setMeasuredDimension(width, height);
        final int screenWidth = getResources().getDisplayMetrics().widthPixels;
        final float scale = (float) width / screenWidth;
        this.screen.setScaleX(scale);
        this.screen.setScaleY(scale);
        this.screen.measure(MeasureSpec.makeMeasureSpec(screenWidth, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(Math.round(height / scale), MeasureSpec.EXACTLY));
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        this.screen.layout(0, 0, this.screen.getMeasuredWidth(), this.screen.getMeasuredHeight());
    }

    private float dp(int value) {
        return Dimensions.dpExact(getContext(), value);
    }

    private LinearLayout placeholderPage(Context context) {
        final LinearLayout page = new LinearLayout(context);
        final int padding = (int) dp(PAGE_PADDING_DP);
        page.setPadding(padding, padding, padding, (int) dp(TILE_BOTTOM_INSET_DP));
        for (int index = 0; index < TILE_COLORS.size(); index++) {
            final LinearLayout.LayoutParams tileParams = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.MATCH_PARENT, TILE_WEIGHTS.get(index));
            if (index > 0) {
                tileParams.setMarginStart((int) dp(TILE_GAP_DP));
            }
            page.addView(tile(context, TILE_COLORS.get(index)), tileParams);
        }
        return page;
    }

    private View tile(Context context, int[] colors) {
        final GradientDrawable fill = new GradientDrawable(GradientDrawable.Orientation.TL_BR, colors);
        fill.setCornerRadius(dp(TILE_RADIUS_DP));
        final View tile = new View(context);
        tile.setBackground(fill);
        return tile;
    }

}
