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
package app.hxreborn.extension.iiec.files;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListAdapter;

final class SelectionAdapter extends BaseAdapter {

    private static final int[] ACTIVATED_STATE = { android.R.attr.state_activated };

    private final ListAdapter host;

    private final FileSelection selection;

    private final int selectedColor;

    SelectionAdapter(Context context, ListAdapter host, FileSelection selection) {
        this.host = host;
        this.selection = selection;
        this.selectedColor = themeColor(context, android.R.attr.colorControlHighlight);
    }

    @Override
    public int getCount() {
        return this.host.getCount();
    }

    @Override
    public Object getItem(int position) {
        return this.host.getItem(position);
    }

    @Override
    public long getItemId(int position) {
        return this.host.getItemId(position);
    }

    @Override
    public int getItemViewType(int position) {
        return this.host.getItemViewType(position);
    }

    @Override
    public int getViewTypeCount() {
        return this.host.getViewTypeCount();
    }

    @Override
    public boolean hasStableIds() {
        return this.host.hasStableIds();
    }

    @Override
    public boolean areAllItemsEnabled() {
        return this.host.areAllItemsEnabled();
    }

    @Override
    public boolean isEnabled(int position) {
        return this.host.isEnabled(position);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = this.host.getView(position, convertView, parent);
        if (row.getBackground() == null) {
            StateListDrawable background = new StateListDrawable();
            background.addState(ACTIVATED_STATE, new ColorDrawable(this.selectedColor));
            row.setBackground(background);
        }
        row.setActivated(this.selection.isSelected(position));
        return row;
    }

    private static int themeColor(Context context, int attribute) {
        TypedArray values = context.obtainStyledAttributes(new int[] { attribute });
        try {
            return values.getColor(0, Color.TRANSPARENT);
        } finally {
            values.recycle();
        }
    }

}
