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

import android.graphics.drawable.Drawable;

import app.hxreborn.extension.shared.patchesmenu.PathIcon;

public final class AboutIcons {

    private static final String INFO_STROKE = "M 3 12 C 3 7.03 7.03 3 12 3 C 16.97 3 21 7.03 21 12 C 21 16.97 16.97 "
            + "21 12 21 C 7.03 21 3 16.97 3 12 Z M 12 11 L 12 17";

    private static final String INFO_FILL = "M 10.8 7.8 C 10.8 7.14 11.34 6.6 12 6.6 C 12.66 6.6 13.2 7.14 13.2 7.8 C "
            + "13.2 8.46 12.66 9 12 9 C 11.34 9 10.8 8.46 10.8 7.8 Z";

    private static final String WARNING_STROKE = "M 12 3 L 22 20 L 2 20 Z M 12 9.5 L 12 14";

    private static final String WARNING_FILL = "M 10.9 17 C 10.9 16.39 11.39 15.9 12 15.9 C 12.61 15.9 13.1 16.39 "
            + "13.1 17 C 13.1 17.61 12.61 18.1 12 18.1 C 11.39 18.1 10.9 17.61 10.9 17 Z";

    private static final String CHECK_CIRCLE_STROKE = "M 3 12 C 3 7.03 7.03 3 12 3 C 16.97 3 21 7.03 21 12 C 21 16.97 "
            + "16.97 21 12 21 C 7.03 21 3 16.97 3 12 Z M 8 12.5 L 11 15.5 L 16.5 9";

    private static final String CHECK_CIRCLE_FILL = null;

    private static final String CLOUD_STROKE = "M 7 19 C 4.5 19 2.5 17 2.5 14.5 C 2.5 12.2 4.2 10.3 6.4 10 C "
            + "7.1 7.1 9.3 5 12.2 5 C 15.6 5 18 7.6 18 11 C 20.1 11.1 21.5 12.8 21.5 15 C 21.5 17.3 19.8 19 17.5 19 Z";

    private static final String CHECKLIST_STROKE = "M 3 7 L 5 9 L 9 5 M 3 16 L 5 18 L 9 14 M 12 7 L 21 7 M 12 16 L 21 "
            + "16";

    private static final String CHECKLIST_FILL = null;

    private static final String HISTORY_STROKE = "M 4.48 9.26 C 5.81 5.62 9.57 3.45 13.39 4.12 C 17.21 4.8 20 8.12 20 "
            + "12 C 20 15.88 17.21 19.2 13.39 19.88 C 9.57 20.55 5.81 18.38 4.48 14.74 M 4.5 5 L 4.5 9.5 L 9 9.5 M "
            + "12 8 L 12 12 L 15 14";

    private static final String HISTORY_FILL = null;

    private static final String REPORT_STROKE = "M 6 4 L 18 4 C 19.7 4 21 5.3 21 7 L 21 14 C 21 15.7 19.7 17 18 17 "
            + "L 7.5 17 L 3 20.5 L 3 7 C 3 5.3 4.3 4 6 4 Z M 12 7.5 L 12 10.8 M 12 13.5 L 12 13.6";

    private static final String COFFEE_STROKE = "M 5 4 L 17 4 L 17 12 C 17 14.2 15.2 16 13 16 L 9 16 C 6.8 16 5 14.2 "
            + "5 12 Z M 17 6 L 18.5 6 C 19.9 6 21 6.9 21 8 C 21 9.1 19.9 10 18.5 10 L 17 10 "
            + "M 5 20 L 17 20 M 5 8 L 17 8";

    private static final String SPARKLE_STROKE = null;

    private static final String SPARKLE_FILL = "M 12 3 Q 13 11 21 12 Q 13 13 12 21 Q 11 13 3 12 Q 11 11 12 3 Z";

    private static final String WRENCH_STROKE = "M 5 19 L 12.5 11.5 M 12.5 8 C 12.5 6.07 14.07 4.5 16 4.5 C 17.93 4.5 "
            + "19.5 6.07 19.5 8 C 19.5 9.93 17.93 11.5 16 11.5 C 14.07 11.5 12.5 9.93 12.5 8 Z";

    private static final String WRENCH_FILL = null;

