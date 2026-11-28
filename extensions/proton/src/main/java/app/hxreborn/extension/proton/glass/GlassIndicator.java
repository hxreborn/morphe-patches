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
package app.hxreborn.extension.proton.glass;

import android.animation.TimeAnimator;
import android.graphics.Canvas;
import android.graphics.RecordingCanvas;
import android.graphics.RectF;
import android.graphics.RenderNode;
import android.os.Build;
import androidx.annotation.RequiresApi;

import app.hxreborn.extension.proton.AccentColor;

@RequiresApi(Build.VERSION_CODES.S)
public final class GlassIndicator {

    private static final float LEADING_DAMPING_RATIO = 0.68f;

    private static final float LEADING_RESPONSE_S = 0.32f;

    private static final float TRAILING_DAMPING_RATIO = 0.85f;

    private static final float TRAILING_RESPONSE_S = 0.45f;

    private static final float MILLIS_PER_SECOND = 1000f;

    private static final float INSET_DP = 4f;

    private static final float MAX_WIDTH_DP = 96f;

    private static int itemCount;

    private static float itemSpacingDp;

    private static int selectedItem = -1;

    private static GlassIndicator shared;

    private final RenderNode node = new RenderNode("glass indicator");

    private final TimeAnimator animator = new TimeAnimator();

    private final SpringEdge left = new SpringEdge();

    private final SpringEdge right = new SpringEdge();

    private final GlassAppearance appearance;

    private final float density;

    private final RectF bounds = new RectF();

    private final RectF target = new RectF();

    private int index = -1;

    private float width;

    private float height;

    private float radius;

    private boolean dark;

    private GlassIndicator(float density, GlassAppearance appearance) {
        this.density = density;
        this.appearance = appearance;
        this.animator.setTimeListener((animation, totalTime, deltaTime) -> {
            final float seconds = deltaTime / MILLIS_PER_SECOND;
            final boolean leftMoving = this.left.step(seconds);
            final boolean rightMoving = this.right.step(seconds);
            record();
            GlassBackdrop.invalidate();
            if (!leftMoving && !rightMoving) {
                animation.end();
            }
        });
    }

    static GlassIndicator obtain(float density, GlassAppearance appearance) {
        if (shared == null) {
            shared = new GlassIndicator(density, appearance);
        }
        return shared;
    }

    public static void beginItems(float spacingDp) {
        itemCount = 0;
        itemSpacingDp = spacingDp;
    }

    public static void addItem(boolean selected) {
        if (selected) {
            selectedItem = itemCount;
        }
        itemCount++;
    }

    static void refresh() {
        if (shared != null) {
            shared.update();
        }
    }

    void draw(Canvas canvas, float width, float height, float radius, boolean dark) {
        this.width = width;
        this.height = height;
        this.radius = radius;
        this.dark = dark;
        update();
        canvas.drawRenderNode(this.node);
    }

    private void update() {
        if (this.width <= 0f || this.height <= 0f) {
            return;
        }
        if (selectedItem < 0 || selectedItem >= itemCount) {
            this.index = -1;
            this.animator.end();
            this.node.setPosition(0, 0, (int) Math.ceil(this.width), (int) Math.ceil(this.height));
            this.node.beginRecording();
            this.node.endRecording();
            return;
        }
        placeTarget(selectedItem);
        if (this.index < 0) {
            this.left.snapTo(this.target.left);
            this.right.snapTo(this.target.right);
        } else if (selectedItem != this.index) {
            slideTo(this.target.left > this.left.position());
        } else if (!this.animator.isStarted()) {
            this.left.snapTo(this.target.left);
            this.right.snapTo(this.target.right);
        }
        this.index = selectedItem;
        record();
    }

    private void placeTarget(int item) {
        final float inset = INSET_DP * this.density;
        final float spacing = itemSpacingDp * this.density;
        final float itemWidth = (this.width - spacing * (itemCount - 1)) / itemCount;
        final float center = item * (itemWidth + spacing) + itemWidth / 2f;
        final float half = Math.min(itemWidth / 2f - inset, MAX_WIDTH_DP * this.density / 2f);
        this.target.set(Math.max(inset, center - half), inset, Math.min(this.width - inset, center + half),
                this.height - inset);
    }

    private void slideTo(boolean towardsEnd) {
        this.left.animateTo(this.target.left, towardsEnd ? TRAILING_DAMPING_RATIO : LEADING_DAMPING_RATIO,
                towardsEnd ? TRAILING_RESPONSE_S : LEADING_RESPONSE_S);
        this.right.animateTo(this.target.right, towardsEnd ? LEADING_DAMPING_RATIO : TRAILING_DAMPING_RATIO,
                towardsEnd ? LEADING_RESPONSE_S : TRAILING_RESPONSE_S);
        if (!this.animator.isStarted()) {
            this.animator.start();
        }
    }

    private void record() {
        final float inset = INSET_DP * this.density;
        this.bounds.set(Math.max(inset, this.left.position()), this.target.top,
                Math.min(this.width - inset, this.right.position()), this.target.bottom);
        this.node.setPosition(0, 0, (int) Math.ceil(this.width), (int) Math.ceil(this.height));
        final RecordingCanvas recording = this.node.beginRecording();
        try {
            if (this.bounds.width() > 0f && this.bounds.height() > 0f) {
                final float corner = Math.max(0f, Math.min(this.bounds.height() / 2f, this.radius - inset));
                this.appearance.drawIndicator(recording, this.bounds, corner, this.dark,
                        AccentColor.getAccentColor(this.dark));
            }
        } finally {
            this.node.endRecording();
        }
    }

}
