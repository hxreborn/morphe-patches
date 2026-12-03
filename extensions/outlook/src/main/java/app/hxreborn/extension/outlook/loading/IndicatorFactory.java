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
package app.hxreborn.extension.outlook.loading;

import java.lang.reflect.Method;

import android.content.Context;
import android.content.res.TypedArray;
import android.view.View;

import app.hxreborn.extension.shared.loading.LoadingIndicatorView;
import app.hxreborn.extension.shared.proxy.ProxyHandler;

final class IndicatorFactory extends ProxyHandler {

    private static final int OUTLOOK_BLUE = 0xFF0078D4;

    @Override
    protected Object handle(Method method, Object[] args) {
        Context context = (Context) args[0];
        LoadingIndicatorView view = new LoadingIndicatorView(context);
        view.setIndicatorColor(accentColor(context));
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        return view;
    }

    private static int accentColor(Context context) {
        TypedArray values = context.obtainStyledAttributes(new int[] { android.R.attr.colorAccent });
        try {
            return values.getColor(0, OUTLOOK_BLUE);
        } finally {
            values.recycle();
        }
    }

}
