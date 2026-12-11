/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.duolingo.misc.screenshot

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object RegisterScreenCaptureCallbackFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            name = "registerScreenCaptureCallback",
            parameters = listOf("Ljava/util/concurrent/Executor;", "Landroid/app/Activity\$ScreenCaptureCallback;"),
            returnType = "V",
        ),
    ),
)
