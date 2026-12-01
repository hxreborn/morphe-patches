/*
 * Copyright (C) 2024 The Android Open Source Project
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: Apache-2.0
 *
 * Adapted from material-components/material-components-android:
 * https://github.com/material-components/material-components-android/commit/66b0eeb53afeb6025ffbbd37734b08e5bce197ed
 * Commit 66b0eeb53afeb6025ffbbd37734b08e5bce197ed (2026-10-12),
 * lib/java/com/google/android/material/loadingindicator/LoadingIndicatorAnimatorDelegate.java and
 * lib/java/com/google/android/material/loadingindicator/LoadingIndicatorDrawingDelegate.java
 */
package app.hxreborn.extension.shared.loading;

import android.graphics.Path;

public final class LoadingIndicatorShape {

    private static final int START_ANCHOR = 0;

    private static final int FIRST_CONTROL = 1;

    private static final int SECOND_CONTROL = 2;

    private static final int END_ANCHOR = 3;

    private static final int AXES = 2;

    private static final float[][] MORPHS = LoadingIndicatorShapes.decodeMorphs();

    private final Path path = new Path();

    public Path path() {
        return this.path;
    }

    public static int indeterminateShapeCount() {
        return LoadingIndicatorShapes.INDETERMINATE_CUBIC_COUNTS.length;
    }

    public void interpolateProgress(float progress, float scale) {
        interpolate(LoadingIndicatorShapes.DETERMINATE_MORPH_INDEX, progress, scale);
    }

    public void interpolate(int index, float fraction, float scale) {
        final float[] morph = MORPHS[index];
        this.path.rewind();
        final int cubics = morph.length / LoadingIndicatorShapes.FLOATS_PER_CUBIC;
        this.path.moveTo(coordinate(morph, 0, START_ANCHOR, 0, fraction, scale),
                coordinate(morph, 0, START_ANCHOR, 1, fraction, scale));
        for (int cubic = 0; cubic < cubics; cubic++) {
            final boolean last = cubic == cubics - 1;
            final int endCubic = (last) ? 0 : cubic;
            final int endAnchor = (last) ? START_ANCHOR : END_ANCHOR;
            this.path.cubicTo(coordinate(morph, cubic, FIRST_CONTROL, 0, fraction, scale),
                    coordinate(morph, cubic, FIRST_CONTROL, 1, fraction, scale),
                    coordinate(morph, cubic, SECOND_CONTROL, 0, fraction, scale),
                    coordinate(morph, cubic, SECOND_CONTROL, 1, fraction, scale),
                    coordinate(morph, endCubic, endAnchor, 0, fraction, scale),
                    coordinate(morph, endCubic, endAnchor, 1, fraction, scale));
        }
        this.path.close();
    }

    private static float coordinate(float[] morph, int cubic, int point, int axis, float fraction, float scale) {
        final int index = cubic * LoadingIndicatorShapes.FLOATS_PER_CUBIC + (point * AXES + axis) * 2;
        final float from = morph[index];
        final float to = morph[index + 1];
        return (from + (to - from) * fraction) * scale;
    }

}
