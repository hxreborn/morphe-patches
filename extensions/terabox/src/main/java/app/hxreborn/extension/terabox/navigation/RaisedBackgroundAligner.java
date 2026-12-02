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
package app.hxreborn.extension.terabox.navigation;

import android.view.View;
import android.view.ViewGroup;

final class RaisedBackgroundAligner implements View.OnLayoutChangeListener {

    private static final int MATCH_CONSTRAINT = 0;

    private final View background;

    private final View teraAiTab;

    RaisedBackgroundAligner(View background, View teraAiTab) {
        this.background = background;
        this.teraAiTab = teraAiTab;
    }

    @Override
    public void onLayoutChange(View tabBar, int left, int top, int right, int bottom, int oldLeft, int oldTop,
            int oldRight, int oldBottom) {
        int offset = (this.teraAiTab.getVisibility() == View.VISIBLE)
                ? (this.teraAiTab.getLeft() + this.teraAiTab.getRight() - tabBar.getWidth()) / 2 : 0;
        this.background.setTranslationX(offset);
        int width = (offset == 0) ? MATCH_CONSTRAINT : tabBar.getWidth() + 4 * Math.abs(offset);
        ViewGroup.LayoutParams params = this.background.getLayoutParams();
        if (params != null && params.width != width) {
            params.width = width;
            this.background.post(() -> this.background.setLayoutParams(params));
        }
    }

}
