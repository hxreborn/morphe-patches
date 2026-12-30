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
package app.hxreborn.extension.shared.patchesmenu.about.translation;

import java.util.ArrayList;
import java.util.List;

import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListAdapter;

import app.hxreborn.extension.shared.patchesmenu.SearchText;

final class LanguageSearchAdapter extends BaseAdapter {

    private final ListAdapter all;

    private final List<SearchText> names;

    private final List<Integer> found = new ArrayList<>();

    LanguageSearchAdapter(ListAdapter all, List<SearchText> names) {
        this.all = all;
        this.names = names;
        search("");
    }

    void search(String query) {
        this.found.clear();
        for (int index = 0; index < this.names.size(); index++) {
            if (this.names.get(index).matches(query)) {
                this.found.add(index);
            }
        }
        notifyDataSetChanged();
    }

    int languageAt(int position) {
        return this.found.get(position);
    }

    int positionOf(int language) {
        return this.found.indexOf(language);
    }

    @Override
    public int getCount() {
        return this.found.size();
    }

    @Override
    public Object getItem(int position) {
        return this.all.getItem(languageAt(position));
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        return this.all.getView(languageAt(position), convertView, parent);
    }

}
