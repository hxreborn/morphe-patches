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
package com.tencent.mmkv;

import java.util.Map;
import java.util.Set;

import android.content.Context;
import android.content.SharedPreferences;
import org.robolectric.RuntimeEnvironment;

public final class MMKV implements SharedPreferences {

    private final SharedPreferences store;

    private MMKV(SharedPreferences store) {
        this.store = store;
    }

    public static MMKV mmkvWithID(String id) {
        return new MMKV(RuntimeEnvironment.getApplication().getSharedPreferences("mmkv_" + id, Context.MODE_PRIVATE));
    }

    @Override
    public Map<String, ?> getAll() {
        return this.store.getAll();
    }

    @Override
    public String getString(String key, String fallback) {
        return this.store.getString(key, fallback);
    }

    @Override
    public Set<String> getStringSet(String key, Set<String> fallback) {
        return this.store.getStringSet(key, fallback);
    }

    @Override
    public int getInt(String key, int fallback) {
        return this.store.getInt(key, fallback);
    }

    @Override
    public long getLong(String key, long fallback) {
        return this.store.getLong(key, fallback);
    }

    @Override
    public float getFloat(String key, float fallback) {
        return this.store.getFloat(key, fallback);
    }

    @Override
    public boolean getBoolean(String key, boolean fallback) {
        return this.store.getBoolean(key, fallback);
    }

    @Override
    public boolean contains(String key) {
        return this.store.contains(key);
    }

    @Override
    public Editor edit() {
        return this.store.edit();
    }

    @Override
    public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        this.store.registerOnSharedPreferenceChangeListener(listener);
    }

    @Override
    public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        this.store.unregisterOnSharedPreferenceChangeListener(listener);
    }

}
