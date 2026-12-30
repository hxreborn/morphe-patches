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
package app.hxreborn.extension.shared.patchesmenu.motion.letters;

import java.util.ArrayList;
import java.util.List;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.ViewGroup;
import android.widget.TextView;

final class LetterTravel extends TextMotion {

    private static final float LEAVING_END = 0.35f;

    private static final float ARRIVING_START = 0.6f;

    private static final float LINE_WEIGHT = 2f;

    private static final float SMALLEST_SHARED_PART = 1f / 3f;

    private final List<Letter> leaving;

    private final List<Letter> arriving = new ArrayList<>();

    private final List<Letter> origins = new ArrayList<>();

    private final List<Letter> targets = new ArrayList<>();

    private final Paint paint;

    private final int opacity;

    LetterTravel(ViewGroup page, TextView text, String replacement) {
        super(page, text);
        this.paint = paint(text);
        this.opacity = this.paint.getAlpha();
        this.leaving = Letter.all(text.getLayout());
        for (Letter target : Letter.all(layOut(text, replacement))) {
            Letter origin = nearestLeaving(target);
            if (origin != null) {
                this.leaving.remove(origin);
                this.origins.add(origin);
                this.targets.add(target);
            } else {
                this.arriving.add(target);
            }
        }
    }

    static boolean suits(CharSequence text, String replacement) {
        if (!Letter.lettersStandAlone(text) || !Letter.lettersStandAlone(replacement)) {
            return false;
        }
        StringBuilder unmatched = new StringBuilder(text);
        int letters = 0;
        int shared = 0;
        for (int index = 0; index < replacement.length(); index++) {
            if (Character.isWhitespace(replacement.charAt(index))) {
                continue;
            }
            letters++;
            int match = unmatched.indexOf(replacement.substring(index, index + 1));
            if (match >= 0) {
                unmatched.deleteCharAt(match);
                shared++;
            }
        }
        return shared >= letters * SMALLEST_SHARED_PART;
    }

    private Letter nearestLeaving(Letter target) {
        Letter nearest = null;
        float shortest = Float.MAX_VALUE;
        for (int index = 0; index < this.leaving.size(); index++) {
            Letter letter = this.leaving.get(index);
            float distance = Math.abs(letter.left - target.left)
                    + Math.abs(letter.baseline - target.baseline) * LINE_WEIGHT;
            if (distance < shortest && letter.looksLike(target)) {
                nearest = letter;
                shortest = distance;
            }
        }
        return nearest;
    }

    @Override
    void drawText(Canvas canvas, float progress) {
        drawStill(canvas, this.leaving, 1f - progress / LEAVING_END);
        drawStill(canvas, this.arriving, (progress - ARRIVING_START) / (1f - ARRIVING_START));
        this.paint.setAlpha(this.opacity);
        float travelled = easeInOut(progress);
        for (int index = 0; index < this.targets.size(); index++) {
            Letter origin = this.origins.get(index);
            Letter target = this.targets.get(index);
            target.draw(canvas, origin.left + (target.left - origin.left) * travelled,
                    origin.baseline + (target.baseline - origin.baseline) * travelled, this.paint);
        }
    }

    private void drawStill(Canvas canvas, List<Letter> letters, float strength) {
        if (strength <= 0f) {
            return;
        }
        this.paint.setAlpha(Math.round(this.opacity * strength));
        for (int index = 0; index < letters.size(); index++) {
            Letter letter = letters.get(index);
            letter.draw(canvas, letter.left, letter.baseline, this.paint);
        }
    }

    private static float easeInOut(float progress) {
        if (progress < 0.5f) {
            return 4f * progress * progress * progress;
        }
        float remaining = 2f - 2f * progress;
        return 1f - remaining * remaining * remaining / 2f;
    }

}
