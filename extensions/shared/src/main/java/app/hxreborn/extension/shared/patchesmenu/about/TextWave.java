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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.annotation.TargetApi;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.MenuMotion;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class TextWave extends AnimatorListenerAdapter implements ValueAnimator.AnimatorUpdateListener {

    private static final long DURATION_MS = 520L;

    private static final float DELAY_MS_PER_DP = 0.6f;

    private static final float FADE_OUT_END = 0.45f;

    private static final float ARRIVAL_START = 0.2f;

    private static final int RISE_DP = 14;

    private static final int BLUR_DP = 8;

    private static final float MIN_BLUR_PX = 0.5f;

    private static final int OPAQUE = 255;

    private final LinearLayout row;

    private final LinearLayout block;

    private final BitmapDrawable previous;

    private final int previousHeight;

    private final int height;

    private final int accent;

    private final int[] textColors;

    private final float density;

    private final TimeInterpolator easing = MenuMotion.standardEasing();

    private TextWave(LinearLayout row, LinearLayout block, BitmapDrawable previous, int accent) {
        this.row = row;
        this.block = block;
        this.previous = previous;
        this.previousHeight = block.getHeight();
        this.accent = accent;
        this.density = row.getResources().getDisplayMetrics().density;
        block.measure(View.MeasureSpec.makeMeasureSpec(block.getWidth(), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        this.height = block.getMeasuredHeight();
        this.textColors = new int[block.getChildCount()];
        for (int index = 0; index < this.textColors.length; index++) {
            this.textColors[index] = ((TextView) block.getChildAt(index)).getCurrentTextColor();
        }
    }

    static void change(LinearLayout row, LinearLayout block, int accent, Runnable change) {
        Object running = block.getTag();
        if (running instanceof Animator) {
            ((Animator) running).end();
        }
        Rect visible = new Rect();
        if (!row.isLaidOut() || block.getWidth() == 0 || block.getHeight() == 0 || !row.getGlobalVisibleRect(visible)
                || !MenuMotion.isEnabled(row.getContext())) {
            change.run();
            return;
        }
        BitmapDrawable previous = picture(block);
        change.run();
        TextWave wave = new TextWave(row, block, previous, accent);
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f).setDuration(DURATION_MS);
        animator.setInterpolator(new LinearInterpolator());
        animator.setStartDelay((long) (visible.top / wave.density * DELAY_MS_PER_DP));
        animator.addUpdateListener(wave);
        animator.addListener(wave);
        block.setTag(animator);
        row.getOverlay().add(previous);
        wave.show(0f);
        animator.start();
    }

    private static BitmapDrawable picture(View block) {
        Bitmap bitmap = Bitmap.createBitmap(block.getWidth(), block.getHeight(), Bitmap.Config.ARGB_8888);
        block.draw(new Canvas(bitmap));
        BitmapDrawable picture = new BitmapDrawable(block.getResources(), bitmap);
        picture.setBounds(block.getLeft(), block.getTop(), block.getRight(), block.getBottom());
        return picture;
    }

    @Override
    public void onAnimationUpdate(ValueAnimator animator) {
        show(animator.getAnimatedFraction());
    }

    @Override
    public void onAnimationEnd(Animator animator) {
        this.row.getOverlay().remove(this.previous);
        this.block.setTag(null);
        show(1f);
        setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private void show(float fraction) {
        this.previous.setAlpha(Math.round(OPAQUE * (1f - Math.min(1f, fraction / FADE_OUT_END))));
        float arrived = this.easing.getInterpolation(Math.max(0f, (fraction - ARRIVAL_START) / (1f - ARRIVAL_START)));
        this.block.setAlpha(arrived);
        this.block.setTranslationY((1f - arrived) * RISE_DP * this.density);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            blur((1f - arrived) * BLUR_DP * this.density);
        }
        for (int index = 0; index < this.textColors.length; index++) {
            ((TextView) this.block.getChildAt(index))
                .setTextColor(SettingsStyle.blend(this.accent, this.textColors[index], arrived));
        }
        setHeight(Math.round(this.previousHeight + (this.height - this.previousHeight) * arrived));
    }

    private void setHeight(int height) {
        ViewGroup.LayoutParams params = this.block.getLayoutParams();
        if (params.height != height) {
            params.height = height;
            this.block.setLayoutParams(params);
        }
    }

    @TargetApi(Build.VERSION_CODES.S)
    private void blur(float radius) {
        this.block.setRenderEffect(
                (radius > MIN_BLUR_PX) ? RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.DECAL) : null);
    }

}
