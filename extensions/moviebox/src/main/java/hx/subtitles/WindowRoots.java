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
package hx.subtitles;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import android.util.Log;
import android.view.View;
import hx.util.Logs;
import hx.util.Reflect;

final class WindowRoots {

    private static final String WINDOW_MANAGER = "android.view.WindowManagerGlobal";

    private static final String VIEWS_FIELD = "mViews";

    private WindowRoots() {
    }

    @SuppressWarnings("unchecked")
    static List<View> all() {
        try {
            Object windows = Class.forName(WINDOW_MANAGER).getMethod("getInstance").invoke(null);
            return new ArrayList<>((List<View>) Reflect.field(windows, VIEWS_FIELD));
        } catch (ReflectiveOperationException ex) {
            Log.w(Logs.TAG, "windows not listed", ex);
            return Collections.emptyList();
        }
    }

}
