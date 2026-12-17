/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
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
