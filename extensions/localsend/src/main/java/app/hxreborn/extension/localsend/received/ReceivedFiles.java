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
package app.hxreborn.extension.localsend.received;

import android.app.ActivityManager;
import android.app.Application;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import app.hxreborn.extension.localsend.PatchSettings;

public final class ReceivedFiles {

    private static final Handler MAIN_THREAD = new Handler(Looper.getMainLooper());

    private static final ThreadLocal<String> GALLERY_SAVE_PATH = new ThreadLocal<>();

    private static volatile Context galleryContext;

    private static ReceivedNotification notification;

    private ReceivedFiles() {
    }

    public static void onFileSaved(Context context, String[] paths) {
        announce(context, paths[0], true);
    }

    public static void onGallerySaving(Context context, String path) {
        if (context == null) {
            return;
        }
        galleryContext = context.getApplicationContext();
        GALLERY_SAVE_PATH.set(path);
    }

    public static void onGallerySaved() {
        String path = GALLERY_SAVE_PATH.get();
        GALLERY_SAVE_PATH.remove();
        if (path != null) {
            announce(galleryContext, path, false);
        }
    }

    public static String fileProviderAuthority() {
        return "";
    }

    private static void announce(Context context, String path, boolean opensFile) {
        if (!PatchSettings.receivedNotification(context) || isAppInFront()) {
            return;
        }
        Context application = context.getApplicationContext();
        MAIN_THREAD.post(() -> {
            if (notification == null) {
                notification = new ReceivedNotification(application, new ReceivedStrings(application),
                        fileProviderAuthority(), MAIN_THREAD);
                ((Application) application).registerActivityLifecycleCallbacks(new ReceivedCountReset(notification));
            }
            notification.add(path, opensFile);
        });
    }

    private static boolean isAppInFront() {
        ActivityManager.RunningAppProcessInfo state = new ActivityManager.RunningAppProcessInfo();
        ActivityManager.getMyMemoryState(state);
        return state.importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND;
    }

}
