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
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

import android.util.Log;
import android.view.View;
import hx.util.Logs;

final class HostSettingsList {

    private static final String ADAPTER_GETTER = "getAdapter";

    private static final String ITEMS_GETTER = "getData";

    private static final String HOLDER_LOOKUP = "findViewHolderForAdapterPosition";

    private static final String HOLDER_VIEW_FIELD = "itemView";

    private static final String UNSAFE_CLASS = "sun.misc.Unsafe";

    private static final String UNSAFE_INSTANCE = "theUnsafe";

    private static final String UNSAFE_ALLOCATOR = "allocateInstance";

    private final View recycler;

    private final Object adapter;

    private final SettingsMenuConfig config;

    private HostSettingsList(View recycler, Object adapter, SettingsMenuConfig config) {
        this.recycler = recycler;
        this.adapter = adapter;
        this.config = config;
    }

    static HostSettingsList of(View recycler, SettingsMenuConfig config) {
        try {
            Object adapter = recycler.getClass().getMethod(ADAPTER_GETTER).invoke(recycler);
            return (adapter != null) ? new HostSettingsList(recycler, adapter, config) : null;
        } catch (ReflectiveOperationException ex) {
            Log.w(Logs.TAG, "settings list adapter not read", ex);
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    List<Object> items() {
        try {
            return (List<Object>) this.adapter.getClass().getMethod(ITEMS_GETTER).invoke(this.adapter);
        } catch (ReflectiveOperationException | ClassCastException ex) {
            Log.w(Logs.TAG, "settings list items not read", ex);
            return null;
        }
    }

    boolean insert(int index, Object item) {
        try {
            this.adapter.getClass()
                .getMethod(this.config.itemInserter, int.class, Object.class)
                .invoke(this.adapter, index, item);
            return true;
        } catch (ReflectiveOperationException ex) {
            Log.w(Logs.TAG, "settings row not inserted", ex);
            return false;
        }
    }

    View rowAt(int index) {
        try {
            int position = index + headerCount();
            Method lookup = this.recycler.getClass().getMethod(HOLDER_LOOKUP, int.class);
            Object holder = lookup.invoke(this.recycler, position);
            if (holder == null) {
                return null;
            }
            Field itemView = holder.getClass().getField(HOLDER_VIEW_FIELD);
            return (View) itemView.get(holder);
        } catch (ReflectiveOperationException | ClassCastException ex) {
            Log.w(Logs.TAG, "settings row view not read", ex);
            return null;
        }
    }

    static Object copyOf(Object item) {
        try {
            Field theUnsafe = Class.forName(UNSAFE_CLASS).getDeclaredField(UNSAFE_INSTANCE);
            theUnsafe.setAccessible(true);
            Object unsafe = theUnsafe.get(null);
            Object copy = unsafe.getClass().getMethod(UNSAFE_ALLOCATOR, Class.class).invoke(unsafe, item.getClass());
            for (Field field : item.getClass().getDeclaredFields()) {
                if ((field.getModifiers() & Modifier.STATIC) == 0) {
                    field.setAccessible(true);
                    field.set(copy, field.get(item));
                }
            }
            return copy;
        } catch (ReflectiveOperationException ex) {
            Log.w(Logs.TAG, "settings row not copied", ex);
            return null;
        }
    }

    static void copyField(Object from, Object to, String name) {
        if (from.getClass() != to.getClass()) {
            return;
        }
        try {
            Field field = from.getClass().getDeclaredField(name);
            field.setAccessible(true);
            field.set(to, field.get(from));
        } catch (ReflectiveOperationException ex) {
            Log.w(Logs.TAG, "settings row background not matched", ex);
        }
    }

    static boolean showsTitle(Object item, String title, int titleResource) {
        for (Field field : item.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                Object value = field.get(item);
                if (title.equals(value) || (value instanceof Integer && ((Integer) value) == titleResource)) {
                    return true;
                }
            } catch (IllegalAccessException ex) {
                Log.w(Logs.TAG, "settings row field not read", ex);
            }
        }
        return false;
    }

    private int headerCount() {
        try {
            return (Integer) this.adapter.getClass().getMethod(this.config.headerCountGetter).invoke(this.adapter);
        } catch (ReflectiveOperationException | ClassCastException ex) {
            Log.w(Logs.TAG, "settings list header count not read", ex);
            return 0;
        }
    }

}