    private static final String UP_ARROW_STROKE = "M 12 19 L 12 5 M 6 11 L 12 5 L 18 11";

    private static final String UP_ARROW_FILL = null;

    private static final String CHEVRON_STROKE = "M 9 6 L 15 12 L 9 18";

    private static final String CHEVRON_FILL = null;

    private static final String LANGUAGE_STROKE = "M 3 12 C 3 7.03 7.03 3 12 3 C 16.97 3 21 7.03 21 12 C 21 16.97 "
            + "16.97 21 12 21 C 7.03 21 3 16.97 3 12 Z M 12 3 C 9.5 5.5 8.5 8.7 8.5 12 C 8.5 15.3 9.5 18.5 12 21 C "
            + "14.5 18.5 15.5 15.3 15.5 12 C 15.5 8.7 14.5 5.5 12 3 Z M 3 12 L 21 12";

    private static final String LANGUAGE_FILL = null;

    private static final String TRANSLATE_STROKE = "M 3 5.5 L 13 5.5 M 8 3 L 8 5.5 M 11 5.5 C 10.5 9 7.5 12.5 3.5 14.5 "
            + "M 5.5 8.5 C 6.5 11 8.5 13 11 14.2 M 11.5 21 L 16 10.5 L 20.5 21 M 13 17.5 L 19 17.5";

    private static final String EXPAND_STROKE = "M 6 9 L 12 15 L 18 9";

    private static final String EXPAND_FILL = null;

    private static final String EXPAND_ALL_STROKE = "M 7 9 L 12 4 L 17 9 M 7 15 L 12 20 L 17 15";

    private static final String COLLAPSE_ALL_STROKE = "M 7 4 L 12 9 L 17 4 M 7 20 L 12 15 L 17 20";

    private static final String COPY_STROKE = "M 9 9 L 18 9 Q 19 9 19 10 L 19 19 Q 19 20 18 20 L 9 20 Q 8 20 8 19 L 8 "
            + "10 Q 8 9 9 9 Z M 16 6 L 16 5 Q 16 4 15 4 L 6 4 Q 5 4 5 5 L 5 15 Q 5 16 6 16 L 8 16";

    private static final String COPY_FILL = null;

    private static final String CODE_STROKE = "M 8 7 L 3 12 L 8 17 M 16 7 L 21 12 L 16 17";

    private static final String CODE_FILL = null;

    private static final String GITHUB_STROKE = null;

    private static final String GITHUB_FILL = "M 12 0.297 C 5.37 0.297 0 5.67 0 12.297 C 0 17.6 3.438 22.097 8.205 "
            + "23.682 C 8.805 23.795 "
            + "9.025 23.424 9.025 23.105 C 9.025 22.82 9.015 22.065 9.01 21.065 C 5.672 21.789 4.968 "
            + "19.455 4.968 19.455 C 4.422 18.07 3.633 17.7 3.633 17.7 C 2.546 16.956 3.717 16.971 3.717 "
            + "16.971 C 4.922 17.055 5.555 18.207 5.555 18.207 C 6.625 20.042 8.364 19.512 9.05 19.205 C "
            + "9.158 18.429 9.467 17.9 9.81 17.6 C 7.145 17.3 4.344 16.268 4.344 11.67 C 4.344 10.36 "
            + "4.809 9.29 5.579 8.45 C 5.444 8.147 5.039 6.927 5.684 5.274 C 5.684 5.274 6.689 4.952 "
            + "8.984 6.504 C 9.944 6.237 10.964 6.105 11.984 6.099 C 13.004 6.105 14.024 6.237 14.984 "
            + "6.504 C 17.264 4.952 18.269 5.274 18.269 5.274 C 18.914 6.927 18.509 8.147 18.389 8.45 C "
            + "19.154 9.29 19.619 10.36 19.619 11.67 C 19.619 16.28 16.814 17.295 14.144 17.59 C 14.564 "
            + "17.95 14.954 18.686 14.954 19.81 C 14.954 21.416 14.939 22.706 14.939 23.096 C 14.939 "
            + "23.411 15.149 23.786 15.764 23.666 C 20.565 22.092 24 17.592 24 12.297 C 24 5.67 18.627 "
            + "0.297 12 0.297 Z";

