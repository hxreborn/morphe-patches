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
package app.hxreborn.extension.protonvpn.splittunneling;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ImageView;
import androidx.annotation.AnyThread;
import androidx.annotation.UiThread;
import androidx.annotation.WorkerThread;

import app.hxreborn.extension.protonvpn.settings.VpnSettings;

final class SplitTunnelingIconCache {

    private static final int SCHEMA = 2;

    private static final String DIR_NAME = "split_tunneling_icons";

    private static final String FINGERPRINT_FILE = "fingerprint.txt";

    private static final int ICON_PX = 96;

    private static final int MAX_MEMORY_ICONS = 160;

    private static final Map<String, Drawable> MEMORY = new LinkedHashMap<String, Drawable>(MAX_MEMORY_ICONS, 0.75f,
            true) {

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Drawable> eldest) {
            return size() > MAX_MEMORY_ICONS;
        }

    };

    private static final ExecutorService LOADER = Executors.newSingleThreadExecutor();

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static Map<String, String> entryKeys;

    private SplitTunnelingIconCache() {

    }

    @WorkerThread
    static synchronized void useEntries(Context context, Map<String, String> current) {
        if (current.equals(entryKeys)) {
            return;
        }
        final File dir = new File(context.getFilesDir(), DIR_NAME);
        final Map<String, String> stored = readEntryKeys(dir);
        for (Map.Entry<String, String> entry : stored.entrySet()) {
            if (!entry.getValue().equals(current.get(entry.getKey()))) {
                MEMORY.remove(entry.getKey());
                final File file = new File(dir, entry.getKey() + ".png");
                if (file.isFile() && !file.delete()) {
                    Log.w(VpnSettings.LOG_TAG, "Stale cached icon could not be deleted: " + file.getName());
                }
            }
        }
        entryKeys = new HashMap<>(current);
        writeEntryKeys(dir, current);
    }

    @AnyThread
    static Drawable cachedIcon(String packageName) {
        synchronized (SplitTunnelingIconCache.class) {
            return MEMORY.get(packageName);
        }
    }

    @UiThread
    static void loadIconAsync(Context context, String packageName, ImageView target) {
        final Context appContext = context.getApplicationContext();
        LOADER.execute(() -> {
            final Drawable icon = icon(appContext, packageName);
            MAIN_HANDLER.post(() -> {
                if (packageName.equals(target.getTag())) {
                    target.setImageDrawable(icon);
                }
            });
        });
    }

    @WorkerThread
    static Drawable icon(Context context, String packageName) {
        final String loadedKey;
        synchronized (SplitTunnelingIconCache.class) {
            final Drawable memory = MEMORY.get(packageName);
            if (memory != null) {
                return memory;
            }
            loadedKey = entryKey(packageName);
        }
        final Bitmap stored = readDisk(context, packageName);
        final Bitmap bitmap = (stored != null) ? stored : loadIcon(context, packageName);
        final Drawable icon = new BitmapDrawable(context.getResources(), bitmap);
        synchronized (SplitTunnelingIconCache.class) {
            if (TextUtils.equals(loadedKey, entryKey(packageName))) {
                if (stored == null) {
                    writeDisk(context, packageName, bitmap);
                }
                MEMORY.put(packageName, icon);
            }
        }
        return icon;
    }

    private static String entryKey(String packageName) {
        return (entryKeys != null) ? entryKeys.get(packageName) : null;
    }

    private static Bitmap readDisk(Context context, String packageName) {
        final File file = iconFile(context, packageName);
        if (!file.isFile()) {
            return null;
        }
        return BitmapFactory.decodeFile(file.getAbsolutePath());
    }

    private static Bitmap loadIcon(Context context, String packageName) {
        final PackageManager packageManager = context.getPackageManager();
        Drawable loaded;
        try {
            loaded = packageManager.getApplicationIcon(packageName);
        } catch (PackageManager.NameNotFoundException ex) {
            Log.w(VpnSettings.LOG_TAG, "App icon lookup failed for " + packageName, ex);
            loaded = packageManager.getDefaultActivityIcon();
        }
        return downscale(loaded);
    }

    private static Bitmap downscale(Drawable drawable) {
        final Bitmap bitmap = Bitmap.createBitmap(ICON_PX, ICON_PX, Bitmap.Config.ARGB_8888);
        final Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, ICON_PX, ICON_PX);
        drawable.draw(canvas);
        return bitmap;
    }

    private static File iconFile(Context context, String packageName) {
        return new File(new File(context.getFilesDir(), DIR_NAME), packageName + ".png");
    }

    private static void writeDisk(Context context, String packageName, Bitmap bitmap) {
        final File file = iconFile(context, packageName);
        try {
            final File dir = file.getParentFile();
            if (dir != null && !dir.isDirectory() && !dir.mkdirs()) {
                return;
            }
            try (FileOutputStream out = new FileOutputStream(file)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            }
        } catch (IOException ex) {
            Log.w(VpnSettings.LOG_TAG, "Icon cache could not be saved for " + packageName, ex);
        }
    }

    private static Map<String, String> readEntryKeys(File dir) {
        final Map<String, String> keys = new HashMap<>();
        final File file = new File(dir, FINGERPRINT_FILE);
        if (!file.isFile()) {
            return keys;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            if (!String.valueOf(SCHEMA).equals(reader.readLine())) {
                deleteIcons(dir);
                return keys;
            }
            String line;
            while ((line = reader.readLine()) != null) {
                final int split = line.indexOf('\t');
                if (split > 0) {
                    keys.put(line.substring(0, split), line.substring(split + 1));
                }
            }
            return keys;
        } catch (IOException ex) {
            Log.w(VpnSettings.LOG_TAG, "Icon cache entry keys could not be read", ex);
            return keys;
        }
    }

    private static void writeEntryKeys(File dir, Map<String, String> current) {
        try {
            if (!dir.isDirectory() && !dir.mkdirs()) {
                return;
            }
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(new File(dir, FINGERPRINT_FILE)))) {
                writer.write(String.valueOf(SCHEMA));
                writer.newLine();
                for (Map.Entry<String, String> entry : current.entrySet()) {
                    writer.write(entry.getKey());
                    writer.write('\t');
                    writer.write(entry.getValue());
                    writer.newLine();
                }
            }
        } catch (IOException ex) {
            Log.w(VpnSettings.LOG_TAG, "Icon cache entry keys could not be saved", ex);
        }
    }

    private static void deleteIcons(File dir) {
        final File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (!file.delete()) {
                Log.w(VpnSettings.LOG_TAG, "Stale cached icon could not be deleted: " + file.getName());
            }
        }
    }

}
