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
package app.hxreborn.extension.shared.glass;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

final class NavigationTabs {

    private static final float UNSELECTED_ALPHA = 0.6f;

    private static final int MIN_TABS = 2;

    private final int iconId;

    private final int labelId;

    private final List<View> items = new ArrayList<>();

    private final Map<View, Integer> baseGravities = new WeakHashMap<>();

    private final Map<View, Integer> baseTopMargins = new WeakHashMap<>();

    private final Set<View> hiddenLabels = Collections.newSetFromMap(new WeakHashMap<>());

    private ViewGroup row;

    NavigationTabs(int iconId, int labelId) {
        this.iconId = iconId;
        this.labelId = labelId;
    }

    List<View> items() {
        return this.items;
    }

    View refresh(View navigation) {
        this.items.clear();
        if (this.row == null || !this.row.isAttachedToWindow()) {
            this.row = findRow(navigation);
        }
        if (this.row == null) {
            return null;
        }
        View selected = null;
        for (int index = 0; index < this.row.getChildCount(); index++) {
            final View child = this.row.getChildAt(index);
            if (child.getVisibility() == View.VISIBLE && child.hasOnClickListeners()) {
                this.items.add(child);
                if (child.isSelected()) {
                    selected = child;
                }
            }
        }
        return selected;
    }

    List<Boolean> visibility(View navigation) {
        refresh(navigation);
        if (this.row == null) {
            return List.of();
        }
        final List<Boolean> visibility = new ArrayList<>();
        for (int index = 0; index < this.row.getChildCount(); index++) {
            final View child = this.row.getChildAt(index);
            if (child.hasOnClickListeners()) {
                visibility.add(child.getVisibility() == View.VISIBLE);
            }
        }
        return visibility;
    }

    boolean showSelection(LabelsMode mode, View selected) {
        boolean changed = false;
        for (View item : this.items) {
            final boolean isSelected = item == selected;
            item.setAlpha(isSelected ? 1f : UNSELECTED_ALPHA);
            changed |= showLabel(item, mode.showsLabels());
        }
        return changed;
    }

    View icon(View item) {
        return visibleChild(item, this.iconId);
    }

    View label(View item) {
        return visibleChild(item, this.labelId);
    }

    private static View visibleChild(View item, int id) {
        final View view = (id != 0) ? item.findViewById(id) : null;
        return (view != null && view.getVisibility() == View.VISIBLE) ? view : null;
    }

    private static ViewGroup findRow(View view) {
        if (!(view instanceof ViewGroup group)) {
            return null;
        }
        int clickable = 0;
        for (int index = 0; index < group.getChildCount(); index++) {
            if (group.getChildAt(index).hasOnClickListeners()) {
                clickable++;
            }
        }
        if (clickable >= MIN_TABS) {
            return group;
        }
        for (int index = 0; index < group.getChildCount(); index++) {
            final ViewGroup row = findRow(group.getChildAt(index));
            if (row != null) {
                return row;
            }
        }
        return null;
    }

    private boolean showLabel(View item, boolean show) {
        final View label = (this.labelId != 0) ? item.findViewById(this.labelId) : null;
        if (label == null) {
            return false;
        }
        final boolean hiddenByBar = this.hiddenLabels.contains(label);
        final boolean visible = label.getVisibility() == View.VISIBLE;
        if (!hiddenByBar && !visible) {
            return false;
        }
        boolean changed = false;
        if (show && hiddenByBar) {
            label.setVisibility(View.VISIBLE);
            this.hiddenLabels.remove(label);
            changed = true;
        } else if (!show && visible) {
            if (item.getContentDescription() == null && label instanceof TextView text) {
                item.setContentDescription(text.getText());
            }
            label.setVisibility(View.GONE);
            this.hiddenLabels.add(label);
            changed = true;
        }
        return centerIcon(item, !show) || changed;
    }

    private boolean centerIcon(View item, boolean center) {
        final View icon = (this.iconId != 0) ? item.findViewById(this.iconId) : null;
        final View slot = (icon != null) ? childOf(item, icon) : null;
        if (slot == null || !(slot.getLayoutParams() instanceof FrameLayout.LayoutParams params)) {
            return false;
        }
        if (!center) {
            final Integer baseGravity = this.baseGravities.remove(slot);
            final Integer baseTopMargin = this.baseTopMargins.remove(slot);
            if (baseGravity == null || baseTopMargin == null) {
                return false;
            }
            params.gravity = baseGravity;
            params.topMargin = baseTopMargin;
            slot.setLayoutParams(params);
            return true;
        }
        if (!this.baseGravities.containsKey(slot)) {
            this.baseGravities.put(slot, params.gravity);
            this.baseTopMargins.put(slot, params.topMargin);
        }
        if (params.gravity == Gravity.CENTER && params.topMargin == 0) {
            return false;
        }
        params.gravity = Gravity.CENTER;
        params.topMargin = 0;
        slot.setLayoutParams(params);
        return true;
    }

    private static View childOf(View item, View descendant) {
        View view = descendant;
        while (view.getParent() != item) {
            if (!(view.getParent() instanceof View parent)) {
                return null;
            }
            view = parent;
        }
        return view;
    }

}
