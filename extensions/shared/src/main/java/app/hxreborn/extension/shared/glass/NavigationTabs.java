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

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

final class NavigationTabs {

    private static final int MIN_TABS = 2;

    private static final float MAX_LABEL_FONT_SCALE = 1.3f;

    private static final int RIPPLE_SEARCH_DEPTH = 2;

    private final int iconId;

    private final int labelId;

    private final List<View> items = new ArrayList<>();

    private final Map<View, Integer> baseGravities = new WeakHashMap<>();

    private final Map<View, Integer> baseTopMargins = new WeakHashMap<>();

    private final Set<View> hiddenLabels = Collections.newSetFromMap(new WeakHashMap<>());

    private final Map<TextView, Float> fittedTextSizes = new WeakHashMap<>();

    private final Set<Drawable> transparentRipples = Collections.newSetFromMap(new WeakHashMap<>());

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

    void makeRipplesTransparent() {
        for (View item : this.items) {
            makeRipplesTransparent(item, RIPPLE_SEARCH_DEPTH);
        }
    }

    private void makeRipplesTransparent(View view, int depth) {
        makeTransparent(view.getBackground());
        makeTransparent(view.getForeground());
        if (depth > 0 && view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                makeRipplesTransparent(group.getChildAt(index), depth - 1);
            }
        }
    }

    private void makeTransparent(Drawable drawable) {
        if (drawable instanceof RippleDrawable ripple && this.transparentRipples.add(ripple)) {
            ripple.setColor(ColorStateList.valueOf(Color.TRANSPARENT));
        }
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

    boolean showLabels(LabelsMode mode) {
        boolean changed = false;
        final float fontScale = this.items.isEmpty() ? 1f
                : this.items.get(0).getResources().getConfiguration().fontScale;
        for (View item : this.items) {
            changed |= showLabel(item, mode.showsLabels());
            if (fontScale > 1f) {
                changed |= fitLabel(item, fontScale);
            }
        }
        return changed;
    }

    private boolean fitLabel(View item, float fontScale) {
        final View label = label(item);
        final int width = item.getWidth() - item.getPaddingLeft() - item.getPaddingRight();
        if (label == null || width <= 0) {
            return false;
        }
        return fitText(label, Math.min(1f, MAX_LABEL_FONT_SCALE / fontScale), 1f / fontScale, width);
    }

    private boolean fitText(View view, float scale, float minScale, int width) {
        if (view instanceof TextView text) {
            return fitTextSize(text, scale, minScale, width);
        }
        boolean changed = false;
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                changed |= fitText(group.getChildAt(index), scale, minScale, width);
            }
        }
        return changed;
    }

    private boolean fitTextSize(TextView text, float scale, float minScale, int width) {
        final float current = text.getTextSize();
        final Float fitted = this.fittedTextSizes.get(text);
        if (fitted != null && fitted == current) {
            return false;
        }
        float target = current * scale;
        final float textWidth = text.getPaint().measureText(text.getText(), 0, text.length());
        if (textWidth > 0) {
            target = Math.min(target, current * width / textWidth);
        }
        target = Math.max(target, current * minScale);
        this.fittedTextSizes.put(text, target);
        if (target == current) {
            return false;
        }
        text.setTextSize(TypedValue.COMPLEX_UNIT_PX, target);
        scaleFixedHeight(text, target / current);
        return true;
    }

    private static void scaleFixedHeight(View view, float scale) {
        final ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params == null || params.height <= 0) {
            return;
        }
        params.height = Math.round(params.height * scale);
        view.setLayoutParams(params);
    }

    int labelColor(View item) {
        final TextView label = firstText((this.labelId != 0) ? item.findViewById(this.labelId) : null);
        return (label != null) ? label.getCurrentTextColor() : 0;
    }

    View firstUnselected(View selected) {
        for (View item : this.items) {
            if (item != selected) {
                return item;
            }
        }
        return null;
    }

    private static TextView firstText(View view) {
        if (view instanceof TextView text) {
            return text;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                final TextView text = firstText(group.getChildAt(index));
                if (text != null) {
                    return text;
                }
            }
        }
        return null;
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
