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
package app.hxreborn.extension.readera.listsearch;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.BaseAdapter;
import android.widget.TextView;

final class QueryWatcher implements TextWatcher {

    private final RowFilter filter;

    private final BaseAdapter adapter;

    private final TextView emptyText;

    private final CharSequence hostEmptyText;

    private final CharSequence nothingFoundText;

    QueryWatcher(RowFilter filter, BaseAdapter adapter, TextView emptyText, CharSequence nothingFoundText) {
        this.filter = filter;
        this.adapter = adapter;
        this.emptyText = emptyText;
        this.hostEmptyText = (emptyText != null) ? emptyText.getText() : null;
        this.nothingFoundText = nothingFoundText;
    }

    @Override
    public void beforeTextChanged(CharSequence text, int start, int count, int after) {
    }

    @Override
    public void onTextChanged(CharSequence text, int start, int before, int count) {
    }

    @Override
    public void afterTextChanged(Editable text) {
        boolean wasActive = this.filter.isActive();
        this.filter.setQuery(text);
        if (this.emptyText != null && wasActive != this.filter.isActive()) {
            this.emptyText.setText(this.filter.isActive() ? this.nothingFoundText : this.hostEmptyText);
        }
        this.adapter.notifyDataSetChanged();
    }

}
