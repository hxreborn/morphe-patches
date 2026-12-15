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
package app.hxreborn.extension.readera.progress;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

@SuppressWarnings("unused")
public final class ProgressChoices {

    static final int CLOCK = 0;

    static final int BATTERY = 1;

    private static final String[] LABELS = { "Clock", "Battery" };

    private ProgressChoices() {
    }

    public static int addRow(View page, int afterRowId, int rowLayoutId) {
        View after = page.findViewById(afterRowId);
        ViewGroup parent = (ViewGroup) after.getParent();
        View row = LayoutInflater.from(page.getContext()).inflate(rowLayoutId, parent, false);
        int id = View.generateViewId();
        row.setId(id);
        parent.addView(row, parent.indexOfChild(after) + 1);
        return id;
    }

    public static View.OnClickListener listener(Object page, int choice) {
        return new ProgressChoiceClick(page, choice);
    }

    public static String label(int choice) {
        return LABELS[choice];
    }

    public static boolean summarize(TextView view, Enum<?> mode) {
        int choice = choiceOf(mode);
        if (choice < 0) {
            return false;
        }
        view.setText(label(choice));
        return true;
    }

    static int choiceOf(Enum<?> mode) {
        if (mode == null) {
            return -1;
        }
        String name = mode.name();
        if ("CLOCK".equals(name)) {
            return CLOCK;
        }
        if ("BATTERY".equals(name)) {
            return BATTERY;
        }
        return -1;
    }

    static void choose(Object page, int choice) {
        throw new IllegalStateException("choose is replaced by the patch");
    }

}
