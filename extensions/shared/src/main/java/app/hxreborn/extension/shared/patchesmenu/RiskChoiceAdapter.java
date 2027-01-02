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

import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckedTextView;
import android.widget.ListAdapter;

final class RiskChoiceAdapter extends BaseAdapter {

    private final ListAdapter choices;

    private final int firstRisky;

    private final SettingsStyle style;

    private final String risk;

    RiskChoiceAdapter(ListAdapter choices, int firstRisky, SettingsStyle style, String risk) {
        this.choices = choices;
        this.firstRisky = firstRisky;
        this.style = style;
        this.risk = risk;
    }

    @Override
    public int getCount() {
        return this.choices.getCount();
    }

    @Override
    public Object getItem(int position) {
        return this.choices.getItem(position);
    }

    @Override
    public long getItemId(int position) {
        return this.choices.getItemId(position);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View choice = this.choices.getView(position, null, parent);
        return (position >= this.firstRisky && choice instanceof CheckedTextView label)
                ? new RiskChoiceRow(label, this.style, this.risk) : choice;
    }

}
