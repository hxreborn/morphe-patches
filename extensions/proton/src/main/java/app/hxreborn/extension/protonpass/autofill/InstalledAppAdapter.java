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
package app.hxreborn.extension.protonpass.autofill;

import java.util.List;
import java.util.Set;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

final class InstalledAppAdapter extends BaseAdapter {

    private final Activity activity;

    private final int accentColor;

    private final List<InstalledApp> apps;

    private final Set<String> chosen;

    InstalledAppAdapter(Activity activity, int accentColor, List<InstalledApp> apps, Set<String> chosen) {
        this.activity = activity;
        this.accentColor = accentColor;
        this.apps = apps;
        this.chosen = chosen;
    }

    @Override
    public int getCount() {
        return this.apps.size();
    }

    @Override
    public InstalledApp getItem(int position) {
        return this.apps.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        final InstalledAppRow row = (convertView instanceof InstalledAppRow) ? (InstalledAppRow) convertView
                : new InstalledAppRow(this.activity, this.accentColor);
        final InstalledApp app = getItem(position);
        row.bind(app, this.chosen.contains(app.packageName));
        return row;
    }

    void toggle(int position) {
        final String packageName = getItem(position).packageName;
        if (!this.chosen.remove(packageName)) {
            this.chosen.add(packageName);
        }
        notifyDataSetChanged();
    }

}
