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
package app.hxreborn.extension.shared.patchesmenu;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

public final class MenuSection {

    final String title;

    final String iconName;

    final String summary;

    final LinearLayout card;

    private final List<RowLabels> settings = new ArrayList<>();

    private final View onlyRow;

    public MenuSection(String title, String iconName, String summary, LinearLayout card) {
        this.title = title;
        this.iconName = iconName;
        this.summary = summary;
        this.card = card;
        this.onlyRow = (card.getChildCount() == 1) ? card.getChildAt(0) : null;
        for (int index = 0; index < card.getChildCount(); index++) {
            RowLabels labels = RowLabels.of(card.getChildAt(index));
            if (labels != null) {
                this.settings.add(labels);
            }
        }
    }

    List<String> keys() {
        List<String> keys = new ArrayList<>();
        for (RowLabels labels : this.settings) {
            keys.add(labels.key());
        }
        return keys;
    }

    List<String> shownKeys() {
        List<String> keys = new ArrayList<>();
        for (RowLabels labels : this.settings) {
            if (labels.requirement() == null) {
                keys.add(labels.key());
            }
        }
        return keys;
    }

    void trackNew(NewSettings newSettings) {
        Set<String> unseen = newSettings.unseen();
        for (RowLabels labels : this.settings) {
            labels.showNew(unseen.contains(labels.key()));
            labels.setUseListener(() -> {
                newSettings.markSeen(labels.key());
                labels.showNew(false);
            });
            View row = (View) labels.getParent();
            if (unseen.contains(labels.key()) && !row.hasOnClickListeners()) {
                row.setOnClickListener((view) -> labels.notifyUsed());
            }
        }
    }

    int rowCount() {
        return (this.onlyRow != null) ? 1 : this.card.getChildCount();
    }

    View onlyRow() {
        return this.onlyRow;
    }

    static void detach(View view) {
        if (view.getParent() instanceof ViewGroup parent) {
            parent.removeView(view);
        }
    }

}
