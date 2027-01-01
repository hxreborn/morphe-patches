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
package hx.subtitles;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collection;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import hx.util.Logs;
import hx.util.Reflect;

final class HostSubtitles {

    static final String MANAGER = "com.transsion.subtitle_download.SubtitleDownloadManager";

    private static final String ROW = "com.transsion.subtitle_download.db.SubtitleDownloadTable";

    private static final String CONTINUATION = "kotlin.coroutines.Continuation";

    private static final String EMPTY_CONTEXT = "kotlin.coroutines.EmptyCoroutineContext";

    private static final String UNIT = "kotlin.Unit";

    private static final int RESOURCE_ID_ARGUMENT = 2;

    private static final int STREAM_TYPE = 1;

    private static final int SEARCHED_TYPE = 2;

    private static final int DOWNLOADED_STATUS = 5;

    private final ClassLoader loader;

    private final Class<?> managerClass;

    private final Class<?> rowClass;

    private final Object manager;

    HostSubtitles(ClassLoader loader) throws ReflectiveOperationException {
        this.loader = loader;
        this.managerClass = Class.forName(MANAGER, true, loader);
        this.rowClass = Class.forName(ROW, true, loader);
        this.manager = Reflect.staticField(this.managerClass, this.managerClass).get(null);
    }

    void add(PlayedVideo video, SubtitleFile subtitle, String id, File saved) throws ReflectiveOperationException {
        Object row = newRow(video.resourceId);
        set(row, "setId", String.class, id);
        set(row, "setResourceStreamType", int.class, STREAM_TYPE);
        set(row, "setType", int.class, SEARCHED_TYPE);
        set(row, "setStatus", int.class, DOWNLOADED_STATUS);
        set(row, "setSubtitleName", String.class, subtitle.name);
        set(row, "setSubjectId", String.class, video.subjectId);
        set(row, "setSubjectName", String.class, video.subjectName);
        set(row, "setSe", int.class, video.season);
        set(row, "setEp", int.class, video.episode);
        set(row, "setSize", Long.class, saved.length());
        set(row, "setDelay", Long.class, 0L);
        set(row, "setFileCharsetName", String.class, "UTF-8");
        set(row, "setPath", String.class, saved.getPath());
        set(row, "setSetImmediately", boolean.class, true);
        store(row);
    }

    private Object newRow(String resourceId) throws ReflectiveOperationException {
        Constructor<?> widest = null;
        for (Constructor<?> candidate : this.rowClass.getConstructors()) {
            if (!candidate.isSynthetic()
                    && (widest == null || candidate.getParameterTypes().length > widest.getParameterTypes().length)) {
                widest = candidate;
            }
        }
        if (widest == null) {
            throw new NoSuchMethodException(ROW + " has no public constructor");
        }
        Class<?>[] types = widest.getParameterTypes();
        Object[] values = new Object[types.length];
        for (int index = 0; index < types.length; index++) {
            if (types[index] == int.class) {
                values[index] = 0;
            } else if (types[index] == String.class) {
                values[index] = "";
            }
        }
        values[RESOURCE_ID_ARGUMENT] = resourceId;
        return widest.newInstance(values);
    }

    private static void set(Object row, String setter, Class<?> type, Object value)
            throws ReflectiveOperationException {
        Reflect.call(row, setter, new Class<?>[] { type }, value);
    }

    private void store(Object row) throws ReflectiveOperationException {
        Class<?> continuationClass = Class.forName(CONTINUATION, false, this.loader);
        Object context = Class.forName(EMPTY_CONTEXT, true, this.loader).getField("INSTANCE").get(null);
        InvocationHandler continuation = (proxy, method, arguments) -> {
            switch (method.getName()) {
                case "getContext":
                    return context;
                case "resumeWith":
                    if (!UNIT.equals(arguments[0].getClass().getName())) {
                        Log.e(Logs.TAG, "subtitle file not stored: " + arguments[0]);
                    }
                    announce(row);
                    return null;
                case "equals":
                    return proxy == arguments[0];
                case "hashCode":
                    return System.identityHashCode(proxy);
                default:
                    return "hx subtitle row continuation";
            }
        };
        Object result = storeMethod(continuationClass).invoke(this.manager, row,
                Proxy.newProxyInstance(this.loader, new Class<?>[] { continuationClass }, continuation));
        if (!(result instanceof Enum)) {
            announce(row);
        }
    }

    private Method storeMethod(Class<?> continuationClass) throws NoSuchMethodException {
        for (Method method : this.managerClass.getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (types.length == 2 && types[0] == this.rowClass && types[1] == continuationClass) {
                return method;
            }
        }
        throw new NoSuchMethodException(MANAGER + " cannot store a subtitle");
    }

    private void announce(Object row) {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                Collection<?> listeners = (Collection<?>) Reflect.staticField(this.managerClass, Collection.class)
                    .get(null);
                for (Object listener : listeners) {
                    announce(listener, row);
                }
                Log.i(Logs.TAG, "subtitle file added to the player");
            } catch (ReflectiveOperationException ex) {
                Log.e(Logs.TAG, "subtitle file not announced", ex);
            }
        });
    }

    private void announce(Object listener, Object row) throws ReflectiveOperationException {
        Method onComplete = listener.getClass().getMethod("onComplete", this.rowClass);
        onComplete.setAccessible(true);
        try {
            onComplete.invoke(listener, row);
        } catch (InvocationTargetException ex) {
            Log.w(Logs.TAG, "a subtitle listener failed", ex);
        }
    }

}
