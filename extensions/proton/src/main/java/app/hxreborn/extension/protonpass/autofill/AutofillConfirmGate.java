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

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.widget.CheckBox;
import app.morphe.extension.shared.Utils;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.proton.settings.PatchContext;

@SuppressWarnings({ "unused", "deprecation" })
public final class AutofillConfirmGate {

    public static final String KEY = "autofill_biometric_confirmation";

    public static final String SKIP_KEY = "autofill_skip_confirmation";

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static final Object LOCK = new Object();

    private static Object pendingConfirm;

    private static Object pendingClose;

    private static boolean busy;

    private AutofillConfirmGate() {

    }

    public static boolean isPatched() {
        return false;
    }

    public static boolean isEnabled() {
        return isPatched() && PatchSettings.isEnabled(KEY, false);
    }

    public static void setEnabled(boolean enabled) {
        PatchSettings.setEnabled(KEY, enabled);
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
    public static boolean gate(Object onConfirm, Object onClose) {
        if (onConfirm == null) {
            return true;
        }
        final boolean biometric = isEnabled();
        final boolean skip = isSkipEnabled();
        if (!biometric && !skip) {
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
            pendingClose = onClose;
        }
        if (biometric) {
            MAIN_HANDLER.post(new PromptRunnable(skip));
        } else {
            MAIN_HANDLER.post(new FillRunnable());
        }
        return false;
    }

    private static void promptBiometric(boolean skip) {
        final Activity activity = PatchContext.resumedActivity();
        if (activity == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            Utils.showToastLong("Biometric authentication is unavailable");
            finishCancel();
            return;
        }
        BiometricPromptHandler.show(activity, skip);
    }

    private static void showConfirmationDialog() {
        final Activity activity = PatchContext.resumedActivity();
        final Object onConfirm;
        synchronized (LOCK) {
            onConfirm = pendingConfirm;
        }
        if (activity == null || onConfirm == null) {
            finishCancel();
            return;
        }
        final CheckBox dontAskAgain = new CheckBox(activity);
        dontAskAgain.setText(appString(activity, "autofill_confirm_dont_ask_again", "Don't ask again"));
        new AlertDialog.Builder(activity)
                .setTitle(appString(activity, "autofill_confirm_dangerous_title", "Confirm your action"))
                .setMessage(appString(activity, "autofill_confirm_dangerous_body",
                        "You are about to autofill your credentials into a website that's opened by your current app. "
                                + "The app can have access to the credential after autofill - only do it if you trust the app."))
                .setView(dontAskAgain)
                .setPositiveButton(appString(activity, "autofill_confirm_button", "Autofill"),
                        new ConfirmListener(dontAskAgain))
                .setNegativeButton(appString(activity, "bottomsheet_cancel_button", "Cancel"),
                        new CancelListener())
                .setOnCancelListener(new DismissListener())
                .show();
    }

    private static String appString(Activity activity, String name, String fallback) {
        try {
            final Resources resources = activity.getResources();
            final int id = resources.getIdentifier(name, "string", activity.getPackageName());
            return (id != 0) ? resources.getString(id) : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static void finishConfirm(boolean dontAskAgain) {
        final Object onConfirm;
        synchronized (LOCK) {
            onConfirm = pendingConfirm;
            pendingConfirm = null;
            pendingClose = null;
            busy = false;
        }
        invokeConfirm(onConfirm, dontAskAgain);
    }

    private static void finishCancel() {
        final Object onClose;
        synchronized (LOCK) {
            onClose = pendingClose;
            pendingConfirm = null;
            pendingClose = null;
            busy = false;
        }
        invokeClose(onClose);
    }

    private static void invokeConfirm(Object function, boolean dontAskAgain) {
        if (function == null) {
            return;
        }
        try {
            findInvoke(function, Object.class).invoke(function, Boolean.valueOf(dontAskAgain));
        } catch (Throwable ignored) {
        }
    }

    private static void invokeClose(Object function) {
        if (function == null) {
            return;
        }
        try {
            findInvoke(function).invoke(function);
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
            finishConfirm(false);
        }
    }

    private static final class PromptRunnable implements Runnable {

        private final boolean skip;

        PromptRunnable(boolean skip) {
            this.skip = skip;
        }

        @Override
        public void run() {
            promptBiometric(skip);
        }
    }

    private static final class BiometricPromptHandler {

        static void show(Activity activity, boolean skip) {
            try {
                final BiometricPrompt prompt = new BiometricPrompt.Builder(activity)
                        .setTitle("Autofill your credentials")
                        .setSubtitle("Authenticate to fill credentials into this app")
                        .setNegativeButton(activity.getString(android.R.string.cancel), activity.getMainExecutor(),
                                new CancelListener())
                        .build();
                prompt.authenticate(new CancellationSignal(), activity.getMainExecutor(),
                        new BiometricCallback(skip));
            } catch (Throwable ex) {
                Utils.showToastLong("Biometric authentication is unavailable");
                finishCancel();
            }
        }
    }

    private static final class BiometricCallback extends BiometricPrompt.AuthenticationCallback {

        private final boolean skip;

        BiometricCallback(boolean skip) {
            this.skip = skip;
        }

        @Override
        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
            if (skip) {
                finishConfirm(false);
            } else {
                showConfirmationDialog();
            }
        }

        @Override
        public void onAuthenticationError(int errorCode, CharSequence errString) {
            finishCancel();
        }
    }

    private static final class ConfirmListener implements DialogInterface.OnClickListener {

        private final CheckBox dontAskAgain;

        ConfirmListener(CheckBox dontAskAgain) {
            this.dontAskAgain = dontAskAgain;
        }

        @Override
        public void onClick(DialogInterface dialog, int which) {
            finishConfirm(dontAskAgain.isChecked());
        }
    }

    private static final class CancelListener implements DialogInterface.OnClickListener {

        @Override
        public void onClick(DialogInterface dialog, int which) {
            finishCancel();
        }
    }

    private static final class DismissListener implements DialogInterface.OnCancelListener {

        @Override
        public void onCancel(DialogInterface dialog) {
            finishCancel();
        }
    }
}
