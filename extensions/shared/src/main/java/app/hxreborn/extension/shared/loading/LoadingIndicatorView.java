/*
 * Copyright (C) 2024 The Android Open Source Project
 * Copyright © 2026 hxreborn
 * SPDX-License-Identifier: Apache-2.0
 *
 * Adapted from material-components/material-components-android:
 * https://github.com/material-components/material-components-android/commit/66b0eeb53afeb6025ffbbd37734b08e5bce197ed
 * Commit 66b0eeb53afeb6025ffbbd37734b08e5bce197ed (2026-10-12),
 * lib/java/com/google/android/material/loadingindicator/LoadingIndicatorAnimatorDelegate.java and
 * lib/java/com/google/android/material/loadingindicator/LoadingIndicatorDrawingDelegate.java
 */
package app.hxreborn.extension.shared.loading;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

public final class LoadingIndicatorView extends View {

    private static final long DURATION_PER_SHAPE_MS = 650;

    private static final float CONSTANT_ROTATION_PER_SHAPE_DEGREES = 50f;

    private static final float EXTRA_ROTATION_PER_SHAPE_DEGREES = 90f;

    private static final double SPRING_STIFFNESS = 200;

    private static final double SPRING_DAMPING_RATIO = 0.6;

    private static final double SPRING_VALUE_THRESHOLD = 0.01 * 0.75;

    private static final double SPRING_VELOCITY_THRESHOLD = SPRING_VALUE_THRESHOLD * 62.5;

    private static final double NANOS_PER_SECOND = 1e9;

    private static final float CONTAINER_SIZE_DP = 48f;

    private static final float INDICATOR_SIZE_RATIO = 38f / CONTAINER_SIZE_DP;

    private static final float DETERMINATE_DEGREES_PER_PROGRESS = -180f;

    private static final float START_ANGLE_DEGREES = -90f;

    private static final float FULL_TURN_DEGREES = 360f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final LoadingIndicatorShape shape = new LoadingIndicatorShape();

    private final ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);

    private boolean indeterminate;

    private float progress;

    private int morphTarget;

    private float morphFactor;

    private double morphVelocity;

    private long springFrameNanos;

    private float rotationDegrees;

    public LoadingIndicatorView(Context context) {
        super(context);
        this.paint.setStyle(Paint.Style.FILL);
        this.animator.setDuration(DURATION_PER_SHAPE_MS);
        this.animator.setInterpolator(null);
        this.animator.setRepeatCount(ValueAnimator.INFINITE);
        this.animator.addUpdateListener((animation) -> onAnimationFrame(animation.getAnimatedFraction()));
        this.animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationRepeat(Animator animation) {
                LoadingIndicatorView.this.morphTarget++;
            }
        });
    }

    public void setIndicatorColor(int color) {
        if (this.paint.getColor() != color) {
            this.paint.setColor(color);
            invalidate();
        }
    }

    public void setIndeterminate(boolean indeterminate) {
        if (this.indeterminate != indeterminate) {
            this.indeterminate = indeterminate;
            updateAnimator();
            invalidate();
        }
    }

    public void setProgress(float progress) {
        if (this.progress != progress) {
            this.progress = progress;
            invalidate();
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        final int size = Math.round(CONTAINER_SIZE_DP * getResources().getDisplayMetrics().density);
        setMeasuredDimension(resolveSize(size, widthMeasureSpec), resolveSize(size, heightMeasureSpec));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        updateAnimator();
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        updateAnimator();
    }

    @Override
    public void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        updateAnimator();
    }

    @Override
    protected void onDetachedFromWindow() {
        this.animator.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    @SuppressWarnings("NullableProblems")
    protected void onDraw(Canvas canvas) {
        final float radius = Math.min(getWidth(), getHeight()) / 2f * INDICATOR_SIZE_RATIO;
        final float rotation;
        if (this.indeterminate) {
            final int shapeIndex = (int) Math.floor(this.morphFactor);
            final int shapeCount = LoadingIndicatorShape.indeterminateShapeCount();
            this.shape.interpolate(((shapeIndex % shapeCount) + shapeCount) % shapeCount, this.morphFactor - shapeIndex,
                    radius);
            rotation = this.rotationDegrees;
        } else {
            this.shape.interpolateProgress(Math.max(0f, Math.min(1f, this.progress)), radius);
            rotation = this.progress * DETERMINATE_DEGREES_PER_PROGRESS;
        }
        canvas.save();
        canvas.translate(getWidth() / 2f, getHeight() / 2f);
        canvas.rotate(START_ANGLE_DEGREES + rotation);
        canvas.drawPath(this.shape.path(), this.paint);
        canvas.restore();
    }

    private void updateAnimator() {
        final boolean running = this.indeterminate && isAttachedToWindow() && getVisibility() == VISIBLE
                && getWindowVisibility() == VISIBLE;
        if (running && !this.animator.isStarted()) {
            this.morphTarget = 1;
            this.morphFactor = 0f;
            this.morphVelocity = 0;
            this.springFrameNanos = 0;
            this.rotationDegrees = 0f;
            this.animator.start();
        } else if (!running && this.animator.isStarted()) {
            this.animator.cancel();
        }
    }

    private void onAnimationFrame(float animationFraction) {
        stepSpring(System.nanoTime());
        final float shapeBase = this.morphTarget - 1;
        final float timeFraction = (animationFraction == 1f) ? 0f : animationFraction;
        this.rotationDegrees = ((CONSTANT_ROTATION_PER_SHAPE_DEGREES + EXTRA_ROTATION_PER_SHAPE_DEGREES) * shapeBase
                + CONSTANT_ROTATION_PER_SHAPE_DEGREES * timeFraction
                + EXTRA_ROTATION_PER_SHAPE_DEGREES * (this.morphFactor - shapeBase)) % FULL_TURN_DEGREES;
        invalidate();
    }

    private void stepSpring(long frameNanos) {
        final double elapsedSeconds = (this.springFrameNanos == 0) ? 0
                : (frameNanos - this.springFrameNanos) / NANOS_PER_SECOND;
        this.springFrameNanos = frameNanos;
        final double naturalFrequency = Math.sqrt(SPRING_STIFFNESS);
        final double dampedFrequency = naturalFrequency * Math.sqrt(1 - SPRING_DAMPING_RATIO * SPRING_DAMPING_RATIO);
        final double decayRate = SPRING_DAMPING_RATIO * naturalFrequency;
        final double displacement = this.morphFactor - this.morphTarget;
        final double sineCoefficient = (this.morphVelocity + decayRate * displacement) / dampedFrequency;
        final double decay = Math.exp(-decayRate * elapsedSeconds);
        final double cosine = Math.cos(dampedFrequency * elapsedSeconds);
        final double sine = Math.sin(dampedFrequency * elapsedSeconds);
        double nextDisplacement = decay * (displacement * cosine + sineCoefficient * sine);
        double nextVelocity = -decayRate * nextDisplacement
                + decay * dampedFrequency * (sineCoefficient * cosine - displacement * sine);
        if (Math.abs(nextDisplacement) < SPRING_VALUE_THRESHOLD && Math.abs(nextVelocity) < SPRING_VELOCITY_THRESHOLD) {
            nextDisplacement = 0;
            nextVelocity = 0;
        }
        this.morphFactor = (float) (this.morphTarget + nextDisplacement);
        this.morphVelocity = nextVelocity;
    }

}