    private static final String SCALE_STROKE = "M 12 4 L 12 20 M 7 20 L 17 20 M 5 7 L 19 7 M 5 7 L 2.5 13 "
            + "Q 5 15.5 7.5 13 Z M 19 7 L 16.5 13 Q 19 15.5 21.5 13 Z";

    private static final String SCALE_FILL = null;

    private static final String DOCUMENT_STROKE = "M 7 3 L 14 3 L 19 8 L 19 20 Q 19 21 18 21 L 7 21 Q 6 21 6 20 L 6 4 "
            + "Q 6 3 7 3 Z M 14 3 L 14 8 L 19 8 M 9 13 L 15 13 M 9 17 L 15 17";

    private static final String DOCUMENT_FILL = null;

    private static final String EXTERNAL_STROKE = "M 10.5 4 L 5.5 4 Q 4 4 4 5.5 L 4 18.5 Q 4 20 5.5 20 L 18.5 20 Q 20"
            + " 20 20 18.5 L 20 13.5 M 14 4 L 20 4 L 20 10 M 20 4 L 10 14";

    private static final String EXTERNAL_FILL = null;

    private AboutIcons() {
    }

    static Drawable info(int color) {
        return new PathIcon(color, INFO_STROKE, INFO_FILL, false);
    }

    static Drawable warning(int color) {
        return new PathIcon(color, WARNING_STROKE, WARNING_FILL, false);
    }

    static Drawable checkCircle(int color) {
        return new PathIcon(color, CHECK_CIRCLE_STROKE, CHECK_CIRCLE_FILL, false);
    }

    static Drawable language(int color) {
        return new PathIcon(color, LANGUAGE_STROKE, LANGUAGE_FILL, false);
    }

    public static Drawable cloud(int color) {
        return new PathIcon(color, CLOUD_STROKE, null, false);
    }

    static Drawable checklist(int color) {
        return new PathIcon(color, CHECKLIST_STROKE, CHECKLIST_FILL, false);
    }

    static Drawable history(int color) {
        return new PathIcon(color, HISTORY_STROKE, HISTORY_FILL, false);
    }

    static Drawable report(int color) {
        return new PathIcon(color, REPORT_STROKE, null, false);
    }

    static Drawable coffee(int color) {
        return new PathIcon(color, COFFEE_STROKE, null, false);
    }

    static Drawable sparkle(int color) {
        return new PathIcon(color, SPARKLE_STROKE, SPARKLE_FILL, false);
    }

    static Drawable wrench(int color) {
        return new PathIcon(color, WRENCH_STROKE, WRENCH_FILL, false);
    }

    static Drawable upArrow(int color) {
        return new PathIcon(color, UP_ARROW_STROKE, UP_ARROW_FILL, false);
    }

    static Drawable chevron(int color) {
        return new PathIcon(color, CHEVRON_STROKE, CHEVRON_FILL, true);
    }

    public static Drawable translate(int color) {
        return new PathIcon(color, TRANSLATE_STROKE, null, false);
    }

    static Drawable expand(int color) {
        return new PathIcon(color, EXPAND_STROKE, EXPAND_FILL, false);
    }

    static Drawable expandAll(int color) {
        return new PathIcon(color, EXPAND_ALL_STROKE, null, false);
    }

    static Drawable collapseAll(int color) {
        return new PathIcon(color, COLLAPSE_ALL_STROKE, null, false);
    }

    static Drawable copy(int color) {
        return new PathIcon(color, COPY_STROKE, COPY_FILL, false);
    }

    static Drawable github(int color) {
        return new PathIcon(color, GITHUB_STROKE, GITHUB_FILL, false);
    }

    static Drawable code(int color) {
        return new PathIcon(color, CODE_STROKE, CODE_FILL, true);
    }

    static Drawable scale(int color) {
        return new PathIcon(color, SCALE_STROKE, SCALE_FILL, false);
    }

    static Drawable document(int color) {
        return new PathIcon(color, DOCUMENT_STROKE, DOCUMENT_FILL, false);
    }

    static Drawable external(int color) {
        return new PathIcon(color, EXTERNAL_STROKE, EXTERNAL_FILL, true);
    }

}
