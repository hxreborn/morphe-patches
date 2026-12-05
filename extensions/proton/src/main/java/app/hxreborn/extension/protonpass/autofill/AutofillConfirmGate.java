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
package app.hxreborn.extension.protonpass.autofill;

import java.lang.reflect.Method;

import android.os.Handler;
import android.os.Looper;

import app.hxreborn.extension.proton.PatchSettings;

@SuppressWarnings("unused")
public final class AutofillConfirmGate {

    public static final String SKIP_KEY = "autofill_skip_confirmation";

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static final Object LOCK = new Object();

    private static Object pendingConfirm;

    private static boolean busy;

    private AutofillConfirmGate() {

    }

    public static boolean isPatched() {
        return false;
    }

    public static boolean isSkipEnabled() {
        return isPatched() && PatchSettings.isEnabled(SKIP_KEY, true);
    }

    public static void setSkipEnabled(boolean enabled) {
        PatchSettings.setEnabled(SKIP_KEY, enabled);
    }

    /**
     * @return whether the original confirmation dialog should be composed.
     */
    public static boolean gate(Object onConfirm) {
        if (onConfirm == null || !isSkipEnabled()) {
            return true;
        }
        synchronized (LOCK) {
            if (busy) {
                if (pendingConfirm == onConfirm) {
                    return false;
                }
                busy = false;
            }
            busy = true;
            pendingConfirm = onConfirm;
        }
        MAIN_HANDLER.post(new FillRunnable());
        return false;
    }

    private static void finishConfirm() {
        final Object onConfirm;
        synchronized (LOCK) {
            onConfirm = pendingConfirm;
            pendingConfirm = null;
            busy = false;
        }
        if (onConfirm == null) {
            return;
        }
        try {
            findInvoke(onConfirm, Object.class).invoke(onConfirm, Boolean.FALSE);
        } catch (Throwable ignored) {
        }
    }

    private static Method findInvoke(Object function, Class<?>... parameterTypes) throws NoSuchMethodException {
        try {
            return function.getClass().getMethod("invoke", parameterTypes);
        } catch (NoSuchMethodException ex) {
            for (Class<?> type = function.getClass(); type != null; type = type.getSuperclass()) {
                try {
                    final Method method = type.getDeclaredMethod("invoke", parameterTypes);
                    method.setAccessible(true);
                    return method;
                } catch (NoSuchMethodException ignored) {
                }
            }
            throw ex;
        }
    }

    private static final class FillRunnable implements Runnable {

        @Override
        public void run() {
            finishConfirm();
        }
    }
}
