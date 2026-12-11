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

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.content.Intent;
import android.database.DataSetObserver;
import android.preference.PreferenceManager;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;

final class FileSelection implements AdapterView.OnItemClickListener, AdapterView.OnItemLongClickListener {

    private static final String LAST_OPEN_DIR_PREF = "get_file_last_open_file_dir_pref";

    private static final String SELECT_ALL = "Select all";

    private static final String CLEAR = "Clear";

    private final Activity activity;

    private final ListAdapter hostAdapter;

    private final AdapterView.OnItemClickListener hostClick;

    private final AdapterView.OnItemLongClickListener hostLongClick;

    private final SelectionAdapter adapter;

    private final SelectedFiles selected = new SelectedFiles();

    private final View bottomBar;

    private final View fileName;

    private final Button openButton;

    private final CharSequence hostButtonText;

    private final ViewGroup.LayoutParams hostButtonParams;

    private FileSelection(Activity activity, ListView list) {
        this.activity = activity;
        this.hostAdapter = list.getAdapter();
        this.hostClick = list.getOnItemClickListener();
        this.hostLongClick = list.getOnItemLongClickListener();
        this.adapter = new SelectionAdapter(activity, this.hostAdapter, this);
        this.bottomBar = activity.findViewById(MultipleFileOpen.bottomBarId());
        this.fileName = activity.findViewById(MultipleFileOpen.fileNameId());
        this.openButton = activity.findViewById(MultipleFileOpen.openButtonId());
        this.hostButtonText = this.openButton.getText();
        this.hostButtonParams = this.openButton.getLayoutParams();
    }

    static void install(Activity activity, ListView list) {
        if (list.getOnItemClickListener() instanceof FileSelection) {
            return;
        }
        FileSelection selection = new FileSelection(activity, list);
        selection.hostAdapter.registerDataSetObserver(new DataSetObserver() {
            @Override
            public void onChanged() {
                selection.onListChanged();
            }

            @Override
            public void onInvalidated() {
                selection.adapter.notifyDataSetInvalidated();
            }
        });
        list.setAdapter(selection.adapter);
        list.setOnItemClickListener(selection);
        list.setOnItemLongClickListener(selection);
    }

    static FileSelection of(Activity activity) {
        View list = activity.findViewById(MultipleFileOpen.listViewId());
        if (!(list instanceof ListView)) {
            return null;
        }
        AdapterView.OnItemClickListener listener = ((ListView) list).getOnItemClickListener();
        return (listener instanceof FileSelection) ? (FileSelection) listener : null;
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        String path = selectablePath(position);
        if (!this.selected.isEmpty() && path != null) {
            toggle(path);
            return;
        }
        this.hostClick.onItemClick(parent, view, position, id);
    }

    @Override
    public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
        String path = selectablePath(position);
        if (this.selected.isEmpty() && path != null) {
            toggle(path);
            return true;
        }
        return this.hostLongClick.onItemLongClick(parent, view, position, id);
    }

    boolean addActions(Menu menu) {
        if (this.selected.isEmpty()) {
            return false;
        }
        addAction(menu, SELECT_ALL, this::selectAll);
        addAction(menu, CLEAR, this::clear);
        showOpenBar();
        return true;
    }

    boolean clear() {
        if (this.selected.isEmpty()) {
            return false;
        }
        changeSelection(this.selected::clear);
        return true;
    }

    private void toggle(String path) {
        changeSelection(() -> this.selected.toggle(path));
    }

    private void selectAll() {
        changeSelection(() -> this.selected.addAll(selectablePaths()));
    }

    private void addAction(Menu menu, String title, Runnable action) {
        menu.add(title).setShowAsActionFlags(MenuItem.SHOW_AS_ACTION_IF_ROOM).setOnMenuItemClickListener((item) -> {
            action.run();
            return true;
        });
    }

    private void changeSelection(Runnable change) {
        boolean wasEmpty = this.selected.isEmpty();
        change.run();
        this.adapter.notifyDataSetChanged();
        onSelectionChanged(wasEmpty);
    }

    private void onListChanged() {
        if (this.selected.isEmpty()) {
            this.adapter.notifyDataSetChanged();
            return;
        }
        changeSelection(() -> this.selected.retainListed(selectablePaths()));
    }

    private void onSelectionChanged(boolean wasEmpty) {
        if (this.selected.isEmpty()) {
            restoreBottomBar();
        } else {
            showOpenBar();
        }
        if (wasEmpty != this.selected.isEmpty()) {
            this.activity.invalidateOptionsMenu();
        }
    }

    private void showOpenBar() {
        this.fileName.setVisibility(View.GONE);
        this.openButton.setText(this.selected.openLabel());
        this.openButton.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        this.openButton.setOnClickListener((view) -> openSelected());
        this.bottomBar.setVisibility(View.VISIBLE);
    }

    private void restoreBottomBar() {
        this.bottomBar.setVisibility(View.GONE);
        this.fileName.setVisibility(View.VISIBLE);
        this.openButton.setText(this.hostButtonText);
        this.openButton.setLayoutParams(this.hostButtonParams);
    }

    private void openSelected() {
        List<String> paths = this.selected.inListOrder(selectablePaths());
        if (paths.isEmpty()) {
            return;
        }
        String first = paths.get(0);
        PreferenceManager.getDefaultSharedPreferences(this.activity)
            .edit()
            .putString(LAST_OPEN_DIR_PREF, new File(first).getParent())
            .apply();
        Intent result = new Intent().putExtra(MultipleFileOpen.EXTRA_FILE_DIR, first)
            .putStringArrayListExtra(MultipleFileOpen.EXTRA_MORE_FILE_PATHS,
                    new ArrayList<>(paths.subList(1, paths.size())));
        this.activity.setResult(Activity.RESULT_OK, result);
        this.activity.finish();
    }

    boolean isSelected(int position) {
        if (this.selected.isEmpty()) {
            return false;
        }
        File file = MultipleFileOpen.itemFile(this.hostAdapter.getItem(position));
        return file != null && this.selected.contains(file.getAbsolutePath());
    }

    private List<String> selectablePaths() {
        List<String> paths = new ArrayList<>();
        for (int position = 0; position < this.hostAdapter.getCount(); position++) {
            String path = selectablePath(position);
            if (path != null) {
                paths.add(path);
            }
        }
        return paths;
    }

    private String selectablePath(int position) {
        if (position < 0 || position >= this.hostAdapter.getCount()) {
            return null;
        }
        File file = MultipleFileOpen.itemFile(this.hostAdapter.getItem(position));
        return (file != null && file.isFile() && file.canRead()) ? file.getAbsolutePath() : null;
    }

}
