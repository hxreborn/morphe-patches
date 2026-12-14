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
package app.hxreborn.extension.deepseek.keywordrain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;

final class RainView extends View {

    static final int PARTICLE_COUNT = 40;

    static final long DURATION_MS = 3500L;

    private static final float DEFAULT_ANIMATOR_SCALE = 1f;

    private final String emoji;

    private final List<RainParticle> particles = new ArrayList<>();

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final float density;

    private ValueAnimator animator;

    private float progress;

    private RainView(Context context, String emoji) {
        super(context);
        this.emoji = emoji;
        this.density = context.getResources().getDisplayMetrics().density;
        Random random = new Random();
        for (int index = 0; index < PARTICLE_COUNT; index++) {
            this.particles.add(new RainParticle(random));
        }
        this.paint.setTextAlign(Paint.Align.CENTER);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    static void start(Activity activity, String emoji) {
        if (activity.isFinishing() || animationsDisabled(activity)) {
            return;
        }
        ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
        for (int index = 0; index < decor.getChildCount(); index++) {
            if (decor.getChildAt(index) instanceof RainView) {
                return;
            }
        }
        RainView rain = new RainView(activity, emoji);
        decor.addView(rain,
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        rain.play();
    }

    private static boolean animationsDisabled(Context context) {
        float scale = Settings.Global.getFloat(context.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE,
                DEFAULT_ANIMATOR_SCALE);
        return scale == 0f;
    }

    private void play() {
        this.animator = ValueAnimator.ofFloat(0f, 1f);
        this.animator.setDuration(DURATION_MS);
        this.animator.setInterpolator(new LinearInterpolator());
        this.animator.addUpdateListener((updated) -> {
            this.progress = (float) updated.getAnimatedValue();
            if (this.progress >= 1f) {
                remove();
                return;
            }
            invalidate();
        });
        this.animator.start();
    }

    private void remove() {
        ViewGroup parent = (ViewGroup) getParent();
        if (parent != null) {
            parent.removeView(this);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        for (RainParticle particle : this.particles) {
            float fall = particle.progress(this.progress);
            this.paint.setTextSize(particle.size(this.density));
            float baseline = -(this.paint.ascent() + this.paint.descent()) / 2f;
            canvas.save();
            canvas.translate(particle.x(fall, width, this.density), particle.y(fall, height, this.density));
            canvas.rotate(particle.rotation(fall));
            canvas.drawText(this.emoji, 0f, baseline, this.paint);
            canvas.restore();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (this.animator != null) {
            this.animator.removeAllUpdateListeners();
            this.animator.cancel();
        }
        super.onDetachedFromWindow();
    }

}
