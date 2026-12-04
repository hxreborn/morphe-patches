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

import app.hxreborn.extension.shared.loading.LoadingIndicatorView;
import app.hxreborn.extension.shared.proxy.ProxyHandler;

final class IndicatorUpdate extends ProxyHandler {

    private final boolean indeterminate;

    private final float progress;

    private final boolean tinted;

    private final int color;

    private IndicatorUpdate(boolean indeterminate, float progress, boolean tinted, int color) {
        this.indeterminate = indeterminate;
        this.progress = progress;
        this.tinted = tinted;
        this.color = color;
    }

    static IndicatorUpdate themed(boolean indeterminate, float progress) {
        return new IndicatorUpdate(indeterminate, progress, false, 0);
    }

    static IndicatorUpdate tinted(int color) {
        return new IndicatorUpdate(true, 0f, true, color);
    }

    @Override
    protected Object handle(Method method, Object[] args) {
        LoadingIndicatorView view = (LoadingIndicatorView) args[0];
        if (this.tinted) {
            view.setIndicatorColor(this.color);
        }
        view.setIndeterminate(this.indeterminate);
        view.setProgress(this.progress);
        view.setAccessibilityDelegate(ProgressAccessibility.of(this.indeterminate, this.progress));
        return null;
    }

}
