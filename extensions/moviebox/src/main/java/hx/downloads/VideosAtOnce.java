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
package hx.downloads;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import hx.laboratory.Laboratory;
import hx.platform.PatchSwitches;
import hx.util.Logs;

public final class VideosAtOnce {

    public static final String KEY = "videos_at_once";

    static final String APP_NUMBER_KEY = "videos_at_once_app_number";

    static final String HOST_KEY = "kv_parallel_download_task_num";

    private static final String HOST_STORE_ID = "member_kv";

    private static final int ONE_BY_ONE = 1;

    private static final List<Integer> CHOICES = Collections.unmodifiableList(Arrays.asList(2, 3, 4, 5));

    private final SharedPreferences patches;

    private final SharedPreferences host;

    VideosAtOnce(SharedPreferences patches, SharedPreferences host) {
        this.patches = patches;
        this.host = host;
    }

    public static VideosAtOnce open(Context context, ClassLoader loader) throws ReflectiveOperationException {
        return new VideosAtOnce(context.getSharedPreferences(PatchSwitches.PREFERENCES_NAME, Context.MODE_PRIVATE),
                Laboratory.openStore(loader, HOST_STORE_ID));
    }

    public int appNumber() {
        return isChosen() ? this.patches.getInt(APP_NUMBER_KEY, ONE_BY_ONE) : hostNumber();
    }

    public int current() {
        return isChosen() ? this.patches.getInt(KEY, ONE_BY_ONE) : hostNumber();
    }

    public List<Integer> choices() {
        TreeSet<Integer> choices = new TreeSet<>(CHOICES);
        choices.add(appNumber());
        return new ArrayList<>(choices);
    }

    public boolean save(int videos) {
        int appNumber = appNumber();
        SharedPreferences.Editor editor = this.patches.edit();
        if (videos == appNumber) {
            editor.remove(KEY).remove(APP_NUMBER_KEY);
        } else {
            editor.putInt(KEY, videos).putInt(APP_NUMBER_KEY, appNumber);
        }
        return editor.commit() && this.host.edit().putInt(HOST_KEY, videos).commit();
    }

    void keepChoice() {
        int stored = hostNumber();
        int current = current();
        if (stored == current) {
            return;
        }
        this.patches.edit().putInt(APP_NUMBER_KEY, stored).apply();
        this.host.edit().putInt(HOST_KEY, current).apply();
        Log.i(Logs.TAG, "videos at once: MovieBox allows " + stored + ", using " + current);
    }

    private boolean isChosen() {
        return this.patches.contains(KEY);
    }

    private int hostNumber() {
        return this.host.getInt(HOST_KEY, ONE_BY_ONE);
    }

}
