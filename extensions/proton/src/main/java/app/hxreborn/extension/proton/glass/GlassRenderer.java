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

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import android.app.Activity;
import android.app.Application;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RecordingCanvas;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import androidx.annotation.RequiresApi;
import app.morphe.extension.shared.Utils;

@RequiresApi(Build.VERSION_CODES.S)
@SuppressWarnings("NullableProblems")
final class GlassRenderer implements Application.ActivityLifecycleCallbacks, ViewTreeObserver.OnPreDrawListener {

    private static final String LOG_TAG = "hxProton";

    private final RenderNode sourceNode = new RenderNode("glass page");

    private final Map<Object, RenderNode> crops = new WeakHashMap<>();

    private final RenderEffect blur;

    private final int outset;

    private WeakReference<View> window = new WeakReference<>(null);

    private Object sourceCoordinates;

    private boolean failed;

    private boolean reportedForeignLayout;

    private boolean released;

    GlassRenderer(int blurStrengthDp, boolean frosted) {
        final float radius = blurStrengthDp * Utils.getContext().getResources().getDisplayMetrics().density;
        this.blur = frosted ? GlassAppearance.frostedBlur(radius)
                : RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP);
        this.outset = (int) Math.ceil(radius);
    }

    @SuppressWarnings({ "DataFlowIssue", "ResultOfMethodCallIgnored" })
    void drawSource(Object scope) {
        this.sourceCoordinates = GlassBackdrop.coordinates(scope);
        final Canvas destination = GlassBackdrop.canvas(scope);
        if (!destination.isHardwareAccelerated()) {
            fail();
        }
        if (this.failed || this.released) {
            GlassBackdrop.drawContent(scope);
            return;
        }
        final long packedSize = GlassBackdrop.size(scope);
        final int width = (int) Math.ceil(Float.intBitsToFloat((int) (packedSize >>> Integer.SIZE)));
        final int height = (int) Math.ceil(Float.intBitsToFloat((int) packedSize));
        if (width <= 0 || height <= 0) {
            GlassBackdrop.drawContent(scope);
            return;
        }
        this.sourceNode.setPosition(0, 0, width, height);
        final RecordingCanvas recording = this.sourceNode.beginRecording(width, height);
        final Canvas previous = GlassBackdrop.replaceCanvas(scope, recording);
        try {
            GlassBackdrop.drawContent(scope);
        } finally {
            GlassBackdrop.replaceCanvas(scope, previous);
            this.sourceNode.endRecording();
        }
        destination.drawRenderNode(this.sourceNode);
    }

    boolean drawBackdrop(Object scope, Canvas destination, float width, float height, Path clip, float alpha) {
        if (!destination.isHardwareAccelerated()) {
            fail();
        }
        if (this.failed || this.released) {
            return false;
        }
        final Object coordinates = GlassBackdrop.coordinates(scope);
        RenderNode crop = this.crops.get(coordinates);
        if (crop == null) {
            crop = new RenderNode("glass backdrop");
            crop.setRenderEffect(this.blur);
            this.crops.put(coordinates, crop);
        }
        final int cropWidth = (int) Math.ceil(width);
        final int cropHeight = (int) Math.ceil(height);
        if (isPageReady(coordinates)) {
            record(crop, coordinates, cropWidth, cropHeight);
        } else {
            recordPageColor(crop, cropWidth, cropHeight);
        }
        crop.setAlpha(alpha);
        final int save = destination.save();
        destination.clipPath(clip);
        destination.drawRenderNode(crop);
        destination.restoreToCount(save);
        return true;
    }

    private boolean isPageReady(Object coordinates) {
        return this.sourceNode.hasDisplayList() && GlassBackdrop.isAttached(this.sourceCoordinates)
                && GlassBackdrop.isAttached(coordinates);
    }

    private void recordPageColor(RenderNode crop, int width, int height) {
        crop.setPosition(-this.outset, -this.outset, width + this.outset, height + this.outset);
        final RecordingCanvas recording = crop.beginRecording(width + this.outset * 2, height + this.outset * 2);
        try {
            recording.drawColor(GlassBackdrop.pageColor());
        } finally {
            crop.endRecording();
        }
    }

    private void record(RenderNode crop, Object coordinates, int width, int height) {
        final long position;
        try {
            position = GlassBackdrop.relativePosition(this.sourceCoordinates, coordinates);
        } catch (IllegalArgumentException ex) {
            if (!this.reportedForeignLayout) {
                this.reportedForeignLayout = true;
                Log.w(LOG_TAG, "Skipping glass for a layout outside this window", ex);
            }
            return;
        }
        final float x = Float.intBitsToFloat((int) (position >>> Integer.SIZE));
        final float y = Float.intBitsToFloat((int) position);
        final int nodeWidth = width + this.outset * 2;
        final int nodeHeight = height + this.outset * 2;
        crop.setPosition(-this.outset, -this.outset, nodeWidth - this.outset, nodeHeight - this.outset);
        final RecordingCanvas recording = crop.beginRecording(nodeWidth, nodeHeight);
        try {
            recording.drawColor(GlassBackdrop.pageColor());
            recording.translate(this.outset - x, this.outset - y);
            recording.drawRenderNode(this.sourceNode);
        } finally {
            crop.endRecording();
        }
    }

    void invalidate() {
        final View decor = this.window.get();
        if (decor != null) {
            decor.postInvalidateOnAnimation();
        }
    }

    private void fail() {
        if (!this.failed) {
            this.failed = true;
            Log.w(LOG_TAG, "Glass effects require a hardware canvas, using solid surfaces");
        }
    }

    @Override
    public boolean onPreDraw() {
        if (this.failed || this.released) {
            return true;
        }
        GlassIndicator.refresh();
        for (Map.Entry<Object, RenderNode> entry : this.crops.entrySet()) {
            final RenderNode crop = entry.getValue();
            if (isPageReady(entry.getKey()) && crop.hasDisplayList()) {
                record(crop, entry.getKey(), crop.getWidth() - this.outset * 2, crop.getHeight() - this.outset * 2);
            }
        }
        return true;
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle state) {
    }

    @Override
    public void onActivityStarted(Activity activity) {
    }

    @Override
    public void onActivityResumed(Activity activity) {
        GlassBackdrop.setRenderer(this);
        final View decor = activity.getWindow().getDecorView();
        this.window = new WeakReference<>(decor);
        decor.getViewTreeObserver().addOnPreDrawListener(this);
    }

    @Override
    public void onActivityPaused(Activity activity) {
        activity.getWindow().getDecorView().getViewTreeObserver().removeOnPreDrawListener(this);
    }

    @Override
    public void onActivityStopped(Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle state) {
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        this.released = true;
        this.sourceCoordinates = null;
        this.window.clear();
        for (RenderNode crop : this.crops.values()) {
            crop.discardDisplayList();
        }
        this.crops.clear();
        this.sourceNode.discardDisplayList();
        GlassBackdrop.releaseRenderer(this);
    }

}
