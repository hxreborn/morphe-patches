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

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import android.content.Context;
import android.util.Log;
import hx.platform.InstalledApp;
import hx.util.Logs;
import hx.util.Reflect;

public final class SubtitlesOff implements InvocationHandler {

    private static final String CONTROL = "com.transsion.subtitle.VideoSubtitleControl";

    private final Context context;

    private final SubtitlesOffConfig config;

    private final Collection<Object> listeners;

    private final Map<Object, String> videosWithOpenedPanel = new WeakHashMap<>();

    SubtitlesOff(Context context, SubtitlesOffConfig config, Collection<Object> listeners) {
        this.context = context;
        this.config = config;
        this.listeners = listeners;
    }

    public static void installIfEnabled(ClassLoader loader) {
        try {
            Context context = InstalledApp.context();
            try (InputStream asset = context.getAssets().open(SubtitlesOffConfig.ASSET)) {
                install(context, loader, SubtitlesOffConfig.parse(asset));
            }
        } catch (FileNotFoundException ex) {
            return;
        } catch (IOException | ReflectiveOperationException ex) {
            Log.e(Logs.TAG, "subtitle listener not installed", ex);
        }
    }

    @SuppressWarnings("unchecked")
    private static void install(Context context, ClassLoader loader, SubtitlesOffConfig config)
            throws ReflectiveOperationException {
        Object manager = Reflect.lazySingleton(Class.forName(config.managerHolderClass, true, loader));
        if (manager == null) {
            throw new ReflectiveOperationException(config.managerHolderClass + " holds no subtitle manager");
        }
        SubtitlesOff off = new SubtitlesOff(context, config,
                (Collection<Object>) Reflect.fieldOfType(manager, Set.class.getName()));
        off.listeners.add(Proxy.newProxyInstance(loader,
                new Class<?>[] { Class.forName(config.listenerClass, true, loader) }, off));
        PanelWatcher.register(context, config.panelId, (activity, panel) -> off.recordOpenedPanels());
        Log.i(Logs.TAG, "subtitle listener installed");
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] arguments) {
        switch (method.getName()) {
            case "equals":
                return proxy == arguments[0];
            case "hashCode":
                return System.identityHashCode(proxy);
            case "toString":
                return "MovieBoxSubtitlesOff";
            default:
                if (method.getName().equals(this.config.shownMethod)) {
                    onSubtitleShown();
                }
                return null;
        }
    }

    void onSubtitleShown() {
        if (!DefaultSubtitleLanguage.OFF.equals(DefaultSubtitleLanguage.code(this.context))) {
            return;
        }
        DefaultSubtitleLanguage.save(this.context, DefaultSubtitleLanguage.OFF);
        try {
            for (Object control : controls()) {
                String video = videoOf(control);
                if (video != null && !video.equals(this.videosWithOpenedPanel.get(control))) {
                    Method setShown = control.getClass().getDeclaredMethod(this.config.switchMethod, boolean.class);
                    setShown.setAccessible(true);
                    setShown.invoke(control, false);
                }
            }
        } catch (ReflectiveOperationException ex) {
            Log.e(Logs.TAG, "subtitles not turned off", ex);
        }
    }

    void recordOpenedPanels() {
        try {
            for (Object control : controls()) {
                this.videosWithOpenedPanel.put(control, videoOf(control));
            }
        } catch (ReflectiveOperationException ex) {
            Log.e(Logs.TAG, "opened subtitle panel not recorded", ex);
        }
    }

    private List<Object> controls() throws ReflectiveOperationException {
        List<Object> controls = new ArrayList<>();
        for (Object listener : this.listeners) {
            if (listener.getClass().getName().startsWith(CONTROL + "$")) {
                controls.add(Reflect.fieldOfType(listener, CONTROL));
            }
        }
        return controls;
    }

    private static String videoOf(Object control) throws ReflectiveOperationException {
        Object video = Reflect.fieldOfType(control, PlayedVideo.VIDEO);
        return (video != null) ? PlayedVideo.text(video, "getSubtitleResId") : null;
    }

}
