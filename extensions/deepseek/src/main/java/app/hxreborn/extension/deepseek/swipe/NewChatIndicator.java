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
package app.hxreborn.extension.deepseek.swipe;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;

import app.hxreborn.extension.deepseek.settings.SettingsStyle;
import app.hxreborn.extension.deepseek.theme.AccentTheme;
import app.hxreborn.extension.shared.dimensions.Dimensions;

final class NewChatIndicator extends Drawable {

    private static final int HEIGHT_DP = 44;

    private static final int ICON_DP = 20;

    private static final int GAP_DP = 8;

    private static final int SIDE_PADDING_DP = 16;

    private static final int LABEL_SP = 15;

    private static final int SHADOW_RADIUS_DP = 8;

    private static final int SHADOW_OFFSET_DP = 2;

    private static final int SHADOW_COLOR = 0x33000000;

    private static final int READY_CONTENT_COLOR = 0xFFFFFFFF;

    private static final long UNSIGNED_COLOR_MASK = 0xFFFFFFFFL;

    private static final float RISE_FRACTION = 0.55f;

    private static final float VISIBLE_PROGRESS = 0.4f;

    private static final float RESTING_SCALE = 0.9f;

    private static final int OPAQUE = 255;

    private static final long FADE_MS = 150L;

    private final Paint surface = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF pill = new RectF();

    private final Drawable icon;

    private final String text;

    private final RectF layer = new RectF();

    private final float textLeft;

    private final View host;

    private final float centerX;

    private final float listEnd;

    private final int restingSurface;

    private final int restingContent;

    private final int readySurface;

    private float scale;

    private float opacity;

    private float centerY;

    NewChatIndicator(View host, float centerX, float listEnd) {
        Context context = host.getContext();
        SettingsStyle style = new SettingsStyle(context);
        this.host = host;
        float iconSize = Dimensions.dpExact(context, ICON_DP);
        float gap = Dimensions.dpExact(context, GAP_DP);
        float shadowReach = Dimensions.dpExact(context, SHADOW_RADIUS_DP + SHADOW_OFFSET_DP);
        this.centerX = centerX;
        this.listEnd = listEnd;
        this.restingSurface = style.cardSurface;
        this.restingContent = style.primaryText;
        this.readySurface = (int) AccentTheme.accent(style.accent & UNSIGNED_COLOR_MASK);
        this.icon = context.getDrawable(NewChatSwipeHost.iconId()).mutate();
        this.text = context.getString(NewChatSwipeHost.labelId());
        boolean rightToLeft = context.getResources()
            .getConfiguration()
            .getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        this.label.setTypeface(style.medium);
        this.label.setTextSize(Dimensions.spExact(context, LABEL_SP));
        this.surface.setShadowLayer(Dimensions.dpExact(context, SHADOW_RADIUS_DP), 0f,
                Dimensions.dpExact(context, SHADOW_OFFSET_DP), SHADOW_COLOR);
        float contentWidth = iconSize + gap + this.label.measureText(this.text);
        float halfWidth = contentWidth / 2f + Dimensions.dpExact(context, SIDE_PADDING_DP);
        float halfHeight = Dimensions.dpExact(context, HEIGHT_DP) / 2f;
        this.pill.set(-halfWidth, -halfHeight, halfWidth, halfHeight);
        this.layer.set(this.pill);
        this.layer.inset(-shadowReach, -shadowReach);
        float iconLeft = rightToLeft ? contentWidth / 2f - iconSize : -contentWidth / 2f;
        this.textLeft = rightToLeft ? -contentWidth / 2f : iconLeft + iconSize + gap;
        int iconEdge = Math.round(iconLeft);
        int iconTop = Math.round(-iconSize / 2f);
        int iconPixels = Math.round(iconSize);
        this.icon.setBounds(iconEdge, iconTop, iconEdge + iconPixels, iconTop + iconPixels);
        setBounds(0, 0, host.getWidth(), host.getHeight());
        host.getOverlay().add(this);
    }

    void show(float offsetPx, float progress, boolean ready) {
        this.opacity = Math.min(1f, progress / VISIBLE_PROGRESS);
        this.scale = RESTING_SCALE + (1f - RESTING_SCALE) * Math.min(1f, progress);
        this.centerY = this.listEnd - RISE_FRACTION * offsetPx;
        this.surface.setColor(ready ? this.readySurface : this.restingSurface);
        int content = ready ? READY_CONTENT_COLOR : this.restingContent;
        this.label.setColor(content);
        this.icon.setTint(content);
        invalidateSelf();
    }

    void dismiss() {
        ValueAnimator fade = ValueAnimator.ofFloat(this.opacity, 0f);
        fade.setDuration(FADE_MS);
        fade.addUpdateListener((animation) -> {
            this.opacity = (float) animation.getAnimatedValue();
            invalidateSelf();
            if (this.opacity == 0f) {
                this.host.getOverlay().remove(this);
            }
        });
        fade.start();
    }

    @Override
    public void draw(Canvas canvas) {
        if (this.opacity == 0f) {
            return;
        }
        int saved = canvas.save();
        canvas.translate(this.centerX, this.centerY);
        canvas.scale(this.scale, this.scale);
        canvas.saveLayerAlpha(this.layer, Math.round(OPAQUE * this.opacity));
        float radius = this.pill.height() / 2f;
        canvas.drawRoundRect(this.pill, radius, radius, this.surface);
        this.icon.draw(canvas);
        canvas.drawText(this.text, this.textLeft, -(this.label.ascent() + this.label.descent()) / 2f, this.label);
        canvas.restoreToCount(saved);
    }

    @Override
    public void setAlpha(int alpha) {
        this.opacity = (float) alpha / OPAQUE;
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        this.surface.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

}
