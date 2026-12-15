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

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import android.content.Context;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;

import app.hxreborn.extension.readera.PatchSettings;

@SuppressWarnings("unused")
public final class ListSearch {

    private static final Map<Object, RowFilter> FILTERS = new WeakHashMap<>();

    private ListSearch() {
    }

    public static View addSearchField(Object tab, View page) {
        ListView list = findView(page, ListView.class);
        if (list == null) {
            Log.w(PatchSettings.LOG_TAG, "Book list page has no list view");
            return page;
        }
        ListAdapter adapter = list.getAdapter();
        if (!(adapter instanceof BaseAdapter)) {
            Log.w(PatchSettings.LOG_TAG, "Book list page has no row adapter");
            return page;
        }
        Context context = page.getContext();
        View searchView = newSearchView(context, context.getText(searchHintId()));
        EditText field = findView(searchView, EditText.class);
        if (field == null) {
            Log.w(PatchSettings.LOG_TAG, "Search view has no text field");
            return page;
        }
        RowFilter filter = new RowFilter();
        FILTERS.put(adapter, filter);
        FILTERS.put(tab, filter);
        View emptyView = list.getEmptyView();
        TextView emptyText = (emptyView instanceof TextView) ? (TextView) emptyView : null;
        field.addTextChangedListener(
                new QueryWatcher(filter, (BaseAdapter) adapter, emptyText, context.getText(nothingFoundId())));
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        ViewGroup.LayoutParams pageParams = page.getLayoutParams();
        if (pageParams != null) {
            column.setLayoutParams(pageParams);
        }
        column.addView(searchView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        column.addView(page, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return column;
    }

    public static List<?> filterRows(Object adapter, List<?> rows) {
        RowFilter filter = FILTERS.get(adapter);
        return (filter != null) ? filter.filter(rows) : rows;
    }

    public static List<?> filteredRows(Object adapter, List<?> rows) {
        RowFilter filter = FILTERS.get(adapter);
        return (filter != null) ? filter.filteredRows(rows) : rows;
    }

    public static int rowPosition(Object tab, List<?> rows, Object row) {
        RowFilter filter = FILTERS.get(tab);
        return (filter != null) ? filter.positionOf(rows, row) : rows.indexOf(row);
    }

    private static <T extends View> T findView(View view, Class<T> type) {
        if (type.isInstance(view)) {
            return type.cast(view);
        }
        if (!(view instanceof ViewGroup)) {
            return null;
        }
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            T found = findView(group.getChildAt(index), type);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    static String[] searchTexts(Object row) {
        return new String[0];
    }

    static View newSearchView(Context context, CharSequence hint) {
        return null;
    }

    static int searchHintId() {
        return 0;
    }

    static int nothingFoundId() {
        return 0;
    }

}
