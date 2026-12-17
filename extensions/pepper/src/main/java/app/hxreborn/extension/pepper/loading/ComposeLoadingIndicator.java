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
package app.hxreborn.extension.pepper.loading;

import android.content.Context;
import android.view.View;
import android.widget.ProgressBar;
import kotlin.jvm.functions.Function1;

@SuppressWarnings("unused")
public final class ComposeLoadingIndicator {

    private static final Function1<Context, View> FACTORY = ComposeLoadingIndicator::createView;

    private static final Function1<View, Object> UPDATE = (view) -> null;

    private ComposeLoadingIndicator() {
    }

    public static Function1<Context, View> factory() {
        return FACTORY;
    }

    public static Function1<View, Object> update() {
        return UPDATE;
    }

    private static View createView(Context context) {
        ProgressBar progress = new ProgressBar(context);
        progress.setIndeterminate(true);
        progress.setIndeterminateDrawable(ExpressiveLoadingDrawable.fullSize(context));
        progress.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return progress;
    }

}
