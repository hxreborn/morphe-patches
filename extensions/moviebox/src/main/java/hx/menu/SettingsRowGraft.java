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
package hx.menu;

import java.lang.reflect.Field;
import java.util.List;

import android.app.Activity;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import hx.util.Logs;

final class SettingsRowGraft {

    private static final String LISTENER_INFO_FIELD = "mListenerInfo";

    private static final String CLICK_LISTENER_FIELD = "mOnClickListener";

    private final Activity activity;

    private final SettingsMenuConfig config;

    private Object insertedItem;

    private boolean privacyRowMissing;

    private boolean insertPending;

    private View graftedView;

    private View.OnClickListener replacedListener;

    SettingsRowGraft(Activity activity, SettingsMenuConfig config) {
        this.activity = activity;
        this.config = config;
    }

    void place() {
        View recycler = this.activity.findViewById(this.config.listId);
        if (recycler == null) {
            return;
        }
        HostSettingsList list = HostSettingsList.of(recycler, this.config);
        List<Object> items = (list != null) ? list.items() : null;
        if (items == null) {
            return;
        }
        int index = indexOfInserted(items);
        if (index < 0) {
            this.insertedItem = null;
            insertBeforePrivacyRow(recycler, list, items);
            return;
        }
        View row = list.rowAt(index);
        if (row != null) {
            graft(row);
        }
    }

    private int indexOfInserted(List<Object> items) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i) == this.insertedItem) {
                return i;
            }
        }
        return -1;
    }

    private void insertBeforePrivacyRow(View recycler, HostSettingsList list, List<Object> items) {
        if (this.privacyRowMissing || this.insertPending) {
            return;
        }
        String privacyTitle = this.activity.getString(this.config.privacyTitleId);
        for (int i = 0; i < items.size(); i++) {
            if (HostSettingsList.showsTitle(items.get(i), privacyTitle, this.config.privacyTitleId)) {
                Object copy = HostSettingsList.copyOf(items.get(i));
                if (copy != null && i > 0) {
                    HostSettingsList.copyField(items.get(i - 1), copy, this.config.itemBackgroundField);
                }
                if (copy != null) {
                    int position = i;
                    this.insertPending = true;
                    recycler.post(() -> insert(list, position, copy));
                }
                return;
            }
        }
        this.privacyRowMissing = true;
        Log.w(Logs.TAG, "settings menu row not placed, no privacy row in the list");
    }

    private void insert(HostSettingsList list, int position, Object copy) {
        this.insertPending = false;
        if (list.insert(position, copy)) {
            this.insertedItem = copy;
            place();
        }
    }

    private void graft(View row) {
        if (row != this.graftedView) {
            View.OnClickListener original = clickListenerOf(row);
            if (original == null) {
                Log.w(Logs.TAG, "settings menu row not grafted, its click listener is unreadable");
                return;
            }
            restoreGraftedView();
            this.replacedListener = original;
            this.graftedView = row;
            row.setOnClickListener((view) -> showMenu());
        }
        TextView title = row.findViewById(this.config.titleId);
        if (title != null && !SettingsEntry.ROW_TITLE.contentEquals(title.getText())) {
            title.setText(SettingsEntry.ROW_TITLE);
        }
    }

    private void restoreGraftedView() {
        if (this.graftedView != null) {
            this.graftedView.setOnClickListener(this.replacedListener);
        }
        this.graftedView = null;
        this.replacedListener = null;
    }

    private void showMenu() {
        try {
            Class<?> menuClass = Class.forName(this.config.menuClass, true, this.activity.getClassLoader());
            ((MenuLauncher) menuClass.getDeclaredConstructor().newInstance()).show(this.activity,
                    this.activity.getColor(this.config.pageColorId));
        } catch (ReflectiveOperationException | ClassCastException ex) {
            Log.e(Logs.TAG, "settings menu not shown", ex);
        }
    }

    private static View.OnClickListener clickListenerOf(View view) {
        try {
            Field info = View.class.getDeclaredField(LISTENER_INFO_FIELD);
            info.setAccessible(true);
            Object listeners = info.get(view);
            if (listeners == null) {
                return null;
            }
            Field click = listeners.getClass().getDeclaredField(CLICK_LISTENER_FIELD);
            click.setAccessible(true);
            return (View.OnClickListener) click.get(listeners);
        } catch (ReflectiveOperationException | ClassCastException ex) {
            Log.w(Logs.TAG, "settings row click listener not read", ex);
            return null;
        }
    }

}
