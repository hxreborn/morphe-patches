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

import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.MenuMotion;
import app.hxreborn.extension.shared.patchesmenu.motion.ScrollPlace;

public final class TextReplacement {

    private static final long ROW_DELAY_MS = 20L;

    private final ViewGroup page;

    private final Rect visible = new Rect();

    private long delayMs;

    private TextReplacement(ViewGroup page) {
        this.page = page;
    }

    public static TextReplacement atOnce() {
        return new TextReplacement(null);
    }

    public static TextReplacement animated(View list) {
        ScrollView scroll = ScrollPlace.enclosingScroll(list);
        return (scroll != null && MenuMotion.isEnabled(list.getContext()))
                ? new TextReplacement((ViewGroup) scroll.getChildAt(0)) : atOnce();
    }

    public void replace(LinearLayout block, List<String> replacements) {
        if (shows(block, replacements)) {
            return;
        }
        RowTransition.finish(block);
        boolean animated = this.page != null && block.isLaidOut() && block.getGlobalVisibleRect(this.visible);
        List<TextMotion> motions = new ArrayList<>();
        for (int index = 0; index < replacements.size(); index++) {
            TextView text = (TextView) block.getChildAt(index);
            String replacement = replacements.get(index);
            if (!animated) {
                text.setText(replacement);
            } else if (!replacement.contentEquals(text.getText())) {
                motions.add(TextMotion.replace(this.page, text, replacement));
            }
        }
        if (animated) {
            RowTransition.start(block, motions, this.delayMs);
            this.delayMs += ROW_DELAY_MS;
        }
    }

    private static boolean shows(LinearLayout block, List<String> replacements) {
        for (int index = 0; index < replacements.size(); index++) {
            if (!replacements.get(index).contentEquals(((TextView) block.getChildAt(index)).getText())) {
                return false;
            }
        }
        return true;
    }

}
